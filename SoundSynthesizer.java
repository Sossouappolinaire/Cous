package com.solfege.master;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.ArrayList;
import java.util.List;

/**
 * Lecture des partitions : les voix sont mixées en mémoire (timbre piano ou « voix »),
 * puis jouées par un AudioTrack. La position de lecture sert à déplacer le curseur sur la portée.
 */
public final class SoundSynthesizer {
    private SoundSynthesizer() {}

    private static final int RATE = 22050;
    private static final int TABLE = 8192;
    private static final float[] SINE = new float[TABLE];

    static {
        for (int i = 0; i < TABLE; i++) SINE[i] = (float) Math.sin(2.0 * Math.PI * i / TABLE);
    }

    private static final Object LOCK = new Object();
    private static AudioTrack track;
    private static volatile boolean playing = false;
    private static int generation = 0;
    private static int framesPerSixteenth = 1;
    private static int totalSixteenths = 1;

    // ------------------------------------------------------------------ API publique

    public static boolean isPlaying() {
        return playing;
    }

    /** Position de lecture en doubles-croches ; -1 si rien ne joue. */
    public static int positionSixteenths() {
        synchronized (LOCK) {
            if (!playing) return -1;
            if (track == null) return 0;
            int frames;
            try {
                frames = track.getPlaybackHeadPosition();
            } catch (IllegalStateException e) {
                return 0;
            }
            int p = frames / Math.max(1, framesPerSixteenth);
            return Math.max(0, Math.min(p, totalSixteenths - 1));
        }
    }

    public static void stop() {
        synchronized (LOCK) {
            stopLocked();
        }
    }

    /** Joue une seule note (clavier, exercices). */
    public static void playCode(int code, int ms) {
        List<Score.Voice> one = new ArrayList<>();
        one.add(Score.single("treble", code));
        play(one, ms, false);
    }

    /** Joue toutes les voix en même temps. msPerQuarter = durée d'une noire. */
    public static void play(List<Score.Voice> voices, final int msPerQuarter, final boolean sing) {
        final List<Score.Voice> copy = new ArrayList<>(voices);
        final int myGen;
        final int fps = Math.max(1, (int) ((long) msPerQuarter * RATE / 1000 / 4));
        synchronized (LOCK) {
            stopLocked();
            myGen = ++generation;
            playing = true;
            int maxTotal = 1;
            for (Score.Voice v : copy) maxTotal = Math.max(maxTotal, v.total);
            totalSixteenths = maxTotal;
            framesPerSixteenth = fps;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                final short[] pcm = render(copy, fps, sing);
                synchronized (LOCK) {
                    if (myGen != generation) return;
                    try {
                        AudioTrack t = new AudioTrack.Builder()
                                .setAudioAttributes(new AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                        .build())
                                .setAudioFormat(new AudioFormat.Builder()
                                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                        .setSampleRate(RATE)
                                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                        .build())
                                .setBufferSizeInBytes(Math.max(2, pcm.length * 2))
                                .setTransferMode(AudioTrack.MODE_STATIC)
                                .build();
                        t.write(pcm, 0, pcm.length);
                        t.play();
                        track = t;
                    } catch (Exception e) {
                        playing = false;
                        return;
                    }
                }
                long end = System.currentTimeMillis() + (long) pcm.length * 1000L / RATE + 800L;
                while (true) {
                    try {
                        Thread.sleep(30);
                    } catch (InterruptedException e) {
                        return;
                    }
                    synchronized (LOCK) {
                        if (myGen != generation) return;
                        boolean done = System.currentTimeMillis() > end;
                        try {
                            if (!done && track != null && track.getPlaybackHeadPosition() >= pcm.length) done = true;
                        } catch (IllegalStateException e) {
                            done = true;
                        }
                        if (done) {
                            stopLocked();
                            return;
                        }
                    }
                }
            }
        }).start();
    }

    // ------------------------------------------------------------------ interne

    private static void stopLocked() {
        generation++;
        playing = false;
        if (track != null) {
            try {
                track.stop();
            } catch (IllegalStateException ignored) {
            }
            track.release();
            track = null;
        }
    }

    private static short[] render(List<Score.Voice> voices, int fps, boolean sing) {
        int maxTotal = 1;
        for (Score.Voice v : voices) maxTotal = Math.max(maxTotal, v.total);
        int tail = RATE / 4;
        int length = maxTotal * fps + tail;
        float[] mix = new float[length];

        for (Score.Voice v : voices) {
            for (Score.Note n : Score.merged(v)) {
                if (n.rest) continue;
                int start = n.start * fps;
                int len = n.dur * fps;
                if (start >= length) continue;
                len = Math.min(len, length - start);
                addNote(mix, start, len, Score.freq(n.code), sing);
            }
        }

        float gain = 0.55f / (float) Math.sqrt(Math.max(1, voices.size()));
        short[] out = new short[length];
        for (int i = 0; i < length; i++) {
            float s = mix[i] * gain;
            if (s > 1f) s = 1f;
            else if (s < -1f) s = -1f;
            out[i] = (short) (s * 32767f);
        }
        return out;
    }

    private static void addNote(float[] mix, int start, int len, double freq, boolean sing) {
        int release = (int) (RATE * (sing ? 0.06 : 0.12));
        int total = Math.min(len + release, mix.length - start);
        int body = Math.max(1, (int) (len * 0.96));
        int attack = (int) (RATE * (sing ? 0.04 : 0.006));

        int harmonics = 0;
        float[] amp = new float[16];
        for (int h = 1; h <= 14; h++) {
            double hf = h * freq;
            if (hf > 5000) break;
            if (sing) {
                double g = 0.12
                        + gauss(hf, 750, 280)
                        + 0.7 * gauss(hf, 1150, 320)
                        + 0.35 * gauss(hf, 2700, 600);
                amp[harmonics] = (float) (g / Math.pow(h, 0.8));
            } else {
                amp[harmonics] = (float) (1.0 / (h * (1 + 0.15 * h)));
            }
            harmonics++;
        }
        float norm = 0;
        for (int h = 0; h < harmonics; h++) norm += amp[h];
        if (norm <= 0) return;
        for (int h = 0; h < harmonics; h++) amp[h] /= norm;

        double phase = 0;
        double baseInc = freq / RATE;
        for (int i = 0; i < total; i++) {
            double env = i < attack ? (double) i / Math.max(1, attack) : 1.0;
            double t = (double) i / RATE;
            if (!sing) env *= Math.exp(-t * 2.4);
            if (i > body) env *= Math.max(0.0, 1.0 - (double) (i - body) / release);

            double inc = baseInc;
            if (sing && t > 0.15) {
                double vib = Math.min(1.0, (t - 0.15) / 0.3) * 0.004 * Math.sin(2 * Math.PI * 5.5 * t);
                inc = baseInc * (1.0 + vib);
            }
            phase += inc;
            if (phase >= 1.0) phase -= Math.floor(phase);

            float s = 0f;
            for (int h = 0; h < harmonics; h++) {
                int idx = (int) ((long) (phase * (h + 1) * TABLE) & (TABLE - 1));
                s += amp[h] * SINE[idx];
            }
            mix[start + i] += (float) (s * env);
        }
    }

    private static double gauss(double x, double center, double width) {
        double d = (x - center) / width;
        return Math.exp(-d * d);
    }
}
