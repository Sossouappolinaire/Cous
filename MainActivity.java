package com.solfege.master;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.text.Html;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_AUDIO = 101;
    private static final String PREFS = "solfege";

    private static final String[] NOTE_NAMES = {"do", "ré", "mi", "fa", "sol", "la", "si"};
    private static final String[] NOTE_DISPLAY = {"Do", "Ré", "Mi", "Fa", "Sol", "La", "Si"};

    private static final int[] TEMPOS = {900, 650, 450};
    private static final String[] TEMPO_LABELS = {"🐢 Tempo lent", "🚶 Tempo moyen", "🏃 Tempo vif"};

    private static final String[] PUPITRE_NAMES = {"Soprano", "Alto", "Ténor", "Basse"};
    private static final String[] PUPITRE_INFO = {
        "Soprano : voix de femme aiguë, clé de sol. Elle porte la mélodie. Étendue habituelle : do4 à la5.",
        "Alto : voix de femme grave, clé de sol. Elle chante souvent une tierce ou une sixte sous le soprano. Étendue habituelle : sol3 à ré5.",
        "Ténor : voix d'homme aiguë, écrite en clé de sol avec un petit 8 (la note sonne une octave plus bas que ce qui est écrit). Étendue habituelle : do3 à sol4.",
        "Basse : voix d'homme grave, clé de fa. Elle chante le plus souvent la fondamentale de l'accord. Étendue habituelle : mi2 à ré4."
    };

    // vues
    private MusicStaffView staffView;
    private HorizontalScrollView scrollStaff;
    private ScrollView scrollMain;
    private TextView tvStaffHeader, tvExoFeedback, tvScore, tvChantFeedback, tvChantInfo;
    private TextView tvLessonTitle, tvLessonBody, tvExampleInfo, btnLessonList;
    private TextView btnToggleClef, btnTimbre, btnTempo, btnShowAll;
    private LinearLayout layoutCours, layoutExo, layoutChant, layoutExamples, layoutLessonNav;
    private TextView btnModeCours, btnModeExo, btnModeChant;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    // état général
    private int tab = 1;
    private int scoreCorrect = 0;
    private int scoreTotal = 0;
    private boolean isSongModeVoice = false;

    // cours
    private int lessonIndex = 0;
    private int exampleIndex = 0;
    private final List<TextView> exampleButtons = new ArrayList<>();

    // exercice
    private boolean exoBass = false;
    private int exoCode = Score.code(4, 4, 0);

    // chants
    private List<Score.Voice> fj = new ArrayList<>();
    private int songIdx = 0;
    private TextView btnSong;
    private int pupitre = 0;
    private int tempoIdx = 1;
    private boolean singTimbre = true;
    private boolean showAllStaves = true;
    private boolean chantNamesShown = false;

    // voix / parole
    private SpeechRecognizer speechRecognizer;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private TextView pendingFeedbackView = null;

    private final Runnable cursorTicker = new Runnable() {
        @Override
        public void run() {
            if (SoundSynthesizer.isPlaying()) {
                int p = SoundSynthesizer.positionSixteenths();
                staffView.setCursor(p);
                if (p >= 0) followCursor(p);
                handler.postDelayed(this, 40);
            } else {
                staffView.setCursor(-1);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fj = Songs.ALL.get(0).voices;
        lessonIndex = getSharedPreferences(PREFS, MODE_PRIVATE).getInt("lesson", 0);
        if (lessonIndex < 0 || lessonIndex >= Lessons.ALL.size()) lessonIndex = 0;

        bindViews();
        setupSpeechRecognizer();
        setupTts();
        setupCoursListeners();
        setupExoListeners();
        setupChantListeners();

        loadLesson(lessonIndex);
        switchTab(1);
    }

    // ------------------------------------------------------------------ vues et onglets

    private void bindViews() {
        staffView = findViewById(R.id.musicStaffView);
        scrollStaff = findViewById(R.id.scrollStaff);
        scrollMain = findViewById(R.id.scrollMain);
        tvStaffHeader = findViewById(R.id.tvStaffHeader);
        tvExoFeedback = findViewById(R.id.tvExoFeedback);
        tvScore = findViewById(R.id.tvScore);
        tvChantFeedback = findViewById(R.id.tvChantFeedback);
        tvChantInfo = findViewById(R.id.tvChantInfo);
        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        tvLessonBody = findViewById(R.id.tvLessonBody);
        tvExampleInfo = findViewById(R.id.tvExampleInfo);
        btnLessonList = findViewById(R.id.btnLessonList);
        btnToggleClef = findViewById(R.id.btnToggleClef);
        btnTimbre = findViewById(R.id.btnTimbre);
        btnTempo = findViewById(R.id.btnTempo);
        btnShowAll = findViewById(R.id.btnShowAll);
        btnSong = findViewById(R.id.btnSong);

        layoutCours = findViewById(R.id.layoutCours);
        layoutExo = findViewById(R.id.layoutExo);
        layoutChant = findViewById(R.id.layoutChant);
        layoutExamples = findViewById(R.id.layoutExamples);
        layoutLessonNav = findViewById(R.id.layoutLessonNav);

        btnModeCours = findViewById(R.id.btnModeCours);
        btnModeExo = findViewById(R.id.btnModeExo);
        btnModeChant = findViewById(R.id.btnModeChant);

        btnModeCours.setOnClickListener(v -> switchTab(1));
        btnModeExo.setOnClickListener(v -> switchTab(2));
        btnModeChant.setOnClickListener(v -> switchTab(3));
    }

    private void switchTab(int newTab) {
        tab = newTab;
        stopAudio();
        if (speechRecognizer != null) speechRecognizer.cancel();

        layoutCours.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        layoutLessonNav.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        layoutExo.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        layoutChant.setVisibility(tab == 3 ? View.VISIBLE : View.GONE);

        styleNav(btnModeCours, tab == 1);
        styleNav(btnModeExo, tab == 2);
        styleNav(btnModeChant, tab == 3);

        if (tab == 1) {
            showExample(exampleIndex);
        } else if (tab == 2) {
            tvStaffHeader.setText("Exercice : quelle est cette note ?");
            newExoNote();
        } else {
            selectPupitre(pupitre);
        }
        scrollMain.scrollTo(0, 0);
    }

    private void styleNav(TextView item, boolean selected) {
        item.setBackgroundResource(selected ? R.drawable.nav_selected : 0);
        item.setTextColor(Color.parseColor(selected ? "#2F6B4F" : "#8A7A4A"));
    }

    // ------------------------------------------------------------------ audio, curseur, synthèse vocale

    private void stopAudio() {
        SoundSynthesizer.stop();
        handler.removeCallbacks(cursorTicker);
        if (staffView != null) staffView.setCursor(-1);
        if (tts != null) tts.stop();
    }

    private void playVoices(List<Score.Voice> voices, int msPerQuarter, boolean sing) {
        if (tts != null) tts.stop();
        SoundSynthesizer.play(voices, msPerQuarter, sing);
        handler.removeCallbacks(cursorTicker);
        handler.post(cursorTicker);
    }

    private void followCursor(int sixteenths) {
        float x = staffView.xOfSixteenths(sixteenths);
        int target = (int) (x - scrollStaff.getWidth() * 0.35f);
        scrollStaff.scrollTo(Math.max(0, target), 0);
    }

    private void setupTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(Locale.FRENCH);
                ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
                tts.setSpeechRate(0.9f);
            }
        });
    }

    /** Lit un long texte en le découpant (la synthèse vocale limite la taille d'un morceau). */
    private void speakLong(String text) {
        if (!ttsReady) {
            Toast.makeText(this, "Voix française indisponible. Installez-la dans Réglages → Synthèse vocale.", Toast.LENGTH_LONG).show();
            return;
        }
        SoundSynthesizer.stop();
        tts.stop();
        int i = 0;
        boolean first = true;
        while (i < text.length()) {
            int end = Math.min(text.length(), i + 3000);
            if (end < text.length()) {
                int cut = text.lastIndexOf('.', end);
                if (cut > i + 500) end = cut + 1;
            }
            String chunk = text.substring(i, end).trim();
            if (!chunk.isEmpty()) {
                tts.speak(chunk, first ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "cours" + i);
                first = false;
            }
            i = end;
        }
    }

    private static String speakable(String html) {
        String t = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString();
        return t.replace("♯", " dièse").replace("♭", " bémol").replace("♮", " bécarre")
                .replace("→", " vers ").replace("•", "").replace("½", " un demi")
                .replace("¼", " un quart").replace("×", " fois ").replace("≈", " environ ")
                .replace("–", ",").replace("—", ",").replace("\n\n", ". ").replace("\n", " ");
    }

    // ------------------------------------------------------------------ COURS

    private void setupCoursListeners() {
        findViewById(R.id.btnPrevLesson).setOnClickListener(v -> {
            if (lessonIndex > 0) loadLesson(lessonIndex - 1);
        });
        findViewById(R.id.btnNextLesson).setOnClickListener(v -> {
            if (lessonIndex < Lessons.ALL.size() - 1) loadLesson(lessonIndex + 1);
        });
        btnLessonList.setOnClickListener(v -> {
            String[] items = new String[Lessons.ALL.size()];
            for (int i = 0; i < items.length; i++) {
                items[i] = (i + 1) + ". " + Lessons.ALL.get(i).title;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Choisir une leçon")
                    .setItems(items, (d, which) -> loadLesson(which))
                    .show();
        });

        findViewById(R.id.btnPlayExample).setOnClickListener(v -> {
            Lessons.Example ex = currentExample();
            if (ex != null) playVoices(ex.voices, ex.msPerQuarter, ex.sing);
        });
        findViewById(R.id.btnStopCours).setOnClickListener(v -> stopAudio());

        findViewById(R.id.btnListenCours).setOnClickListener(v -> {
            if (tts != null && tts.isSpeaking()) { tts.stop(); return; }
            Lessons.Lesson l = Lessons.ALL.get(lessonIndex);
            speakLong("Leçon " + (lessonIndex + 1) + " : " + l.title + ". " + speakable(l.body));
        });

        int[] btnIds = {R.id.btnDo, R.id.btnRe, R.id.btnMi, R.id.btnFa, R.id.btnSol, R.id.btnLa, R.id.btnSi};
        for (int i = 0; i < btnIds.length; i++) {
            final int step = i;
            findViewById(btnIds[i]).setOnClickListener(v -> {
                int code = Score.code(4, step, 0);
                stopAudio();
                tvStaffHeader.setText("Clavier : " + NOTE_DISPLAY[step]);
                staffView.setSingle("treble", code, true);
                scrollStaff.scrollTo(0, 0);
                if (ttsReady) tts.speak(NOTE_DISPLAY[step], TextToSpeech.QUEUE_FLUSH, null, "note");
                SoundSynthesizer.playCode(code, 600);
            });
        }
    }

    private void loadLesson(int index) {
        stopAudio();
        lessonIndex = index;
        exampleIndex = 0;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt("lesson", index).apply();

        Lessons.Lesson l = Lessons.ALL.get(index);
        tvLessonTitle.setText("Leçon " + (index + 1) + " · " + l.title);
        tvLessonBody.setText(Html.fromHtml(l.body, Html.FROM_HTML_MODE_LEGACY));
        btnLessonList.setText("Leçon " + (index + 1) + " / " + Lessons.ALL.size() + "  ▾");
        findViewById(R.id.btnPrevLesson).setAlpha(index > 0 ? 1f : 0.35f);
        findViewById(R.id.btnNextLesson).setAlpha(index < Lessons.ALL.size() - 1 ? 1f : 0.35f);

        buildExampleButtons(l);
        if (tab == 1) showExample(0);
        scrollMain.scrollTo(0, 0);
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private void buildExampleButtons(Lessons.Lesson l) {
        layoutExamples.removeAllViews();
        exampleButtons.clear();
        for (int i = 0; i < l.examples.size(); i++) {
            final int idx = i;
            TextView b = new TextView(this);
            b.setText(l.examples.get(i).label);
            b.setTextSize(14f);
            b.setTypeface(b.getTypeface(), android.graphics.Typeface.BOLD);
            b.setGravity(Gravity.CENTER_VERTICAL);
            b.setMinHeight(dp(44));
            b.setPadding(dp(14), dp(8), dp(14), dp(8));
            b.setClickable(true);
            b.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                stopAudio();
                showExample(idx);
            });
            layoutExamples.addView(b);
            exampleButtons.add(b);
        }
    }

    private Lessons.Example currentExample() {
        Lessons.Lesson l = Lessons.ALL.get(lessonIndex);
        if (l.examples.isEmpty()) return null;
        if (exampleIndex < 0 || exampleIndex >= l.examples.size()) exampleIndex = 0;
        return l.examples.get(exampleIndex);
    }

    private void showExample(int index) {
        Lessons.Lesson l = Lessons.ALL.get(lessonIndex);
        if (l.examples.isEmpty()) return;
        exampleIndex = Math.max(0, Math.min(index, l.examples.size() - 1));
        Lessons.Example ex = l.examples.get(exampleIndex);

        staffView.setVoices(ex.voices, ex.key, ex.time, ex.names, ex.lyrics);
        scrollStaff.scrollTo(0, 0);
        tvStaffHeader.setText("Leçon " + (lessonIndex + 1) + " : " + ex.label);
        tvExampleInfo.setText(ex.info);

        for (int i = 0; i < exampleButtons.size(); i++) {
            TextView b = exampleButtons.get(i);
            boolean sel = i == exampleIndex;
            b.setBackgroundResource(sel ? R.drawable.btn_primary : R.drawable.btn_soft);
            b.setTextColor(sel ? Color.WHITE : Color.parseColor("#2B2A22"));
        }
    }

    // ------------------------------------------------------------------ EXERCICE

    private void setupExoListeners() {
        findViewById(R.id.btnSpeakNote).setOnClickListener(v -> {
            isSongModeVoice = false;
            startVoiceListening(tvExoFeedback);
        });
        findViewById(R.id.btnNextNote).setOnClickListener(v -> newExoNote());
        findViewById(R.id.btnHearNote).setOnClickListener(v -> {
            stopAudio();
            SoundSynthesizer.playCode(exoCode, 800);
        });
        btnToggleClef.setOnClickListener(v -> {
            exoBass = !exoBass;
            btnToggleClef.setText(exoBass ? "Clé de fa" : "Clé de sol");
            newExoNote();
        });
    }

    private void newExoNote() {
        int d;
        int code;
        do {
            d = exoBass ? -12 + random.nextInt(13) : random.nextInt(13);
            code = Score.code(4 + Math.floorDiv(d, 7), Math.floorMod(d, 7), 0);
        } while (code == exoCode);
        exoCode = code;
        tvStaffHeader.setText(exoBass ? "Exercice clé de fa : quelle est cette note ?"
                : "Exercice clé de sol : quelle est cette note ?");
        staffView.setSingle(exoBass ? "bass" : "treble", exoCode, false);
        scrollStaff.scrollTo(0, 0);
        tvExoFeedback.setTextColor(Color.parseColor("#8A7A4A"));
        tvExoFeedback.setText("Appuyez sur le micro et prononcez la note...");
    }

    private void evaluateSingleNote(String spoken) {
        scoreTotal++;
        int step = Score.step(exoCode);
        String expected = NOTE_NAMES[step];
        boolean isMatch = spoken.contains(expected)
                || (expected.equals("do") && (spoken.contains("dos") || spoken.contains("d'eau")))
                || (expected.equals("ré") && (spoken.contains("raie") || spoken.contains("rey")))
                || (expected.equals("mi") && (spoken.contains("mis") || spoken.contains("mie")))
                || (expected.equals("sol") && (spoken.contains("sole") || spoken.contains("saul")))
                || (expected.equals("la") && (spoken.contains("là") || spoken.contains("las")))
                || (expected.equals("si") && (spoken.contains("six") || spoken.contains("scie")));

        if (isMatch) {
            scoreCorrect++;
            tvExoFeedback.setTextColor(Color.parseColor("#2E8B57"));
            tvExoFeedback.setText("✅ Bravo ! Vous avez dit « " + NOTE_DISPLAY[step] + " ».");
            SoundSynthesizer.playCode(exoCode, 600);
        } else {
            tvExoFeedback.setTextColor(Color.parseColor("#D64545"));
            tvExoFeedback.setText("❌ Entendu : « " + spoken + " ». La bonne note était : " + NOTE_DISPLAY[step]);
        }
        tvScore.setText("🔥 " + scoreCorrect + " / " + scoreTotal);
    }

    // ------------------------------------------------------------------ CHANTS

    private void setupChantListeners() {
        RadioGroup rg = findViewById(R.id.rgPupitre);
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            int idx = 0;
            if (checkedId == R.id.rbAlto) idx = 1;
            else if (checkedId == R.id.rbTenor) idx = 2;
            else if (checkedId == R.id.rbBasse) idx = 3;
            stopAudio();
            selectPupitre(idx);
        });

        findViewById(R.id.btnPlaySong).setOnClickListener(v -> {
            List<Score.Voice> one = new ArrayList<>();
            one.add(curVoice());
            playVoices(one, tempoMs(), singTimbre);
        });
        findViewById(R.id.btnPlayAll).setOnClickListener(v ->
                playVoices(fj, tempoMs(), singTimbre));
        findViewById(R.id.btnStopChant).setOnClickListener(v -> stopAudio());

        findViewById(R.id.btnReadSongVoice).setOnClickListener(v -> {
            isSongModeVoice = true;
            startVoiceListening(tvChantFeedback);
        });
        btnShowAll.setOnClickListener(v -> {
            showAllStaves = !showAllStaves;
            btnShowAll.setText(showAllStaves ? "👤 Ma portée seule" : "📜 Voir toutes les portées");
            refreshChantStaff();
        });
        btnTimbre.setOnClickListener(v -> {
            singTimbre = !singTimbre;
            btnTimbre.setText(singTimbre ? "🗣 Timbre : voix" : "🎹 Timbre : piano");
        });
        btnTempo.setOnClickListener(v -> {
            tempoIdx = (tempoIdx + 1) % TEMPOS.length;
            btnTempo.setText(TEMPO_LABELS[tempoIdx]);
        });
        btnShowAll.setText("👤 Ma portée seule");
        btnSong.setOnClickListener(v -> {
            stopAudio();
            songIdx = (songIdx + 1) % Songs.ALL.size();
            applySong();
        });
        applySong();
    }

    private Songs.Song song() {
        return Songs.ALL.get(songIdx);
    }

    private Score.Voice curVoice() {
        return fj.get(Math.min(pupitre, fj.size() - 1));
    }

    /** Durée d'une noire en ms : tempo propre au chant, modulé par le bouton de tempo. */
    private int tempoMs() {
        return (int) Math.round(song().msPerQuarter * TEMPOS[tempoIdx] / 650.0);
    }

    private void applySong() {
        Songs.Song sg = song();
        fj = sg.voices;
        pupitre = 0;
        showAllStaves = true;
        chantNamesShown = false;
        btnSong.setText("🎵 " + sg.title + "  (toucher pour changer)");
        btnShowAll.setText("👤 Ma portée seule");
        ((TextView) findViewById(R.id.btnPlayAll)).setText("🎼 Toutes les voix");
        int[] ids = {R.id.rbSoprano, R.id.rbAlto, R.id.rbTenor, R.id.rbBasse};
        for (int i = 0; i < ids.length; i++) {
            TextView rb = findViewById(ids[i]);
            if (i < fj.size()) {
                rb.setVisibility(View.VISIBLE);
                rb.setText(fj.get(i).name);
            } else {
                rb.setVisibility(View.GONE);
            }
        }
        ((RadioGroup) findViewById(R.id.rgPupitre)).check(R.id.rbSoprano);
        selectPupitre(0);
    }

    private void selectPupitre(int idx) {
        pupitre = idx;
        chantNamesShown = false;
        Songs.Song sg = song();
        if (sg.satb && idx < PUPITRE_INFO.length) {
            tvChantInfo.setText(sg.info + "\n" + PUPITRE_INFO[idx]);
        } else {
            tvChantInfo.setText(sg.info);
        }
        refreshChantStaff();
    }

    private void refreshChantStaff() {
        List<Score.Voice> shown = new ArrayList<>();
        if (showAllStaves) {
            shown.addAll(fj);
            tvStaffHeader.setText(song().title + " : toutes les voix (vous : " + curVoice().name + ")");
        } else {
            shown.add(curVoice());
            tvStaffHeader.setText(song().title + " : " + curVoice().name.toUpperCase(Locale.FRENCH));
        }
        staffView.setVoices(shown, 0, song().time, chantNamesShown, true);
        scrollStaff.scrollTo(0, 0);
    }

    private void evaluateSongReading(String spoken) {
        List<Integer> expected = Score.sungSteps(curVoice());
        List<Integer> got = parseSpokenNotes(spoken);
        int total = expected.size();
        int good = countOrderedMatches(expected, got);
        StringBuilder detail = new StringBuilder();
        for (int i = 0; i < total; i++) {
            int exp = expected.get(i);
            boolean ok = i < got.size() && got.get(i) == exp;
            detail.append(ok ? "✅" : "❌").append(NOTE_DISPLAY[exp]).append(" ");
        }
        StringBuilder heard = new StringBuilder();
        for (int g : got) heard.append(NOTE_DISPLAY[g]).append(" ");
        String verdict;
        int color;
        if (good == total && got.size() == total) {
            verdict = "🏆 Parfait ! " + good + "/" + total;
            color = Color.parseColor("#2E8B57");
        } else if (good * 10 >= total * 7) {
            verdict = "👍 Presque ! " + good + "/" + total + " notes justes dans l'ordre";
            color = Color.parseColor("#E08A1E");
        } else {
            verdict = "❌ " + good + "/" + total + " notes justes. Réécoutez puis relisez.";
            color = Color.parseColor("#D64545");
        }
        tvChantFeedback.setTextColor(color);
        tvChantFeedback.setText(verdict + "\nEntendu : " + (got.isEmpty() ? "« " + spoken + " »" : heard.toString().trim())
                + "\n" + detail.toString().trim());
        chantNamesShown = true;
        refreshChantStaff();
    }

    // ------------------------------------------------------------------ micro et reconnaissance

    private boolean hasAudioPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_AUDIO || pendingFeedbackView == null) return;
        TextView fb = pendingFeedbackView;
        pendingFeedbackView = null;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoiceListening(fb);
        } else if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
            fb.setTextColor(Color.parseColor("#D64545"));
            fb.setText("🔒 Micro bloqué. Autorisez-le dans les réglages de l'application (Autorisations → Micro).");
            Toast.makeText(this, "Ouverture des réglages pour autoriser le micro", Toast.LENGTH_LONG).show();
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null));
            startActivity(i);
        } else {
            fb.setTextColor(Color.parseColor("#D64545"));
            fb.setText("🎙 Le micro est nécessaire pour corriger votre voix. Réessayez et appuyez sur « Autoriser ».");
        }
    }

    private void setupSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return;
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}

            @Override
            public void onError(int error) {
                TextView targetTv = isSongModeVoice ? tvChantFeedback : tvExoFeedback;
                targetTv.setTextColor(Color.parseColor("#D64545"));
                String msg;
                switch (error) {
                    case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: msg = "🔒 Autorisation du micro manquante."; break;
                    case SpeechRecognizer.ERROR_NETWORK:
                    case SpeechRecognizer.ERROR_NETWORK_TIMEOUT: msg = "📶 Pas de connexion : la reconnaissance vocale a besoin d'internet."; break;
                    case SpeechRecognizer.ERROR_NO_MATCH:
                    case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: msg = "❌ Rien entendu. Parlez plus fort, près du micro."; break;
                    case SpeechRecognizer.ERROR_RECOGNIZER_BUSY: msg = "⏳ Micro occupé, réessayez dans un instant."; break;
                    default: msg = "❌ Voix non captée. Réessayez.";
                }
                targetTv.setText(msg);
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String spoken = matches.get(0).toLowerCase(Locale.FRENCH);
                    if (isSongModeVoice) evaluateSongReading(spoken);
                    else evaluateSingleNote(spoken);
                }
            }
        });
    }

    private void startVoiceListening(TextView feedbackView) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            feedbackView.setTextColor(Color.parseColor("#D64545"));
            feedbackView.setText("Reconnaissance vocale absente. Installez ou activez l'application Google.");
            return;
        }
        if (!hasAudioPermission()) {
            pendingFeedbackView = feedbackView;
            feedbackView.setText("🎙 Autorisez le micro pour continuer...");
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        stopAudio();
        if (speechRecognizer == null) setupSpeechRecognizer();
        if (speechRecognizer == null) return;
        speechRecognizer.cancel();
        feedbackView.setTextColor(Color.parseColor("#2F6B4F"));
        feedbackView.setText("🎙 Écoute en cours... Prononcez maintenant !");
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        speechRecognizer.startListening(intent);
    }

    /** Transforme la phrase entendue en suite de notes (0=Do ... 6=Si), dans l'ordre. */
    static List<Integer> parseSpokenNotes(String spoken) {
        String n = Normalizer.normalize(spoken.toLowerCase(Locale.FRENCH), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^a-z]+", " ").trim();
        List<Integer> out = new ArrayList<>();
        if (n.isEmpty()) return out;
        for (String w : n.split(" ")) {
            int idx = wordToNote(w);
            if (idx >= 0) out.add(idx);
        }
        return out;
    }

    static int wordToNote(String w) {
        switch (w) {
            case "do": case "dos": case "dot": case "doh": case "deau": return 0;
            case "re": case "rai": case "raie": case "rey": case "rez": return 1;
            case "mi": case "mie": case "mis": case "mit": return 2;
            case "fa": case "fat": case "fas": return 3;
            case "sol": case "sole": case "saul": case "sols": return 4;
            case "la": case "las": case "lat": return 5;
            case "si": case "six": case "scie": case "ci": case "sis": return 6;
            default: return -1;
        }
    }

    /** Compte les notes justes, à la bonne place (alignement dans l'ordre, tolère un oubli ou un ajout). */
    static int countOrderedMatches(List<Integer> expected, List<Integer> got) {
        int[][] dp = new int[expected.size() + 1][got.size() + 1];
        for (int i = 1; i <= expected.size(); i++)
            for (int j = 1; j <= got.size(); j++)
                dp[i][j] = expected.get(i - 1).equals(got.get(j - 1))
                        ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[expected.size()][got.size()];
    }

    @Override
    protected void onStop() {
        stopAudio();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(cursorTicker);
        SoundSynthesizer.stop();
        if (speechRecognizer != null) speechRecognizer.destroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
