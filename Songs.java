package com.solfege.master;

import java.util.ArrayList;
import java.util.List;

/**
 * Chansons du domaine public pour l'onglet Chants.
 * Chaque chanson a une ou plusieurs voix ; les voix aiguës sont écrites à la hauteur chantée par une femme,
 * l'homme les chante une octave plus bas.
 */
public final class Songs {
    private Songs() {}

    public static final class Song {
        public final String title;
        public final String info;
        public final List<Score.Voice> voices;
        public final int msPerQuarter;
        /** true pour les chansons à 4 voix (soprano, alto, ténor, basse). */
        public final boolean satb;
        /** Chiffrage de la mesure : 4/4 par défaut, 6/8 pour Douce nuit. */
        public final String time;

        Song(String title, String info, List<Score.Voice> voices, int msPerQuarter, boolean satb) {
            this(title, info, voices, msPerQuarter, satb, "4/4");
        }

        Song(String title, String info, List<Score.Voice> voices, int msPerQuarter, boolean satb, String time) {
            this.title = title;
            this.info = info;
            this.voices = voices;
            this.msPerQuarter = msPerQuarter;
            this.satb = satb;
            this.time = time;
        }
    }

    private static List<Score.Voice> two(Score.Voice a, Score.Voice b) {
        List<Score.Voice> l = new ArrayList<>();
        l.add(a);
        l.add(b);
        return l;
    }

    // Ode à la joie (Beethoven, 1824) : mélodie + basse simple (tonique / dominante)
    private static final String ODE_M =
        "E5q E5q F5q G5q G5q F5q E5q D5q C5q C5q D5q E5q E5q. D5e D5h "
        + "E5q E5q F5q G5q G5q F5q E5q D5q C5q C5q D5q E5q D5q. C5e C5h "
        + "D5q D5q E5q C5q D5q E5e F5e E5q C5q D5q E5e F5e E5q D5q C5q D5q G4h "
        + "E5q E5q F5q G5q G5q F5q E5q D5q C5q C5q D5q E5q D5q. C5e C5h";
    private static final String ODE_B = String.join(" ",
        "C3w", "G2h C3h", "C3h G2h", "C3h G2h",
        "C3w", "G2h C3h", "C3h G2h", "G2h C3h",
        "G2h C3h", "G2h C3h", "G2h G2h", "C3h G2h",
        "C3w", "G2h C3h", "C3h G2h", "G2h C3h");

    // Ah ! vous dirai-je, maman (air populaire, XVIIIe siècle)
    private static final String AH_M =
        "C5q C5q G5q G5q A5q A5q G5h F5q F5q E5q E5q D5q D5q C5h "
        + "G5q G5q F5q F5q E5q E5q D5h G5q G5q F5q F5q E5q E5q D5h "
        + "C5q C5q G5q G5q A5q A5q G5h F5q F5q E5q E5q D5q D5q C5h";
    private static final String AH_B = String.join(" ",
        "C3w", "F3h C3h", "F3h C3h", "G2h C3h",
        "C3h F3h", "C3h G2h", "C3h F3h", "C3h G2h",
        "C3w", "F3h C3h", "F3h C3h", "G2h C3h");
    private static final String AH_TXT =
        "Ah vous di rai je ma man Ce qui cau se mon tour ment";

    // Douce nuit (Franz Xaver Gruber, 1818), en do majeur, 6/8 : mélodie + basse (accords C, G7, F)
    private static final String DN_M =
        "G4e. A4s G4e E4q. G4e. A4s G4e E4q. "
        + "D5q D5e B4q. C5q C5e G4q. "
        + "A4q A4e C5e. B4s A4e G4e. A4s G4e E4q. "
        + "A4q A4e C5e. B4s A4e G4e. A4s G4e E4q. "
        + "D5q D5e F5e. D5s B4e C5q. E5q re "
        + "C5e G4e E4e G4e. F4s D4e C4h.";
    private static final String DN_B = String.join(" ",
        "C3h.", "C3h.", "G2h.", "C3h.",
        "F3h.", "C3h.", "F3h.", "C3h.",
        "G2h.", "C3h.", "C3q. G2q.", "C3h.");
    private static final String DN_TXT =
        "Dou ce _ nuit sain te _ nuit "
        + "Dans les cieux l'as tre luit "
        + "Le mys tè re an non cé s'ac complit "
        + "Cet en fant sur la pail le en dormi "
        + "C'est l'a mour in fi ni "
        + "C'est l'a mour in fi _ ni";

    public static final List<Song> ALL = build();

    private static List<Song> build() {
        List<Song> l = new ArrayList<>();

        l.add(new Song("Frère Jacques",
                "Canon traditionnel, ici écrit à quatre voix. Chaque pupitre chante les mêmes paroles.",
                Lessons.frereJacques(0, 8), 650, true));

        l.add(new Song("Au clair de la lune",
                "Chanson traditionnelle française à quatre voix.",
                Lessons.auClair(0, 8), 650, true));

        l.add(new Song("Ode à la joie",
                "Thème de la 9e symphonie de Beethoven (1824). Mélodie et basse simple. Sans paroles : chantez les notes.",
                two(Score.parseVoice("Mélodie", "treble", ODE_M, ""),
                    Score.parseVoice("Basse", "bass", ODE_B, "")), 600, false));

        l.add(new Song("Ah ! vous dirai-je, maman",
                "Air populaire du XVIIIe siècle. Paroles écrites pour le début ; ensuite, chantez les notes.",
                two(Score.parseVoice("Mélodie", "treble", AH_M, AH_TXT),
                    Score.parseVoice("Basse", "bass", AH_B, "")), 600, false));

        l.add(new Song("Douce nuit",
                "Chant de Noël de Franz Gruber (1818), en 6/8. Premier couplet. Les notes liées par une courbe se chantent sur une seule syllabe.",
                two(Score.parseVoice("Mélodie", "treble", DN_M, DN_TXT),
                    Score.parseVoice("Basse", "bass", DN_B, "")), 700, false, "6/8"));

        return l;
    }
}
