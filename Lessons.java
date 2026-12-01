package com.solfege.master;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Les 20 leçons du cours : texte, exemples affichés sur la portée et jouables. */
public final class Lessons {
    private Lessons() {}

    public static final class Example {
        public final String label;
        public final String info;
        public final List<Score.Voice> voices;
        public final int key;
        public final String time;
        public final boolean names;
        public final boolean lyrics;
        public final boolean sing;
        public final int msPerQuarter;

        Example(String label, String info, List<Score.Voice> voices, int key, String time,
                boolean names, boolean lyrics, boolean sing, int msPerQuarter) {
            this.label = label;
            this.info = info;
            this.voices = voices;
            this.key = key;
            this.time = time;
            this.names = names;
            this.lyrics = lyrics;
            this.sing = sing;
            this.msPerQuarter = msPerQuarter;
        }
    }

    public static final class Lesson {
        public final String title;
        public final String body;
        public final List<Example> examples;

        Lesson(String title, String body, List<Example> examples) {
            this.title = title;
            this.body = body;
            this.examples = examples;
        }
    }

    // ------------------------------------------------------------------ outils

    private static List<Score.Voice> one(Score.Voice v) {
        List<Score.Voice> l = new ArrayList<>();
        l.add(v);
        return l;
    }

    private static List<Score.Voice> vs(Score.Voice... v) {
        return new ArrayList<>(Arrays.asList(v));
    }

    private static Score.Voice treble(String notes) { return Score.parseVoice("", "treble", notes, ""); }

    private static Score.Voice bass(String notes) { return Score.parseVoice("", "bass", notes, ""); }

    /** Exemple de base : une seule portée, noms des notes affichés. */
    private static Example ex(String label, String info, Score.Voice v, int key, String time, boolean names) {
        return new Example(label, info, one(v), key, time, names, false, false, 650);
    }

    private static Example exTempo(String label, String info, Score.Voice v, String time, int ms) {
        return new Example(label, info, one(v), 0, time, true, false, false, ms);
    }

    private static Example exMulti(String label, String info, List<Score.Voice> v, int key, String time,
                                   boolean names, boolean lyrics, boolean sing) {
        return new Example(label, info, v, key, time, names, lyrics, sing, 650);
    }

    private static String join(String[] a, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < to; i++) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(a[i]);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ Frère Jacques à 4 voix

    private static final String[] FJ_S = {
        "C5q@C D5q@G E5q@C C5q", "C5q@C D5q@G E5q@C C5q",
        "E5q@C F5q@F G5h@C", "E5q@C F5q@F G5h@G",
        "G5e@G7 A5e G5e F5e E5q@C C5q", "G5e@G7 A5e G5e F5e E5q@C C5q",
        "C5q@C G4q C5h@F", "C5q@C G4q C5h"
    };
    private static final String[] FJ_A = {
        "E4q G4q G4q E4q", "E4q G4q G4q E4q",
        "G4q A4q G4h", "G4q A4q B4h",
        "B4e B4e B4e B4e G4q E4q", "B4e B4e B4e B4e G4q E4q",
        "E4q E4q F4h", "E4q E4q G4h"
    };
    private static final String[] FJ_T = {
        "G3q B3q C4q G3q", "G3q B3q C4q G3q",
        "C4q C4q E4h", "C4q C4q D4h",
        "D4e D4e D4e D4e C4q G3q", "D4e D4e D4e D4e C4q G3q",
        "G3q C4q C4h", "G3q C4q E4h"
    };
    private static final String[] FJ_B = {
        "C3q G2q C3q C3q", "C3q G2q C3q C3q",
        "C3q A2q C3h", "C3q A2q G2h",
        "G2e G2e G2e G2e C3q C3q", "G2e G2e G2e G2e C3q C3q",
        "C3q C3q A2h", "C3q C3q C3h"
    };
    private static final String[] FJ_TXT = {
        "Frè re Jac ques", "Frè re Jac ques",
        "Dor mez vous", "Dor mez vous",
        "Son nez les ma ti nes", "Son nez les ma ti nes",
        "Din din don", "Din din don"
    };

    public static final String FJ_PAROLES =
        "Frère Jacques, Frère Jacques,\nDormez-vous ? Dormez-vous ?\n"
        + "Sonnez les matines, sonnez les matines,\nDin, din, don. Din, din, don.";

    /** Les 4 voix (S, A, T, B) des mesures [from, to[ ; accords écrits sur le soprano. */
    public static List<Score.Voice> frereJacques(int from, int to) {
        String syl = join(FJ_TXT, from, to);
        return vs(
            Score.parseVoice("Soprano", "treble", join(FJ_S, from, to), syl),
            Score.parseVoice("Alto", "treble", join(FJ_A, from, to), syl),
            Score.parseVoice("Ténor", "treble8", join(FJ_T, from, to), syl),
            Score.parseVoice("Basse", "bass", join(FJ_B, from, to), syl));
    }

    private static Score.Voice fjVoice(int index, int from, int to, boolean chords) {
        List<Score.Voice> all = frereJacques(from, to);
        Score.Voice v = all.get(index);
        if (!chords && index == 0) {
            String syl = join(FJ_TXT, from, to);
            String notes = join(FJ_S, from, to).replaceAll("@\\S+", "");
            return Score.parseVoice("Soprano", "treble", notes, syl);
        }
        return v;
    }

    private static List<Score.Voice> subset(List<Score.Voice> all, int... idx) {
        List<Score.Voice> out = new ArrayList<>();
        for (int i : idx) out.add(all.get(i));
        return out;
    }

    // ------------------------------------------------------------------ Au clair de la lune à 4 voix

    private static final String[] AC_S = {
        "C5q@C C5q C5q D5q@G", "E5h@C D5h@G", "C5q@C E5q D5q@G D5q", "C5w@C",
        "C5q@C C5q C5q D5q@G", "E5h@C D5h@G", "C5q@C E5q D5q@G D5q", "C5w@C"
    };
    private static final String[] AC_A = {
        "E4q E4q E4q G4q", "G4h G4h", "E4q G4q G4q G4q", "E4w",
        "E4q E4q E4q G4q", "G4h G4h", "E4q G4q G4q G4q", "E4w"
    };
    private static final String[] AC_T = {
        "G3q G3q G3q B3q", "C4h B3h", "G3q C4q B3q B3q", "G3w",
        "G3q G3q G3q B3q", "C4h B3h", "G3q C4q B3q B3q", "G3w"
    };
    private static final String[] AC_B = {
        "C3q C3q C3q G2q", "C3h G2h", "C3q C3q G2q G2q", "C3w",
        "C3q C3q C3q G2q", "C3h G2h", "C3q C3q G2q G2q", "C3w"
    };
    private static final String[] AC_TXT = {
        "Au clair de la", "lu ne", "mon a mi Pier", "rot",
        "Prê te moi ta", "plu me", "pour é cri run", "mot"
    };

    public static final String AC_PAROLES =
        "Au clair de la lune, mon ami Pierrot,\nPrête-moi ta plume pour écrire un mot.";

    /** Au clair de la lune, 4 voix, mesures [from, to[ (8 mesures au total). */
    public static List<Score.Voice> auClair(int from, int to) {
        String syl = join(AC_TXT, from, to);
        return vs(
            Score.parseVoice("Soprano", "treble", join(AC_S, from, to), syl),
            Score.parseVoice("Alto", "treble", join(AC_A, from, to), syl),
            Score.parseVoice("Ténor", "treble8", join(AC_T, from, to), syl),
            Score.parseVoice("Basse", "bass", join(AC_B, from, to), syl));
    }

    /** Une seule voix d'Au clair de la lune ; pour le soprano, accords affichés ou non. */
    private static Score.Voice acVoice(int index, int from, int to, boolean chords) {
        if (!chords && index == 0) {
            String notes = join(AC_S, from, to).replaceAll("@\\S+", "");
            return Score.parseVoice("Soprano", "treble", notes, join(AC_TXT, from, to));
        }
        return auClair(from, to).get(index);
    }

    /** Texte de solfège d'une voix : « do do do ré mi ré ... » (à lire à voix haute). */
    private static String reading(Score.Voice v) {
        StringBuilder sb = new StringBuilder();
        for (int s : Score.sungSteps(v)) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Score.stepName(s).toLowerCase(java.util.Locale.FRENCH));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ les leçons

    public static final List<Lesson> ALL = build();

    private static List<Lesson> build() {
        List<Lesson> L = new ArrayList<>();

        // 1 ---------------------------------------------------------------
        L.add(new Lesson("La portée : cinq lignes pour écrire les sons",
            "<b>Objectif :</b> comprendre où l'on écrit les notes.<br><br>"
            + "La musique s'écrit sur une <b>portée</b> : cinq lignes horizontales qui forment quatre espaces, les <b>interlignes</b>. "
            + "On compte toujours <b>de bas en haut</b> : 1re ligne en bas, 5e ligne en haut.<br><br>"
            + "Une note se place soit <b>sur une ligne</b> (la ligne traverse la note), soit <b>dans un interligne</b> (entre deux lignes).<br><br>"
            + "<b>Règle d'or :</b> plus la note est haute sur la portée, plus le son est <b>aigu</b> ; plus elle est basse, plus le son est <b>grave</b>.<br><br>"
            + "Une note donne deux informations : sa <b>place</b> (quelle hauteur) et sa <b>forme</b> (quelle durée). Pour l'instant, on ne regarde que la place.<br><br>"
            + "<b>Exemples :</b> touchez « Les 5 lignes » puis « Les 4 interlignes » : le son monte quand les notes montent.<br><br>"
            + "<b>À retenir</b><br>• 5 lignes et 4 interlignes, comptés de bas en haut.<br>• Haut = aigu, bas = grave.<br>"
            + "• Une clé, placée au début, dit quel nom donner à chaque place (leçons 3 et 4).",
            Arrays.asList(
                ex("Les 5 lignes", "Chaque note est posée sur une ligne : 1re ligne, 2e, 3e, 4e, 5e. À chaque pas le son monte.",
                    treble("E4q G4q B4q D5q F5q"), 0, "", true),
                ex("Les 4 interlignes", "Chaque note est dans un espace entre deux lignes. Les espaces se comptent aussi de bas en haut.",
                    treble("F4q A4q C5q E5q"), 0, "", true),
                ex("Monter puis descendre", "Quand les notes montent sur la portée, le son devient plus aigu ; quand elles descendent, il devient plus grave.",
                    treble("G4q A4q B4q C5q D5q C5q B4q A4q G4q"), 0, "", true))));

        // 2 ---------------------------------------------------------------
        L.add(new Lesson("Les sept notes : do ré mi fa sol la si",
            "<b>Objectif :</b> connaître le nom des notes et leur ordre.<br><br>"
            + "Il n'y a que <b>7 noms de notes</b>, toujours dans le même ordre : <b>do – ré – mi – fa – sol – la – si</b>. Après si, on recommence à do, un peu plus aigu. "
            + "La distance entre deux « do » consécutifs s'appelle une <b>octave</b> (8 notes en comptant les deux do).<br><br>"
            + "Ces noms viennent des premières syllabes d'un hymne latin, « Ut queant laxis » : ut, ré, mi, fa, sol, la. « Ut » est devenu « do » plus tard, et « si » a été ajouté.<br><br>"
            + "Les pays anglo-saxons et l'Allemagne utilisent des lettres : <b>do = C, ré = D, mi = E, fa = F, sol = G, la = A, si = B</b>. Très utile pour lire les noms d'accords (C, G, F...).<br><br>"
            + "<b>Monter</b> (ascendant) : do ré mi fa sol la si. <b>Descendre</b> (descendant) : si la sol fa mi ré do. Chanter les notes avec leurs noms, c'est <b>solfier</b>.<br><br>"
            + "<b>À retenir</b><br>• do ré mi fa sol la si, puis do.<br>• C D E F G A B.<br>• Entre deux do : une octave.",
            Arrays.asList(
                ex("Gamme de do montante", "Do, ré, mi, fa, sol, la, si, do : on monte degré par degré jusqu'à l'octave.",
                    treble("C4q D4q E4q F4q G4q A4q B4q C5q"), 0, "", true),
                ex("Gamme de do descendante", "On redescend : do, si, la, sol, fa, mi, ré, do.",
                    treble("C5q B4q A4q G4q F4q E4q D4q C4q"), 0, "", true),
                ex("Do ré mi do (début de Frère Jacques)", "Quatre notes que vous connaissez déjà : do ré mi do, deux fois.",
                    treble("C4q D4q E4q C4q C4q D4q E4q C4q"), 0, "", true))));

        // 3 ---------------------------------------------------------------
        L.add(new Lesson("La clé de sol",
            "<b>Objectif :</b> savoir lire les notes avec la clé de sol.<br><br>"
            + "La clé placée au début de la portée donne le nom des notes. La <b>clé de sol</b> s'enroule autour de la <b>2e ligne</b> : cette ligne est donc un <b>sol</b>.<br><br>"
            + "À partir de ce repère :<br>"
            + "• Les lignes, de bas en haut : <b>mi – sol – si – ré – fa</b><br>"
            + "• Les interlignes : <b>fa – la – do – mi</b><br><br>"
            + "Astuce : les quatre interlignes dessinent le mot <b>FA-LA-DO-MI</b> (en anglais F-A-C-E, « face »).<br><br>"
            + "Sous la portée, sur une petite <b>ligne supplémentaire</b>, se trouve le <b>do central</b> (do4). On ajoute de telles lignes pour aller plus bas ou plus haut que la portée.<br><br>"
            + "La clé de sol sert pour les voix aiguës (soprano, alto), le violon, la flûte, la main droite du piano, la guitare...<br><br>"
            + "<b>Entraînement :</b> après avoir regardé les exemples, allez dans l'onglet Exercice et prononcez les notes au micro.<br><br>"
            + "<b>À retenir</b><br>• 2e ligne = sol.<br>• Lignes : mi sol si ré fa.<br>• Interlignes : fa la do mi.<br>• Do central : ligne supplémentaire sous la portée.",
            Arrays.asList(
                ex("Le sol, repère de la clé", "La clé de sol entoure la 2e ligne : cette note est un sol. Toutes les autres notes se lisent à partir d'elle.",
                    treble("G4h G4h"), 0, "", true),
                ex("Gamme de do en clé de sol", "Le do est sur une ligne supplémentaire sous la portée, le ré juste dessous la 1re ligne, puis on monte jusqu'au do de l'octave.",
                    treble("C4q D4q E4q F4q G4q A4q B4q C5q"), 0, "", true),
                ex("Les notes aiguës", "Au-dessus de la portée on continue : do, ré, mi, fa, sol. C'est le domaine du soprano.",
                    treble("C5q D5q E5q F5q G5q"), 0, "", true))));

        // 4 ---------------------------------------------------------------
        L.add(new Lesson("La clé de fa",
            "<b>Objectif :</b> lire les notes graves.<br><br>"
            + "La <b>clé de fa</b> est formée d'un point de départ et de deux petits points qui encadrent la <b>4e ligne</b> : cette ligne est un <b>fa</b> (celui qui est sous le do central).<br><br>"
            + "• Lignes, de bas en haut : <b>sol – si – ré – fa – la</b><br>"
            + "• Interlignes : <b>la – do – mi – sol</b><br><br>"
            + "<b>Attention :</b> la même place sur la portée donne une autre note selon la clé ! La 3e ligne est un si en clé de sol, mais un ré en clé de fa.<br><br>"
            + "La clé de fa sert pour les voix graves (basse, et parfois ténor), le violoncelle, la contrebasse, le trombone et la main gauche du piano.<br><br>"
            + "Le <b>do central</b> s'écrit sur une ligne supplémentaire <b>au-dessus</b> de la portée en clé de fa, alors qu'il est <b>sous</b> la portée en clé de sol. C'est exactement le même son.<br><br>"
            + "<b>À retenir</b><br>• 4e ligne = fa.<br>• Lignes : sol si ré fa la.<br>• Interlignes : la do mi sol.",
            Arrays.asList(
                ex("Le fa, repère de la clé", "Les deux points de la clé de fa encadrent la 4e ligne : c'est un fa.",
                    bass("F3h F3h"), 0, "", true),
                ex("Les 5 lignes en clé de fa", "De bas en haut : sol, si, ré, fa, la. Comparez avec la clé de sol (mi sol si ré fa) : tout est décalé.",
                    bass("G2q B2q D3q F3q A3q"), 0, "", true),
                ex("Gamme de do descendante", "Du do central (ligne supplémentaire au-dessus) vers le do grave : on lit si, la, sol, fa, mi, ré, do.",
                    bass("C4q B3q A3q G3q F3q E3q D3q C3q"), 0, "", true))));

        // 5 ---------------------------------------------------------------
        L.add(new Lesson("Do central, octaves et lignes supplémentaires",
            "<b>Objectif :</b> repérer les registres (grave, médium, aigu).<br><br>"
            + "Pour distinguer les « do » entre eux, on numérote les octaves : <b>do3</b> (grave), <b>do4</b> (milieu du clavier, le <b>do central</b>), <b>do5</b> (aigu). Le chiffre augmente à chaque do en montant.<br><br>"
            + "Quand la portée ne suffit pas, on ajoute de petites lignes : les <b>lignes supplémentaires</b>, au-dessus ou en dessous. Elles sont aussi larges que la note seulement.<br><br>"
            + "Le même do4 s'écrit sous la portée en clé de sol, ou au-dessus de la portée en clé de fa. Les deux portées réunies forment la <b>grande portée</b> du piano : le do central est exactement entre les deux.<br><br>"
            + "<b>L'octave :</b> deux notes de même nom, à une octave d'écart, sonnent « pareil » mais l'une est plus aiguë. C'est pourquoi les hommes et les femmes peuvent chanter la même mélodie ensemble, à une octave de distance.<br><br>"
            + "<b>À retenir</b><br>• do4 = do central.<br>• Une même note peut s'écrire dans deux clés.<br>• Chanter à l'octave = même mélodie, voix plus grave ou plus aiguë.",
            Arrays.asList(
                exMulti("Le do central dans les deux clés", "En haut, clé de sol : le do est sous la portée. En bas, clé de fa : le même do est au-dessus. Écoutez : les deux sonnent à l'unisson.",
                    vs(treble("C4w"), bass("C4w")), 0, "4/4", true, false, false),
                exMulti("La même mélodie, deux octaves d'écart", "Femmes en haut (do5), hommes en bas (do3) : même mélodie, mêmes noms, hauteurs différentes.",
                    vs(treble("C5q D5q E5q C5q"), bass("C3q D3q E3q C3q")), 0, "4/4", true, false, false))));

        // 6 ---------------------------------------------------------------
        L.add(new Lesson("Les durées : ronde, blanche, noire, croche",
            "<b>Objectif :</b> savoir combien de temps dure chaque note.<br><br>"
            + "La forme de la note indique sa <b>durée</b>. On compte en <b>temps</b> (battements réguliers, comme un pouls) :<br>"
            + "• <b>Ronde</b> : ovale vide, sans tige = 4 temps<br>"
            + "• <b>Blanche</b> : ovale vide avec tige = 2 temps<br>"
            + "• <b>Noire</b> : ovale plein avec tige = 1 temps<br>"
            + "• <b>Croche</b> : noire avec un crochet = ½ temps (deux croches = un temps)<br>"
            + "• <b>Double-croche</b> : deux crochets = ¼ de temps<br><br>"
            + "Chaque valeur vaut la moitié de la précédente : 1 ronde = 2 blanches = 4 noires = 8 croches.<br><br>"
            + "La <b>noire</b> est l'unité de base de la plupart des morceaux. Le <b>tempo</b> dit à quelle vitesse battent les temps (60 = un temps par seconde).<br><br>"
            + "La <b>tige</b> monte (à droite de la tête) si la note est sous la 3e ligne, elle descend (à gauche) si la note est sur la 3e ligne ou au-dessus.<br><br>"
            + "<b>Exemple :</b> écoutez 4 mesures de la même note : 1 ronde, puis 2 blanches, puis 4 noires, puis 8 croches. La durée totale est la même : 4 temps.<br><br>"
            + "<b>À retenir :</b> ronde 4 • blanche 2 • noire 1 • croche ½.",
            Arrays.asList(
                ex("4 temps de 4 façons", "Mesure 1 : une ronde. Mesure 2 : deux blanches. Mesure 3 : quatre noires. Mesure 4 : huit croches. Toujours 4 temps.",
                    treble("C5w C5h C5h C5q C5q C5q C5q C5e C5e C5e C5e C5e C5e C5e C5e"), 0, "4/4", false),
                ex("Noires et blanches : Frère Jacques", "Les premières notes de Frère Jacques : des noires (1 temps), puis une blanche (2 temps) sur le sol.",
                    treble("C4q D4q E4q C4q E4q F4q G4h"), 0, "4/4", true))));

        // 7 ---------------------------------------------------------------
        L.add(new Lesson("Les silences",
            "<b>Objectif :</b> écrire et compter les moments sans son.<br><br>"
            + "Le silence fait partie de la musique. À chaque valeur de note correspond un silence de même durée :<br>"
            + "• <b>Pause</b> = 4 temps : petit rectangle plein <b>suspendu</b> sous la 4e ligne<br>"
            + "• <b>Demi-pause</b> = 2 temps : rectangle <b>posé</b> sur la 3e ligne<br>"
            + "• <b>Soupir</b> = 1 temps : forme de zigzag<br>"
            + "• <b>Demi-soupir</b> = ½ temps : petit crochet avec un point<br><br>"
            + "Pour ne pas confondre : la pause « pend » (elle est lourde, 4 temps), la demi-pause est « posée » (2 temps).<br><br>"
            + "Pendant un silence, on <b>continue de compter</b> les temps sans chanter. Un chanteur respire souvent pendant un silence.<br><br>"
            + "<b>À retenir :</b> à chaque note son silence : pause 4 • demi-pause 2 • soupir 1 • demi-soupir ½.",
            Arrays.asList(
                ex("Notes et silences mêlés", "Do (1 temps), soupir (1 temps), mi (1 temps), soupir (1 temps) ; puis un sol de 2 temps et une demi-pause de 2 temps.",
                    treble("C4q rq E4q rq G4h rh"), 0, "4/4", true),
                ex("Les 4 silences", "Mesure 1 : une pause. Mesure 2 : deux demi-pauses. Mesure 3 : quatre soupirs. Mesure 4 : huit demi-soupirs. Rien ne sonne : on compte seulement.",
                    treble("rw rh rh rq rq rq rq re re re re re re re re"), 0, "4/4", false))));

        // 8 ---------------------------------------------------------------
        L.add(new Lesson("La mesure et le chiffrage",
            "<b>Objectif :</b> comprendre comment les temps sont regroupés.<br><br>"
            + "Les notes sont groupées en <b>mesures</b>, séparées par des <b>barres de mesure</b>. Chaque mesure contient le même nombre de temps. La fin du morceau est marquée par une <b>double barre</b>.<br><br>"
            + "Au début, deux chiffres superposés forment le <b>chiffrage de mesure</b> :<br>"
            + "• Le chiffre du <b>haut</b> = combien de temps dans une mesure.<br>"
            + "• Le chiffre du <b>bas</b> = quelle note vaut un temps (4 = la noire, 2 = la blanche, 8 = la croche).<br><br>"
            + "Les mesures les plus courantes : <b>2/4</b> (la marche : fort-faible), <b>3/4</b> (la valse : fort-faible-faible), <b>4/4</b> (la plus courante : fort-faible-moyen-faible).<br><br>"
            + "Le premier temps de chaque mesure est le <b>temps fort</b> : on l'appuie légèrement.<br><br>"
            + "<b>Exemples :</b> écoutez en 2/4, en 3/4 puis en 4/4, et comptez 1-2 / 1-2-3 / 1-2-3-4.<br><br>"
            + "<b>À retenir :</b> 2/4 = 2 noires par mesure • 3/4 = 3 noires • 4/4 = 4 noires.",
            Arrays.asList(
                ex("En 2/4 : la marche", "Deux temps par mesure : 1-2 / 1-2...",
                    treble("C4q D4q E4q C4q E4q F4q G4h"), 0, "2/4", true),
                ex("En 3/4 : la valse", "Trois temps par mesure : 1-2-3 / 1-2-3... La blanche pointée dure toute la mesure.",
                    treble("C4q E4q G4q C5h rq G4q E4q C4q C4h."), 0, "3/4", true),
                ex("En 4/4 : la mesure la plus courante", "Quatre temps par mesure, avec les croches de Frère Jacques.",
                    treble("C5q D5q E5q C5q E5q F5q G5h G5e A5e G5e F5e E5q C5q C5q G4q C5h"), 0, "4/4", true))));

        // 9 ---------------------------------------------------------------
        L.add(new Lesson("Le point et la liaison",
            "<b>Objectif :</b> allonger une note.<br><br>"
            + "<b>Le point</b> placé à droite d'une note lui ajoute <b>la moitié de sa valeur</b> :<br>"
            + "• blanche pointée = 2 + 1 = 3 temps<br>• noire pointée = 1 + ½ = 1 temps et demi<br>• ronde pointée = 6 temps<br><br>"
            + "<b>La liaison de prolongation</b> est un petit arc qui relie deux notes de <b>même hauteur</b> : on chante la première et on la tient, on ne rechante pas la seconde. Les durées s'additionnent (sol blanche + sol noire = 3 temps), même au-delà d'une barre de mesure.<br><br>"
            + "<b>Ne pas confondre</b> avec la liaison de phrasé (arc entre notes différentes), qui veut dire « chantez lié, sans coupure ». En chant, plusieurs notes chantées sur une seule syllabe forment un <b>mélisme</b>.<br><br>"
            + "<b>À retenir :</b> point = valeur × 1,5 • liaison = on additionne les durées.",
            Arrays.asList(
                ex("Notes pointées", "Mesure 1 : blanche pointée (3 temps) + noire. Mesure 3 : noire pointée (1,5 temps) + croche (0,5 temps) : le rythme sautillant.",
                    treble("C4h. E4q G4h. E4q C4q. D4e E4h C4w"), 0, "4/4", true),
                ex("Liaison de prolongation", "Le sol de la mesure 1 est lié à celui de la mesure 2 : on le chante une seule fois, 2 + 1 = 3 temps.",
                    treble("C4q E4q G4h~ G4q E4q C4h"), 0, "4/4", true))));

        // 10 --------------------------------------------------------------
        L.add(new Lesson("Les altérations : dièse, bémol, bécarre",
            "<b>Objectif :</b> modifier une note d'un demi-ton.<br><br>"
            + "• Le <b>dièse (♯)</b> monte la note d'un demi-ton.<br>"
            + "• Le <b>bémol (♭)</b> descend la note d'un demi-ton.<br>"
            + "• Le <b>bécarre (♮)</b> annule l'altération : la note redevient naturelle.<br><br>"
            + "Le signe se place <b>avant</b> la note, sur la même ligne ou le même interligne. Il vaut pour toute la <b>mesure</b> (pour cette hauteur exacte) ; la barre de mesure suivante l'annule.<br><br>"
            + "On dit « fa dièse », « si bémol »... Sur un piano, ce sont les touches noires.<br><br>"
            + "Un même son peut avoir deux noms : <b>do♯ = ré♭</b>. On dit que ces notes sont <b>enharmoniques</b>.<br><br>"
            + "<b>À retenir :</b> ♯ monte d'un demi-ton • ♭ descend d'un demi-ton • ♮ annule • valable jusqu'à la fin de la mesure.",
            Arrays.asList(
                ex("Les dièses", "Do♯, ré♯, fa♯, sol♯, la♯ : chaque dièse est un demi-ton plus haut que la note naturelle.",
                    treble("C#4q D#4q F#4q G#4q A#4q"), 0, "", true),
                ex("Les bémols", "Mi♭, la♭, si♭ : chaque bémol est un demi-ton plus bas que la note naturelle.",
                    treble("Eb4q Ab4q Bb4q"), 0, "", true),
                ex("Le bécarre dans la mesure", "Le premier fa♯ porte le dièse, le deuxième aussi (même mesure, pas besoin de le réécrire). Le bécarre annule : le fa suivant est naturel.",
                    treble("F#4q F#4q F4q F4q"), 0, "4/4", true))));

        // 11 --------------------------------------------------------------
        L.add(new Lesson("Tons et demi-tons",
            "<b>Objectif :</b> mesurer la distance entre les notes.<br><br>"
            + "Le plus petit écart de la musique occidentale est le <b>demi-ton</b> : c'est la touche voisine du piano (noire ou blanche). Deux demi-tons font un <b>ton</b>.<br><br>"
            + "Entre les notes naturelles :<br>"
            + "do–ré : 1 ton • ré–mi : 1 ton • <b>mi–fa : ½ ton</b> • fa–sol : 1 ton • sol–la : 1 ton • la–si : 1 ton • <b>si–do : ½ ton</b>.<br><br>"
            + "Retenez : les deux demi-tons naturels sont <b>mi–fa</b> et <b>si–do</b> (aucune touche noire entre eux).<br><br>"
            + "L'octave contient 12 demi-tons. La <b>gamme chromatique</b> les joue tous, un par un.<br><br>"
            + "<b>À retenir :</b> 1 ton = 2 demi-tons • demi-tons naturels : mi–fa et si–do • octave = 12 demi-tons.",
            Arrays.asList(
                ex("Ton, ton, demi-ton", "Do–ré : un ton. Ré–mi : un ton. Mi–fa : un demi-ton (la montée est plus petite).",
                    treble("C4q D4q E4q F4q"), 0, "", true),
                ex("Les deux demi-tons naturels", "Si–do et mi–fa : deux notes voisines sans touche noire entre elles.",
                    treble("B3q C4q E4q F4q"), 0, "", true),
                ex("La gamme chromatique", "12 demi-tons : on joue toutes les touches, blanches et noires, de do à do.",
                    treble("C4e C#4e D4e D#4e E4e F4e F#4e G4e G#4e A4e A#4e B4e C5q"), 0, "", true))));

        // 12 --------------------------------------------------------------
        L.add(new Lesson("La gamme majeure et l'armure",
            "<b>Objectif :</b> comprendre ce qui rend une gamme « majeure ».<br><br>"
            + "La <b>gamme majeure</b> suit toujours le même schéma d'écarts : <b>ton – ton – demi-ton – ton – ton – ton – demi-ton</b>. Les deux demi-tons tombent entre les degrés 3–4 et 7–8.<br><br>"
            + "Sur do, aucune altération n'est nécessaire : do majeur n'utilise que des touches blanches. Si l'on part de sol, il faut un <b>fa♯</b> pour respecter le schéma ; si l'on part de fa, il faut un <b>si♭</b>.<br><br>"
            + "Plutôt que d'écrire l'altération à chaque fois, on la place une fois pour toutes au début, après la clé : c'est l'<b>armure</b>. Un dièse (fa♯) : sol majeur. Un bémol (si♭) : fa majeur. Deux dièses (fa♯, do♯) : ré majeur...<br><br>"
            + "Les degrés ont un nom : I tonique, II sus-tonique, III médiante, IV sous-dominante, V dominante, VI sus-dominante, VII sensible. Les plus importants : <b>I, IV et V</b>, qui portent les accords principaux (leçon 18).<br><br>"
            + "Il existe aussi des gammes <b>mineures</b> (par exemple la mineur, sans altération), à la couleur plus sombre.<br><br>"
            + "<b>À retenir :</b> T T ½ T T T ½ • armure = altérations écrites une fois au début.",
            Arrays.asList(
                ex("Do majeur : aucune altération", "Que des notes naturelles. Les demi-tons sont entre mi et fa, puis si et do.",
                    treble("C4q D4q E4q F4q G4q A4q B4q C5q"), 0, "4/4", true),
                ex("Sol majeur : un dièse à l'armure", "Le dièse écrit après la clé (sur le fa) s'applique à tous les fa : le fa♯ est placé juste avant le sol final.",
                    treble("G4q A4q B4q C5q D5q E5q F#5q G5q"), 1, "4/4", true),
                ex("Fa majeur : un bémol à l'armure", "Le bémol écrit après la clé (sur le si) s'applique à tous les si : on chante si♭, ce qui donne le demi-ton entre la et si♭.",
                    treble("F4q G4q A4q Bb4q C5q D5q E5q F5q"), -1, "4/4", true))));

        // 13 --------------------------------------------------------------
        L.add(new Lesson("Les intervalles",
            "<b>Objectif :</b> mesurer la distance entre deux notes.<br><br>"
            + "Un <b>intervalle</b> est la distance entre deux notes. On le nomme en comptant les notes, en incluant la première et la dernière : do→mi = 3 notes (do, ré, mi) = une <b>tierce</b>.<br><br>"
            + "1 = unisson • 2 = seconde • 3 = tierce • 4 = quarte • 5 = quinte • 6 = sixte • 7 = septième • 8 = octave<br><br>"
            + "<b>Qualité :</b> seconde, tierce, sixte, septième sont <b>majeures</b> ou <b>mineures</b> (do–mi : tierce majeure, 2 tons ; mi–sol : tierce mineure, 1 ton ½). Quarte, quinte, octave sont <b>justes</b> (do–fa, do–sol, do–do).<br><br>"
            + "Un intervalle est <b>mélodique</b> quand on joue les notes l'une après l'autre, <b>harmonique</b> quand elles sonnent ensemble.<br><br>"
            + "<b>Astuce sur la portée :</b> pour un intervalle impair (tierce, quinte...), les deux notes sont toutes les deux sur une ligne ou toutes les deux dans un interligne. Pour un intervalle pair (seconde, quarte...), l'une est sur une ligne, l'autre dans un interligne.<br><br>"
            + "<b>Important pour la suite :</b> l'alto chante souvent une <b>tierce</b> ou une <b>sixte</b> sous le soprano.",
            Arrays.asList(
                ex("Les intervalles depuis do", "Chaque mesure : do puis une autre note. Seconde (ré), tierce (mi), quarte (fa), quinte (sol), sixte (la), septième (si), octave (do).",
                    treble("C4q D4q C4q E4q C4q F4q C4q G4q C4q A4q C4q B4q C4q C5q"), 0, "2/4", true),
                exMulti("Tierces : l'alto une tierce sous le soprano", "Sol–mi, la–fa, si–sol : à chaque temps, l'alto est une tierce en dessous du soprano. Sonne doux et plein.",
                    vs(Score.parseVoice("Soprano", "treble", "G4q A4q B4q G4q", ""), Score.parseVoice("Alto", "treble", "E4q F4q G4q E4q", "")), 0, "4/4", true, false, false),
                exMulti("Sixtes : l'alto une sixte sous le soprano", "Do5–mi4, ré5–fa4, mi5–sol4 : les deux voix sont plus espacées, le son est plus ouvert.",
                    vs(Score.parseVoice("Soprano", "treble", "C5q D5q E5q C5q", ""), Score.parseVoice("Alto", "treble", "E4q F4q G4q E4q", "")), 0, "4/4", true, false, false))));

        // 14 --------------------------------------------------------------
        L.add(new Lesson("Nuances, tempo et expression",
            "<b>Objectif :</b> savoir comment interpréter une partition.<br><br>"
            + "<b>Les nuances</b> (le volume) : <b>pp</b> très doux, <b>p</b> doux, <b>mp</b> moyennement doux, <b>mf</b> moyennement fort, <b>f</b> fort, <b>ff</b> très fort. "
            + "<b>Crescendo</b> : de plus en plus fort. <b>Decrescendo</b> (ou diminuendo) : de moins en moins fort.<br><br>"
            + "<b>Le tempo</b> (la vitesse), en italien : <b>Largo</b> très lent, <b>Adagio</b> lent, <b>Andante</b> allant (au pas), <b>Moderato</b> modéré, <b>Allegro</b> vif, <b>Presto</b> très rapide. On l'écrit aussi en battements par minute : noire = 60 veut dire 60 noires par minute.<br><br>"
            + "<b>L'articulation :</b> <b>legato</b> (lié), <b>staccato</b> (détaché, avec un point sur la note), <b>accent</b>, <b>point d'orgue</b> (on tient la note plus longtemps, à volonté).<br><br>"
            + "<b>Les reprises :</b> deux barres suivies de points signalent qu'on rejoue la partie. <b>D.C.</b> (da capo) : retour au début. <b>Fine</b> : la fin.<br><br>"
            + "Les chanteurs respirent à la fin des phrases musicales : on le note avec une virgule.<br><br>"
            + "<b>Exemples :</b> même phrase en Andante, puis en Allegro.",
            Arrays.asList(
                exTempo("Andante (lent, noire ≈ 70)", "Une phrase tranquille : on a le temps de bien articuler.",
                    treble("C4q D4q E4q C4q E4q F4q G4h"), "4/4", 850),
                exTempo("Allegro (vif, noire ≈ 140)", "La même phrase, deux fois plus vite : le caractère change complètement.",
                    treble("C4q D4q E4q C4q E4q F4q G4h"), "4/4", 430))));

        // 15 --------------------------------------------------------------
        L.add(new Lesson("Les quatre voix : soprano, alto, ténor, basse",
            "<b>Objectif :</b> connaître les quatre voix du chœur et leur étendue.<br><br>"
            + "Un chœur mixte chante à <b>4 voix</b>, de la plus aiguë à la plus grave : on dit <b>SATB</b>.<br><br>"
            + "• <b>Soprano</b> (voix de femme aiguë) : environ do4 → la5. Clé de sol. Elle porte souvent la mélodie.<br>"
            + "• <b>Alto</b> (voix de femme grave) : environ sol3 → ré5. Clé de sol.<br>"
            + "• <b>Ténor</b> (voix d'homme aiguë) : environ do3 → sol4. On l'écrit en clé de sol avec un petit « 8 » dessous : la note écrite est une octave plus haute que celle qui sonne.<br>"
            + "• <b>Basse</b> (voix d'homme grave) : environ mi2 → ré4. Clé de fa.<br><br>"
            + "Sur la partition, de haut en bas : <b>S – A – T – B</b>. En principe, les voix ne se croisent pas : le soprano est au-dessus de l'alto, l'alto au-dessus du ténor, le ténor au-dessus de la basse.<br><br>"
            + "La <b>tessiture</b> est la zone où une voix est à l'aise ; l'<b>étendue</b> est l'ensemble des notes qu'elle peut chanter. Si une partie est trop haute ou trop basse pour vous, chantez-la à l'octave.<br><br>"
            + "<b>Exemples :</b> touchez chaque voix pour voir et entendre quelques notes de son étendue.",
            Arrays.asList(
                exMulti("Soprano", "Clé de sol. Du do4 au sol5 : la voix de femme la plus aiguë.",
                    vs(Score.parseVoice("Soprano", "treble", "C4q G4q C5q G5q", "")), 0, "", true, false, false),
                exMulti("Alto", "Clé de sol, mais plus grave que le soprano : du sol3 au ré5.",
                    vs(Score.parseVoice("Alto", "treble", "G3q D4q G4q D5q", "")), 0, "", true, false, false),
                exMulti("Ténor", "Clé de sol avec un petit 8 : écrit une octave plus haut qu'il ne sonne. Ici, du do3 au sol4 (sons réels).",
                    vs(Score.parseVoice("Ténor", "treble8", "C3q G3q C4q G4q", "")), 0, "", true, false, false),
                exMulti("Basse", "Clé de fa : du mi2 au si3.",
                    vs(Score.parseVoice("Basse", "bass", "E2q B2q E3q B3q", "")), 0, "", true, false, false),
                exMulti("Les quatre ensemble : l'accord de do", "Soprano do, alto sol, ténor mi, basse do : de haut en bas S-A-T-B, sans croisement.",
                    vs(Score.parseVoice("Soprano", "treble", "C5w", ""), Score.parseVoice("Alto", "treble", "G4w", ""),
                        Score.parseVoice("Ténor", "treble8", "E4w", ""), Score.parseVoice("Basse", "bass", "C3w", "")),
                    0, "4/4", true, false, false))));

        // 16 --------------------------------------------------------------
        L.add(new Lesson("Du soprano à l'alto, au ténor et à la basse",
            "<b>Objectif :</b> trouver (ou reconnaître) l'alto, le ténor et la basse quand on connaît le soprano.<br><br>"
            + "Dans un chant à 4 voix de style choral, chaque voix chante <b>une note de l'accord</b>. Si l'on connaît la mélodie (soprano) et les accords, on peut trouver les autres voix :<br><br>"
            + "<b>1. Repérer l'accord</b> sous chaque note de la mélodie (ex. do–mi–sol = accord de Do, noté C).<br>"
            + "<b>2. Lister ses 3 notes.</b> Do (C) : do, mi, sol. Sol (G) : sol, si, ré. Fa (F) : fa, la, do.<br>"
            + "<b>3. L'alto</b> prend la note de l'accord qui est <b>juste sous le soprano</b>, à une tierce ou une sixte (ex. soprano do5 sur l'accord de Do → alto mi4).<br>"
            + "<b>4. Le ténor</b> prend une autre note de l'accord, <b>sous l'alto</b> et la plus proche.<br>"
            + "<b>5. La basse</b> chante la <b>fondamentale</b> (le nom de l'accord : accord de Sol → sol), tout en bas.<br>"
            + "<b>6. Vérifier :</b> pas de croisement ; au plus une octave entre soprano et alto, entre alto et ténor ; chaque voix bouge le moins possible ; éviter deux quintes ou deux octaves de suite entre deux mêmes voix.<br><br>"
            + "<b>Pour reconnaître chaque voix sur une partition :</b><br>"
            + "• Le <b>soprano</b> est la portée du haut, avec la mélodie la plus aiguë.<br>"
            + "• L'<b>alto</b> est la 2e portée en clé de sol : ses notes sont presque toujours plus basses que celles du soprano au même moment, souvent une tierce ou une sixte en dessous, avec le même rythme.<br>"
            + "• Le <b>ténor</b> est écrit en clé de sol avec un petit 8 (ou en clé d'ut) : il est sous l'alto.<br>"
            + "• La <b>basse</b> est en clé de fa : elle chante le plus souvent la fondamentale de l'accord.<br><br>"
            + "<b>Exemple en 5 étapes (Frère Jacques, mesures 1 à 4) :</b> touchez chaque étape pour voir les voix s'ajouter une à une.",
            Arrays.asList(
                exMulti("Étape 1 : la mélodie (soprano)", "On connaît seulement la mélodie. C'est la voix du haut.",
                    one(fjVoice(0, 0, 4, false)), 0, "4/4", true, true, true),
                exMulti("Étape 2 : l'accord sous chaque note", "Les lettres au-dessus sont les accords : C (do-mi-sol), G (sol-si-ré), F (fa-la-do). Ex. : le ré tombe sur l'accord de Sol.",
                    one(fjVoice(0, 0, 4, true)), 0, "4/4", true, true, true),
                exMulti("Étape 3 : l'alto", "L'alto prend une note de l'accord juste sous le soprano : sous do5 (accord C) il chante mi4 ; sous ré5 (accord G) il chante sol4 ; sous mi5 (C) il chante sol4.",
                    subset(frereJacques(0, 4), 0, 1), 0, "4/4", true, true, true),
                exMulti("Étape 4 : le ténor", "Le ténor prend une autre note de l'accord sous l'alto : sol, si, do... Il est écrit avec un petit 8 (une octave plus haut qu'il ne sonne).",
                    subset(frereJacques(0, 4), 0, 1, 2), 0, "4/4", true, true, true),
                exMulti("Étape 5 : la basse", "La basse chante la fondamentale de chaque accord : do sur C, sol sur G, la (accord de Fa renversé) sur F. Les quatre voix sont complètes.",
                    frereJacques(0, 4), 0, "4/4", true, true, true))));

        // 17 --------------------------------------------------------------
        L.add(new Lesson("Lire une partition à 4 voix",
            "<b>Objectif :</b> lire une partition de chœur dans son ensemble.<br><br>"
            + "Les quatre portées sont réunies par une barre verticale au début, et les barres de mesure traversent toutes les portées. Tout ce qui est <b>à la verticale</b> sonne <b>en même temps</b>.<br><br>"
            + "<b>Deux sens de lecture :</b><br>"
            + "• <b>Horizontal</b> : suivre une seule voix, de gauche à droite. C'est la mélodie de chaque chanteur.<br>"
            + "• <b>Vertical</b> : regarder toutes les notes d'un même instant. C'est l'accord, l'harmonie.<br><br>"
            + "<b>Ordre de lecture conseillé :</b><br>"
            + "1) le titre, le chiffrage (4/4) et l'armure ;<br>"
            + "2) les clés de chaque portée ;<br>"
            + "3) les paroles sous chaque voix ;<br>"
            + "4) votre voix, mesure par mesure, en comptant les temps ;<br>"
            + "5) les nuances et reprises.<br><br>"
            + "Dans Frère Jacques à 4 voix, les quatre voix chantent <b>les mêmes paroles au même rythme</b> (style homorythmique) : les syllabes sont alignées à la verticale. Faites défiler la partition vers la droite pour la parcourir.<br><br>"
            + "<b>Pour travailler :</b> lisez votre voix en solfège (do ré mi...), puis chantez-la sur les paroles. Repérez où votre voix est identique à une autre ou en tierce avec elle : c'est plus facile à chanter.",
            Arrays.asList(
                exMulti("Frère Jacques à 4 voix (8 mesures)", "Faites défiler vers la droite : la partition entière. Le curseur orange suit l'audio.",
                    frereJacques(0, 8), 0, "4/4", false, true, true),
                exMulti("Lecture verticale : les 2 dernières mesures", "Regardez à la verticale : au dernier temps, S do – A sol – T mi – B do. C'est l'accord de Do, qui termine le chant.",
                    frereJacques(6, 8), 0, "4/4", true, true, true))));

        // 18 --------------------------------------------------------------
        L.add(new Lesson("Les accords : ce qui rend les voix harmonieuses",
            "<b>Objectif :</b> comprendre ce qui relie les quatre voix.<br><br>"
            + "Un <b>accord</b> est un ensemble d'au moins trois notes jouées ensemble. L'<b>accord parfait</b> se construit en empilant deux <b>tierces</b> à partir d'une note appelée <b>fondamentale</b> : fondamentale – tierce – quinte. Do–mi–sol = accord de Do.<br><br>"
            + "• Accord <b>majeur</b> : tierce majeure en bas, puis tierce mineure (do–mi–sol). Son clair et joyeux.<br>"
            + "• Accord <b>mineur</b> : tierce mineure en bas, puis tierce majeure (la–do–mi). Son plus sombre.<br><br>"
            + "On peut bâtir un accord sur chaque degré de la gamme. Les trois principaux en do majeur : <b>I</b> = Do (do-mi-sol), <b>IV</b> = Fa (fa-la-do), <b>V</b> = Sol (sol-si-ré). Avec ces trois accords, on accompagne des centaines de chansons.<br><br>"
            + "À 4 voix, il y a 3 notes d'accord pour 4 chanteurs : une note est <b>doublée</b>, souvent la fondamentale. La <b>basse</b> chante la fondamentale.<br><br>"
            + "La suite <b>I – IV – V – I</b> est la plus utilisée : repos, éloignement, tension, retour au repos. Écoutez-la dans l'exemple : chaque voix bouge très peu.<br><br>"
            + "<b>À retenir :</b> accord = fondamentale + tierce + quinte • majeur = joyeux, mineur = sombre • I IV V I.",
            Arrays.asList(
                exMulti("Do majeur, puis la mineur", "Do–mi–sol (majeur, clair), puis la–do–mi (mineur, plus sombre). Remarquez comme les voix changent peu de place.",
                    vs(Score.parseVoice("Soprano", "treble", "C5w C5w", ""), Score.parseVoice("Alto", "treble", "G4w E4w", ""),
                        Score.parseVoice("Ténor", "treble8", "E4w A3w", ""), Score.parseVoice("Basse", "bass", "C3w A2w", "")),
                    0, "4/4", true, false, false),
                exMulti("I – IV – V – I : Do, Fa, Sol, Do", "Les quatre accords de base. La basse chante la fondamentale (do, fa, sol, do) ; les trois autres voix bougent par petits pas.",
                    vs(Score.parseVoice("Soprano", "treble", "C5w@C C5w@F B4w@G C5w@C", ""),
                        Score.parseVoice("Alto", "treble", "G4w A4w G4w G4w", ""),
                        Score.parseVoice("Ténor", "treble8", "E4w F4w D4w E4w", ""),
                        Score.parseVoice("Basse", "bass", "C3w F3w G3w C3w", "")),
                    0, "4/4", true, false, false))));

        // 19 --------------------------------------------------------------
        L.add(new Lesson("De la chanson écrite à la partition",
            "<b>Objectif :</b> transformer un texte de chanson en partition.<br><br>"
            + "Voici le chemin, avec « Au clair de la lune » (chanson traditionnelle) :<br><br>"
            + "<b>1. Les paroles :</b> « Au clair de la lune, mon ami Pierrot ».<br>"
            + "<b>2. Découper en syllabes :</b> Au – clair – de – la – lu – ne – mon – a – mi – Pier – rot.<br>"
            + "<b>3. Une note par syllabe :</b> on choisit une hauteur pour chacune : do do do ré mi ré – do mi ré ré do.<br>"
            + "<b>4. Le rythme :</b> les syllabes qui terminent la phrase sont plus longues : « lu » et « ne » en blanches, « rot » en ronde.<br>"
            + "<b>5. Les mesures :</b> en 4/4, on groupe 4 temps par mesure.<br>"
            + "<b>6. Les paroles sous les notes :</b> chaque syllabe s'écrit sous sa note.<br><br>"
            + "Ensuite, le chanteur : 1) lit les notes en solfège, 2) dit le texte en rythme, 3) chante.<br><br>"
            + "<b>Dans les exemples :</b> le curseur orange suit l'audio. La voix de l'application chante les voyelles des syllabes (a, e, i, o, ou...) sur les bonnes notes : c'est un guide, pas une vraie voix, pour vous aider à chanter avec elle.<br><br>"
            + "<b>Exercice :</b> écrivez les paroles d'une chanson que vous connaissez, découpez en syllabes, puis cherchez les notes à l'oreille avec le clavier de l'onglet Cours.",
            Arrays.asList(
                exMulti("Au clair de la lune : paroles et notes", "Chaque syllabe est écrite sous sa note. Les deux syllabes « lu-ne » sont des blanches, « rot » est une ronde.",
                    one(Score.parseVoice("", "treble", "C4q C4q C4q D4q E4h D4h C4q E4q D4q D4q C4w",
                        "Au clair de la lu ne mon a mi Pier rot")), 0, "4/4", true, true, true),
                exMulti("Frère Jacques : mélodie, paroles et noms", "La même mélodie avec, sous chaque note, le nom de la note et la syllabe à chanter.",
                    one(fjVoice(0, 0, 8, false)), 0, "4/4", true, true, true),
                exMulti("Frère Jacques : juste les notes (solfège)", "Sans les paroles : lisez à voix haute do ré mi do, do ré mi do, mi fa sol...",
                    one(Score.parseVoice("", "treble", join(FJ_S, 0, 8).replaceAll("@\\S+", ""), "")), 0, "4/4", true, false, false))));

        // 20 --------------------------------------------------------------
        L.add(new Lesson("Chanter à 4 voix : lire et chanter chaque pupitre",
            "<b>Objectif :</b> apprendre sa voix dans un chœur.<br><br>"
            + "Méthode de travail d'un choriste, avec Frère Jacques à 4 voix :<br><br>"
            + "<b>1. Écouter</b> chaque voix seule en suivant la portée : le curseur orange avance sur les notes.<br>"
            + "<b>2. Lire en solfège</b> à voix haute : do ré mi do... en battant la pulsation. L'onglet Chants (bouton « Lire la portée ») corrige votre lecture.<br>"
            + "<b>3. Chanter avec le guide</b> : l'appli joue votre voix ; chantez en même temps, d'abord sur « la », puis avec les paroles.<br>"
            + "<b>4. Chanter sans guide</b> en écoutant les trois autres voix.<br>"
            + "<b>5. Assembler :</b> d'abord deux voix (S+A puis T+B), puis les quatre.<br><br>"
            + "<b>Conseils :</b> respirez à la fin des phrases (après « Jacques » et « vous »), articulez les consonnes, chantez doucement pour entendre les autres. Si une note est trop haute ou trop basse, chantez-la à l'octave.<br><br>"
            + "Frère Jacques est aussi un <b>canon</b> : on peut la chanter en décalé, un groupe commençant quand le précédent finit la première phrase.<br><br>"
            + "<b>Bilan des 20 leçons :</b> vous savez lire la portée, les clés de sol et de fa, les durées et silences, les mesures, les altérations, les gammes et intervalles, reconnaître les 4 voix, trouver l'alto, le ténor et la basse à partir du soprano, et chanter une partition. Continuez dans l'onglet Chants.",
            Arrays.asList(
                exMulti("Soprano seul", "La mélodie : c'est la voix du haut. Lisez-la en solfège, puis chantez-la avec les paroles.",
                    subset(frereJacques(0, 8), 0), 0, "4/4", true, true, true),
                exMulti("Alto seul", "Souvent une tierce ou une sixte sous le soprano. Les notes tiennent dans une zone étroite : mi4 à si4.",
                    subset(frereJacques(0, 8), 1), 0, "4/4", true, true, true),
                exMulti("Ténor seul", "Écrit avec un petit 8 : il sonne une octave plus bas que la note écrite. Les notes bougent peu : sol3 à mi4.",
                    subset(frereJacques(0, 8), 2), 0, "4/4", true, true, true),
                exMulti("Basse seule", "Clé de fa. La basse chante la fondamentale de l'accord : do, sol, fa...",
                    subset(frereJacques(0, 8), 3), 0, "4/4", true, true, true),
                exMulti("Soprano + alto", "Deux voix aiguës ensemble : le plus souvent en tierces et en sixtes.",
                    subset(frereJacques(0, 8), 0, 1), 0, "4/4", false, true, true),
                exMulti("Ténor + basse", "Les deux voix graves : la basse est le fondement, le ténor remplit l'accord.",
                    subset(frereJacques(0, 8), 2, 3), 0, "4/4", false, true, true),
                exMulti("Les 4 voix ensemble", "Le chant complet : S, A, T, B. Chantez votre voix et écoutez les autres.",
                    frereJacques(0, 8), 0, "4/4", false, true, true))));

        enrich(L);
        return L;
    }

    // ------------------------------------------------------------------ compléments des 20 leçons

    /** Ajoute à chaque leçon des explications détaillées, des exercices et des exemples supplémentaires. */
    private static void enrich(List<Lesson> L) {
        String[] more = new String[20];
        List<List<Example>> extra = new ArrayList<>();
        for (int i = 0; i < 20; i++) extra.add(new ArrayList<Example>());

        // 1
        more[0] = "<br><br><b>Pour s'entraîner</b><br>"
            + "1) Dessinez une portée sur une feuille : cinq lignes parallèles, à distance égale.<br>"
            + "2) Placez une note sur la 1re ligne, puis dans le 1er interligne, sur la 2e ligne, etc., et chantez en montant : vous entendez chaque « marche ».<br>"
            + "3) Dans l'exemple « Ligne, interligne, ligne... », regardez la note alterner : sur une ligne, puis dans un espace.<br><br>"
            + "<b>Erreur fréquente :</b> compter les lignes de haut en bas. En musique, on compte toujours <b>de bas en haut</b>.<br><br>"
            + "<b>Pourquoi une portée ?</b> Sans lignes, impossible de savoir si une note est un peu plus haute ou beaucoup plus haute. Les lignes donnent des repères fixes, comme les graduations d'une règle.";
        extra.get(0).add(ex("Ligne, interligne, ligne...", "Une note après l'autre, on monte d'un degré : sur la 1re ligne, dans l'interligne au-dessus, sur la 2e ligne... Chaque pas change de place (ligne ↔ interligne).",
            treble("E4q F4q G4q A4q B4q C5q D5q E5q F5q"), 0, "", true));

        // 2
        more[1] = "<br><br><b>Pour retenir l'ordre</b><br>"
            + "Chantez chaque jour la gamme en montant et en descendant, en nommant les notes : c'est le meilleur moyen pour que l'ordre devienne un réflexe.<br><br>"
            + "<b>Sur un clavier de piano :</b> les touches blanches portent les 7 noms. Le do est la touche blanche juste à gauche d'un groupe de <b>2 touches noires</b>.<br><br>"
            + "<b>Petit test (sans regarder) :</b><br>"
            + "• Quelle note vient après mi ? → <b>fa</b><br>• Avant sol ? → <b>fa</b><br>• Après si ? → <b>do</b> (on recommence)<br>• Avant do ? → <b>si</b><br>• Entre ré et fa ? → <b>mi</b><br><br>"
            + "<b>Degrés :</b> on numérote aussi les notes d'une gamme : do = 1, ré = 2, mi = 3, fa = 4, sol = 5, la = 6, si = 7. Ces numéros servent pour les intervalles (leçon 13) et les accords (leçon 18).";

        // 3
        more[2] = "<br><br><b>Méthode pour lire vite en clé de sol</b><br>"
            + "1) Repérez le <b>sol</b> (2e ligne, là où la clé s'enroule).<br>"
            + "2) Comptez à partir de lui : la ligne au-dessus est si, l'espace entre les deux est la.<br>"
            + "3) Apprenez deux repères de plus : le <b>fa</b> sur la 5e ligne (la plus haute) et le <b>mi</b> sur la 1re ligne (la plus basse).<br>"
            + "4) Pour les autres notes, partez du repère le plus proche et comptez un par un.<br><br>"
            + "<b>Exercice :</b> lisez à voix haute les deux mesures « Lire : mi sol sol mi... » puis dites le nom de chaque note de la ligne « Notes aiguës » sans regarder les noms écrits.<br><br>"
            + "<b>Erreur fréquente :</b> oublier que les interlignes se lisent <b>fa – la – do – mi</b> et non l'inverse.";
        extra.get(2).add(ex("Lire : mi sol sol mi, fa la la fa", "Deux petites cellules : la première sur les lignes (mi, sol), la deuxième dans les interlignes (fa, la). Lisez en nommant chaque note.",
            treble("E4q G4q G4q E4q F4q A4q A4q F4q"), 0, "4/4", true));
        extra.get(2).add(ex("Au-dessus de la portée : la, sol, fa, mi", "Le la5 s'écrit sur une première ligne supplémentaire au-dessus de la portée. En redescendant on retrouve le sol, le fa, le mi.",
            treble("A5q G5q F5q E5q"), 0, "", true));

        // 4
        more[3] = "<br><br><b>Astuce de passage clé de sol → clé de fa</b><br>"
            + "À la même place sur la portée, le nom de la note en clé de fa est <b>deux degrés plus haut</b> qu'en clé de sol : la 1re ligne est un <b>mi</b> en clé de sol, un <b>sol</b> en clé de fa ; le 1er interligne est un <b>fa</b> en clé de sol, un <b>la</b> en clé de fa.<br><br>"
            + "<b>Repères en clé de fa :</b> la 4e ligne est le fa (entre les deux points de la clé), la 2e ligne est le si, et la 1re ligne est le sol.<br><br>"
            + "<b>Exercice :</b> lisez la gamme descendante puis la montée « do ré mi fa sol fa mi ré do » en solfège, en suivant les notes sur la portée.<br><br>"
            + "<b>Pour les basses et les ténors :</b> votre voix grave se lit surtout en clé de fa ; apprenez-la bien avant d'aborder les partitions de chœur.";
        extra.get(3).add(ex("Lire en clé de fa : do ré mi fa sol fa mi ré do", "Une phrase qui monte puis redescend, du do3 au sol3 : chaque note est écrite en clé de fa.",
            bass("C3q D3q E3q F3q G3q F3q E3q D3q C3w"), 0, "4/4", true));
        extra.get(3).add(ex("Descendre sous la portée", "Sous la portée en clé de fa, les notes continuent : sol, fa, mi (sur une ligne supplémentaire), ré...",
            bass("G2q F2q E2q D2q"), 0, "4/4", true));

        // 5
        more[4] = "<br><br><b>Les octaves en détail</b><br>"
            + "Le numéro d'octave change à chaque <b>do</b> : do3, ré3, mi3, fa3, sol3, la3, si3, puis <b>do4</b>... Le « la » du diapason est le <b>la4</b> : 440 vibrations par seconde (440 Hz). Les orchestres s'accordent dessus.<br><br>"
            + "<b>Étendue d'un piano :</b> du la0 (très grave) au do8 (très aigu). Les voix humaines n'occupent qu'une petite partie de cet espace : environ de mi2 (basse) à la5 (soprano).<br><br>"
            + "<b>Savoir où l'on est :</b> en clé de sol, la portée va de mi4 à fa5. En clé de fa, elle va de sol2 à la3. Le do4 est exactement entre les deux.<br><br>"
            + "<b>Exercice :</b> chantez une même note (par exemple sol) en bas de votre voix, puis en haut : même nom, deux octaves. Écoutez comme elles « se ressemblent ».";

        // 6
        more[5] = "<br><br><b>Comment compter</b><br>"
            + "Battez la pulsation avec le pied ou la main et comptez à voix haute : « 1 – 2 – 3 – 4 ». Pour les croches, ajoutez « et » entre les temps : « 1 et 2 et 3 et 4 et ».<br><br>"
            + "<b>Petit calcul :</b><br>"
            + "• blanche + noire = 2 + 1 = <b>3 temps</b><br>• noire + deux croches = 1 + 1 = <b>2 temps</b><br>• ronde = <b>4 noires</b> = 8 croches<br>• quatre noires + une blanche = 4 + 2 = <b>6 temps</b> (mesure et demie en 4/4)<br><br>"
            + "<b>Erreur fréquente :</b> confondre blanche et ronde. La blanche a une tige, la ronde n'en a pas.<br><br>"
            + "<b>Regroupement :</b> les croches s'écrivent souvent reliées par une barre horizontale (la ligature) pour mieux voir les temps.";
        extra.get(5).add(ex("Noires et croches : le rythme de « Sonnez les matines »", "Quatre croches (un temps chacune deux), puis deux noires. Comptez : 1 et 2 et 3 4.",
            treble("G4e A4e G4e F4e E4q C4q"), 0, "4/4", true));

        // 7
        more[6] = "<br><br><b>Bon à savoir</b><br>"
            + "• Une <b>pause</b> sert aussi à indiquer une mesure entièrement vide, quelle que soit la mesure (même en 3/4).<br>"
            + "• Pour s'en souvenir : la <b>pause</b> « pend » comme une chauve-souris à la ligne ; la <b>demi-pause</b> est « posée » comme un chapeau.<br><br>"
            + "<b>Exercice de comptage :</b> frappez dans vos mains uniquement sur les notes et restez silencieux sur les silences : « 1 (soupir) 3 (soupir) ». Si vous perdez la pulsation, regardez la mesure suivante : chaque mesure vaut toujours le même nombre de temps.<br><br>"
            + "<b>En chant :</b> les silences servent à respirer, à séparer les phrases et à laisser sonner l'accord. Ne les raccourcissez pas.";

        // 8
        more[7] = "<br><br><b>Chiffrage composé : 6/8</b><br>"
            + "En 6/8, la mesure contient six croches, groupées par trois : on ressent <b>deux grands temps</b> de trois croches (1-2-3, 4-5-6). C'est le rythme d'une barcarolle ou d'une berceuse.<br><br>"
            + "<b>L'anacrouse :</b> parfois un morceau commence par une mesure incomplète (une ou deux notes avant le premier temps fort). La dernière mesure est alors raccourcie pour compléter.<br><br>"
            + "<b>Exercice :</b> comptez à voix haute les exemples en 2/4, 3/4 et 4/4 en marquant légèrement le 1 de chaque mesure. Repérez les barres de mesure : chaque mesure doit totaliser le nombre de temps du chiffrage.";

        // 9
        more[8] = "<br><br><b>Calculs courants</b><br>"
            + "• noire pointée + croche = 1,5 + 0,5 = <b>2 temps</b><br>• blanche pointée + noire = 3 + 1 = <b>4 temps</b><br>• croche pointée + double-croche = 0,75 + 0,25 = <b>1 temps</b><br><br>"
            + "<b>Syncope :</b> quand une note commence sur un temps faible et se prolonge par une liaison sur le temps fort suivant, on obtient une syncope : le rythme « balance ».<br><br>"
            + "<b>Exercice :</b> écoutez l'exemple en 3/4 avec noire pointée : sentez le « balancement » long-court-long.";
        extra.get(8).add(ex("Valse : noire pointée, croche, noire", "En 3/4 : noire pointée (1,5 temps) + croche (0,5) + noire (1) = 3 temps. Puis une blanche pointée pour toute la mesure.",
            treble("C4q. D4e E4q G4h."), 0, "3/4", true));

        // 10
        more[9] = "<br><br><b>Sur le clavier du piano</b><br>"
            + "• <b>fa♯</b> = la touche noire juste à droite du fa<br>• <b>si♭</b> = la touche noire juste à gauche du si<br>• Entre mi et fa, et entre si et do, il n'y a pas de touche noire : ces notes sont déjà à un demi-ton.<br><br>"
            + "<b>Accident ou armure ?</b> Une altération écrite devant une note dans la mesure s'appelle un <b>accident</b> (valable jusqu'à la barre de mesure). Une altération écrite à gauche, après la clé, s'appelle l'<b>armure</b> (valable pour tout le morceau).<br><br>"
            + "<b>Exercice :</b> chantez do, do♯, ré, ré♯, mi : chaque pas est un demi-ton.";

        // 11
        more[10] = "<br><br><b>Ce que ça donne en pratique</b><br>"
            + "• do → sol = 7 demi-tons (quinte juste)<br>• do → mi = 4 demi-tons (tierce majeure)<br>• mi → sol = 3 demi-tons (tierce mineure)<br><br>"
            + "<b>Cas curieux :</b> mi♯ sonne comme fa, si♯ comme do, fa♭ comme mi, do♭ comme si. Ces notes existent surtout dans certaines armures.<br><br>"
            + "<b>Exercice :</b> sur un clavier, comptez les touches (blanches et noires) entre mi et fa, puis entre fa et sol : vous entendrez la différence entre un demi-ton et un ton.";

        // 12
        more[11] = "<br><br><b>Les armures à connaître</b><br>"
            + "• Do majeur : aucune altération<br>• Sol majeur : 1 dièse (fa♯)<br>• Ré majeur : 2 dièses (fa♯, do♯)<br>• La majeur : 3 dièses (fa♯, do♯, sol♯)<br>"
            + "• Fa majeur : 1 bémol (si♭)<br>• Si♭ majeur : 2 bémols (si♭, mi♭)<br>• Mi♭ majeur : 3 bémols (si♭, mi♭, la♭)<br><br>"
            + "<b>Ordre des dièses :</b> fa – do – sol – ré – la – mi – si. <b>Ordre des bémols</b> (l'inverse) : si – mi – la – ré – sol – do – fa.<br><br>"
            + "<b>Trouver la tonalité :</b> avec des dièses, la tonique est <b>un demi-ton au-dessus du dernier dièse</b> ; avec un seul bémol, c'est fa ; avec plusieurs bémols, la tonique est l'<b>avant-dernier bémol</b>.<br><br>"
            + "<b>Mineur relatif :</b> chaque tonalité majeure a un « cousin » mineur qui partage la même armure : do majeur et la mineur, sol majeur et mi mineur, fa majeur et ré mineur. Le mineur relatif est <b>une tierce mineure (3 demi-tons) plus bas</b>.";

        // 13
        more[12] = "<br><br><b>Tableau des intervalles (en demi-tons)</b><br>"
            + "seconde mineure 1 • seconde majeure 2 • tierce mineure 3 • tierce majeure 4 • quarte juste 5 • quinte juste 7 • sixte mineure 8 • sixte majeure 9 • septième mineure 10 • septième majeure 11 • octave 12.<br><br>"
            + "<b>Renversement :</b> si on place la note grave une octave plus haut, l'intervalle devient son « complément à 9 » : une tierce devient une sixte (3 + 6 = 9), une seconde devient une septième. C'est pourquoi tierces et sixtes sonnent de façon voisine.<br><br>"
            + "<b>Exercice :</b> écoutez « Intervalles harmoniques » : on entend ensemble une tierce majeure, une quinte, une octave. Remarquez comme la quinte et l'octave sont « vides » et stables, alors que la tierce est « colorée ».";
        extra.get(12).add(exMulti("Intervalles harmoniques : tierce, quinte, octave", "Deux notes en même temps : do–mi (tierce majeure), do–sol (quinte juste), do–do (octave).",
            vs(Score.parseVoice("", "treble", "E4h G4h C5h rh", ""), Score.parseVoice("", "treble", "C4h C4h C4h rh", "")), 0, "4/4", true, false, false));

        // 14
        more[13] = "<br><br><b>Mettre de l'expression</b><br>"
            + "• Chantez une même phrase deux fois : une fois <b>p</b> (doux), une fois <b>f</b> (fort). Le sens change : douceur, puis affirmation.<br>"
            + "• Un <b>crescendo</b> fait monter la tension vers la note importante de la phrase ; un <b>decrescendo</b> la détend.<br>"
            + "• Pour un <b>ritardando</b> (rall.), on ralentit progressivement, souvent à la fin d'un morceau.<br><br>"
            + "<b>Le métronome :</b> il bat des temps réguliers. Réglé à 60, il bat une fois par seconde ; à 120, deux fois par seconde.<br><br>"
            + "<b>Exercice :</b> chantez Frère Jacques en Andante, puis en Allegro, puis p puis f. Notez ce qui change dans le caractère.";

        // 15
        more[14] = "<br><br><b>Voix intermédiaires</b><br>"
            + "Entre ces quatre voix se placent parfois le <b>mezzo-soprano</b> (entre soprano et alto) et le <b>baryton</b> (entre ténor et basse). Les enfants chantent le plus souvent soprano ou alto.<br><br>"
            + "<b>Pourquoi 4 voix ?</b> Un accord de trois notes plus la note grave de la basse suffit à remplir l'espace sonore. Avec ces quatre lignes, on obtient un chœur complet sans instrument.<br><br>"
            + "<b>Trouver sa voix :</b> chantez en montant, sur « ah », en partant d'une note confortable, jusqu'à ce que ça devienne inconfortable : notez la plus haute et la plus basse note faciles. Comparez avec les étendues ci-dessus.<br><br>"
            + "<b>Le ténor en clé de sol :</b> la note écrite est lue une octave plus bas. Si vous lisez une note écrite comme un do4 (do central), vous chantez le do3.";

        // 16
        more[15] = "<br><br><b>Récapitulatif : trouver chaque voix</b><br>"
            + "<b>Alto :</b> une des deux autres notes de l'accord, la plus proche sous le soprano (souvent une tierce ou une sixte en dessous).<br>"
            + "<b>Ténor :</b> la note de l'accord qui reste, sous l'alto, sans croiser.<br>"
            + "<b>Basse :</b> la fondamentale (ou parfois une autre note de l'accord : c'est un renversement).<br><br>"
            + "<b>Contrôle final, mesure par mesure :</b> chaque accord a-t-il ses trois notes (fondamentale, tierce, quinte) ? Une voix croise-t-elle une autre ? Les voix bougent-elles peu ?<br><br>"
            + "<b>Deuxième exemple : « Au clair de la lune ».</b> Suivez les mêmes cinq étapes : la mélodie, les accords (Do en do–mi–sol, Sol en sol–si–ré), puis l'alto, le ténor et la basse. Au dernier accord, le soprano chante do, l'alto mi, le ténor sol et la basse do : l'accord de Do complet.";
        extra.get(15).add(exMulti("Au clair de la lune, étape 1 : la mélodie (soprano)", "On part de la mélodie seule : c'est la voix du haut.",
            one(acVoice(0, 0, 4, false)), 0, "4/4", true, true, true));
        extra.get(15).add(exMulti("Au clair de la lune, étape 2 : les accords", "C = Do (do-mi-sol), G = Sol (sol-si-ré). Le ré tombe sur l'accord de Sol, les autres notes sur celui de Do.",
            one(acVoice(0, 0, 4, true)), 0, "4/4", true, true, true));
        extra.get(15).add(exMulti("Au clair de la lune, étape 3 : l'alto", "Sous do5 (accord de Do) l'alto chante mi4 ; sous ré5 (accord de Sol) il chante sol4. Une sixte ou une quarte sous le soprano.",
            subset(auClair(0, 4), 0, 1), 0, "4/4", true, true, true));
        extra.get(15).add(exMulti("Au clair de la lune, étape 4 : le ténor", "Le ténor prend la note qui manque à l'accord : sol3 sous l'accord de Do, si3 sous celui de Sol. Écrit une octave plus haut avec le petit 8.",
            subset(auClair(0, 4), 0, 1, 2), 0, "4/4", true, true, true));
        extra.get(15).add(exMulti("Au clair de la lune, étape 5 : la basse", "La basse chante la fondamentale : do sur l'accord de Do, sol sur l'accord de Sol. Les quatre voix sont complètes.",
            auClair(0, 4), 0, "4/4", true, true, true));

        // 17
        more[16] = "<br><br><b>Exercice de lecture guidée</b><br>"
            + "Prenez « Au clair de la lune à 4 voix » (exemple ci-dessous) et répondez, mesure par mesure :<br>"
            + "1) Quelle est la mesure ? (4/4)<br>2) Combien de temps dure chaque mesure ? (4 temps)<br>"
            + "3) Quelle est la note la plus haute du soprano ? (mi5, mesure 2)<br>4) Quelle voix chante en clé de fa ? (la basse)<br>"
            + "5) Sur quelles syllabes les quatre voix chantent-elles ensemble ? (partout : même rythme)<br><br>"
            + "<b>Méthode de lecture :</b> d'abord le rythme seul (en parlant les syllabes), puis les notes en solfège, puis les deux ensemble.<br><br>"
            + "<b>Lecture horizontale puis verticale :</b> suivez votre voix de gauche à droite, puis arrêtez-vous sur un temps précis et lisez les quatre notes de bas en haut : vous construisez l'accord.";
        extra.get(16).add(exMulti("Au clair de la lune à 4 voix (8 mesures)", "Deux phrases identiques sur des paroles différentes : défilez vers la droite, le curseur suit l'audio.",
            auClair(0, 8), 0, "4/4", false, true, true));
        extra.get(16).add(exMulti("Lecture verticale : le dernier accord", "Regardez à la verticale sur la dernière mesure : S do – A mi – T sol – B do. C'est l'accord de Do complet qui conclut le chant.",
            auClair(7, 8), 0, "4/4", true, true, true));

        // 18
        more[17] = "<br><br><b>Accord renversé</b><br>"
            + "Quand la basse ne chante pas la fondamentale mais la tierce ou la quinte de l'accord, on dit que l'accord est <b>renversé</b>. Exemple : accord de Fa (fa–la–do) avec la <b>la</b> à la basse. Le son est plus mobile, moins « posé ».<br><br>"
            + "<b>L'accord de septième de dominante (G7) :</b> on ajoute une quatrième note (fa) à l'accord de Sol (sol–si–ré–fa). Il crée une forte tension qui « demande » de retourner à l'accord de Do. Dans Frère Jacques, l'accord G7 apparaît sur « Sonnez les matines ».<br><br>"
            + "<b>Exercice :</b> chantez, à tour de rôle, la basse de « I – IV – V – I » (do, fa, sol, do) pendant qu'un camarade, ou l'appli, joue le reste. Remarquez la sensation de repos à la fin.";

        // 19
        more[18] = "<br><br><b>Comment l'appli écrit une chanson en texte</b><br>"
            + "Chaque note s'écrit en trois parties : <b>lettre – octave – durée</b>.<br>"
            + "• Lettres : C = do, D = ré, E = mi, F = fa, G = sol, A = la, B = si. Après la lettre, <b>#</b> = dièse, <b>b</b> = bémol.<br>"
            + "• Octave : 4 = octave du do central (C4 = do central).<br>"
            + "• Durée : <b>w</b> ronde, <b>h</b> blanche, <b>q</b> noire, <b>e</b> croche, <b>s</b> double-croche. Un point derrière = pointée. « r » à la place de la note = silence.<br>"
            + "Les syllabes sont écrites à part, dans le même ordre.<br><br>"
            + "<b>Exemple :</b> notes « C4q C4q C4q D4q E4h D4h » ; syllabes « Au clair de la lu ne ». L'appli place chaque syllabe sous sa note, dessine la portée et la joue.<br><br>"
            + "<b>Étapes pour écrire votre chanson :</b> 1) écrire les paroles ; 2) couper en syllabes ; 3) taper le rythme des syllabes ; 4) choisir une hauteur par syllabe ; 5) découper en mesures ; 6) vérifier que chaque mesure compte le bon nombre de temps ; 7) ajouter les accords, puis les autres voix.";
        extra.get(18).add(exMulti("Étape 3 : le rythme des syllabes (une seule note)", "On tape d'abord le rythme des paroles, sans se soucier de la hauteur : quatre noires, deux blanches, quatre noires, une ronde.",
            one(Score.parseVoice("", "treble", "G4q G4q G4q G4q G4h G4h G4q G4q G4q G4q G4w", "Au clair de la lu ne mon a mi Pier rot")), 0, "4/4", false, true, true));
        extra.get(18).add(exMulti("Au clair de la lune, seconde phrase", "Même mélodie, nouvelles paroles. Écoutez comme « pour é-cri-run mot » se chante avec le « e » muet avalé.",
            one(Score.parseVoice("", "treble", "C4q C4q C4q D4q E4h D4h C4q E4q D4q D4q C4w", "Prê te moi ta plu me pour é cri run mot")), 0, "4/4", true, true, true));
        extra.get(18).add(exMulti("Au clair de la lune : mélodie complète", "Les deux phrases, huit mesures : mélodie, paroles, noms des notes.",
            one(acVoice(0, 0, 8, false)), 0, "4/4", true, true, true));

        // 20
        more[19] = "<br><br><b>Travailler Au clair de la lune, voix par voix</b><br>"
            + "Même méthode que pour Frère Jacques : écouter la voix seule, la lire en solfège à voix haute, puis la chanter avec le guide, puis avec les autres voix. Chaque exemple ci-dessous affiche le <b>texte de solfège à lire</b> sous la portée.<br><br>"
            + "<b>Conseil final :</b> alternez les rôles. Chantez une semaine le soprano, la suivante la basse : vous comprendrez beaucoup mieux comment les voix s'emboîtent.";
        extra.get(19).add(exMulti("Au clair : soprano seul", "Lisez à voix haute : " + reading(acVoice(0, 0, 8, false)) + ". Puis chantez avec les paroles.",
            one(acVoice(0, 0, 8, false)), 0, "4/4", true, true, true));
        extra.get(19).add(exMulti("Au clair : alto seul", "Lisez à voix haute : " + reading(acVoice(1, 0, 8, false)) + ". L'alto reste dans une zone étroite, de mi4 à sol4.",
            one(acVoice(1, 0, 8, false)), 0, "4/4", true, true, true));
        extra.get(19).add(exMulti("Au clair : ténor seul", "Lisez à voix haute : " + reading(acVoice(2, 0, 8, false)) + ". Écrit avec le petit 8, il sonne une octave plus bas.",
            one(acVoice(2, 0, 8, false)), 0, "4/4", true, true, true));
        extra.get(19).add(exMulti("Au clair : basse seule", "Lisez à voix haute : " + reading(acVoice(3, 0, 8, false)) + ". La basse alterne do et sol : tonique et dominante.",
            one(acVoice(3, 0, 8, false)), 0, "4/4", true, true, true));
        extra.get(19).add(exMulti("Au clair : les 4 voix ensemble", "Le chant complet à quatre voix. Chantez votre pupitre et écoutez les trois autres.",
            auClair(0, 8), 0, "4/4", false, true, true));

        for (int i = 0; i < L.size() && i < 20; i++) {
            Lesson old = L.get(i);
            List<Example> all = new ArrayList<>(old.examples);
            all.addAll(extra.get(i));
            L.set(i, new Lesson(old.title, old.body + (more[i] == null ? "" : more[i]), all));
        }
    }
}
