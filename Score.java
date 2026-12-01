package com.solfege.master;

import java.util.ArrayList;
import java.util.List;

/**
 * Modèle musical très simple.
 *
 * Hauteur codée : code = (d + 60) * 3 + alt
 *   d   = nombre de degrés diatoniques depuis le do central (do4 = 0, ré4 = 1, do5 = 7, do3 = -7)
 *   alt = 0 naturel, 1 dièse, 2 bémol
 *
 * Durées en doubles-croches : ronde 16, blanche 8, noire 4, croche 2, double-croche 1.
 *
 * Écriture rapide d'une voix (voir parseVoice) :
 *   "C5q D5q E5h"  -> lettre (C D E F G A B), # ou b, octave, durée (w h q e s),
 *                      '.' = pointée, '~' = liée à la note suivante, '@G7' = accord affiché au-dessus
 *   "rq" = soupir, "rh" = demi-pause, "rw" = pause
 */
public final class Score {
    private Score() {}

    public static final int W = 16, H = 8, Q = 4, E = 2, S = 1;

    private static final String[] FR = {"Do", "Ré", "Mi", "Fa", "Sol", "La", "Si"};
    private static final int[] SEMI = {0, 2, 4, 5, 7, 9, 11};

    public static final class Note {
        public final int code;
        public final int dur;
        public final boolean rest;
        public int start;
        public String syl = "";
        public String chord = "";
        public boolean tie;

        Note(int code, int dur, boolean rest) {
            this.code = code;
            this.dur = dur;
            this.rest = rest;
        }
    }

    public static final class Voice {
        public final String name;
        /** "treble", "treble8" (clé de sol octaviée, ténor) ou "bass". */
        public final String clef;
        public final List<Note> notes = new ArrayList<>();
        public int total;

        Voice(String name, String clef) {
            this.name = name;
            this.clef = clef;
        }
    }

    // ---------------------------------------------------------------- hauteurs

    public static int code(int octave, int step, int alt) {
        int d = 7 * (octave - 4) + step;
        return (d + 60) * 3 + alt;
    }

    public static int dia(int code) { return code / 3 - 60; }

    public static int alt(int code) { return code % 3; }

    /** 0 = do ... 6 = si */
    public static int step(int code) { return Math.floorMod(dia(code), 7); }

    public static int octave(int code) { return 4 + Math.floorDiv(dia(code), 7); }

    public static double freq(int code) {
        int d = dia(code);
        int semis = 12 * Math.floorDiv(d, 7) + SEMI[Math.floorMod(d, 7)];
        int a = alt(code);
        if (a == 1) semis += 1;
        else if (a == 2) semis -= 1;
        return 261.6256 * Math.pow(2.0, semis / 12.0);
    }

    public static String stepName(int step) { return FR[Math.floorMod(step, 7)]; }

    public static String name(int code) {
        int a = alt(code);
        return FR[step(code)] + (a == 1 ? "♯" : a == 2 ? "♭" : "");
    }

    // ---------------------------------------------------------------- construction

    private static int durOf(char c) {
        switch (c) {
            case 'w': return W;
            case 'h': return H;
            case 'q': return Q;
            case 'e': return E;
            case 's': return S;
            default: throw new IllegalArgumentException("durée inconnue : " + c);
        }
    }

    private static Note parseToken(String tok) {
        String chord = "";
        int at = tok.indexOf('@');
        if (at >= 0) {
            chord = tok.substring(at + 1);
            tok = tok.substring(0, at);
        }
        boolean tie = tok.endsWith("~");
        if (tie) tok = tok.substring(0, tok.length() - 1);
        boolean dot = tok.endsWith(".");
        if (dot) tok = tok.substring(0, tok.length() - 1);
        int dur = durOf(tok.charAt(tok.length() - 1));
        if (dot) dur = dur * 3 / 2;
        String pitch = tok.substring(0, tok.length() - 1);
        Note n;
        if (pitch.equals("r")) {
            n = new Note(0, dur, true);
        } else {
            int step = "CDEFGAB".indexOf(pitch.charAt(0));
            if (step < 0) throw new IllegalArgumentException("note inconnue : " + tok);
            int alt = 0;
            int i = 1;
            if (pitch.charAt(i) == '#') { alt = 1; i++; }
            else if (pitch.charAt(i) == 'b') { alt = 2; i++; }
            int oct = pitch.charAt(i) - '0';
            n = new Note(code(oct, step, alt), dur, false);
        }
        n.chord = chord;
        n.tie = tie;
        return n;
    }

    /** Construit une voix depuis un texte de notes et un texte de syllabes (une par note chantée, "_" = aucune). */
    public static Voice parseVoice(String name, String clef, String notes, String syllables) {
        Voice v = new Voice(name, clef);
        int t = 0;
        String[] toks = notes.trim().split("\\s+");
        String[] syl = (syllables == null || syllables.trim().isEmpty())
                ? new String[0] : syllables.trim().split("\\s+");
        int si = 0;
        boolean prevTie = false;
        for (String tok : toks) {
            Note n = parseToken(tok);
            n.start = t;
            t += n.dur;
            if (!n.rest && !prevTie && si < syl.length) {
                String s = syl[si++];
                n.syl = s.equals("_") ? "" : s;
            }
            prevTie = n.tie && !n.rest;
            v.notes.add(n);
        }
        v.total = t;
        return v;
    }

    public static Voice single(String clef, int code) {
        Voice v = new Voice("", clef);
        Note n = new Note(code, Q, false);
        v.notes.add(n);
        v.total = Q;
        return v;
    }

    // ---------------------------------------------------------------- utilitaires

    /** Fusionne les notes liées : la durée s'additionne, la note suivante disparaît. */
    public static List<Note> merged(Voice v) {
        List<Note> out = new ArrayList<>();
        for (int i = 0; i < v.notes.size(); i++) {
            Note n = v.notes.get(i);
            if (n.rest) {
                Note r = new Note(0, n.dur, true);
                r.start = n.start;
                out.add(r);
                continue;
            }
            int dur = n.dur;
            int j = i;
            while (v.notes.get(j).tie && j + 1 < v.notes.size()
                    && !v.notes.get(j + 1).rest && v.notes.get(j + 1).code == n.code) {
                j++;
                dur += v.notes.get(j).dur;
            }
            Note m = new Note(n.code, dur, false);
            m.start = n.start;
            m.syl = n.syl;
            out.add(m);
            i = j;
        }
        return out;
    }

    /** Suite des degrés (0 = do ... 6 = si) réellement chantés, dans l'ordre (sans silences ni notes liées). */
    public static List<Integer> sungSteps(Voice v) {
        List<Integer> out = new ArrayList<>();
        for (Note n : merged(v)) {
            if (!n.rest) out.add(step(n.code));
        }
        return out;
    }

    /** Longueur d'une mesure en doubles-croches pour un chiffrage "4/4", "3/4", "6/8"... ; 16 si vide. */
    public static int measureLength(String time) {
        if (time == null || !time.contains("/")) return 16;
        String[] p = time.split("/");
        try {
            int num = Integer.parseInt(p[0].trim());
            int den = Integer.parseInt(p[1].trim());
            return num * (16 / den);
        } catch (Exception e) {
            return 16;
        }
    }
}
