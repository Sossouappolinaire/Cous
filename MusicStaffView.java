package com.solfege.master;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Affiche une ou plusieurs portées (soprano, alto, ténor, basse...) avec armure, chiffrage,
 * notes, silences, altérations, accords, syllabes et un curseur de lecture.
 * La vue est plus large que l'écran : on la place dans un HorizontalScrollView.
 */
public class MusicStaffView extends View {

    private static final int[] SHARP_STEPS = {3, 0, 4, 1, 5, 2, 6};   // fa do sol ré la mi si
    private static final int[] FLAT_STEPS = {6, 2, 5, 1, 4, 0, 3};    // si mi la ré sol do fa
    // hauteurs (degrés diatoniques, clé de sol) des dièses et des bémols dans l'armure
    private static final int[] SHARP_DIA = {10, 7, 11, 8, 5, 9, 6};
    private static final int[] FLAT_DIA = {6, 9, 5, 8, 4, 7, 3};

    private final float d;
    private final float sp;          // un interligne
    private final float px;          // largeur d'une double-croche
    private final float noteOffset;  // décalage de la première note après la barre de mesure

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint notePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hollowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stemPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint clefPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint clefFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lyricPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chordPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cursorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cursorGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    private List<Score.Voice> voices = new ArrayList<>();
    private int key = 0;
    private String time = "4/4";
    private boolean showNames = true;
    private boolean showLyrics = false;
    private boolean single = false;
    private int cursor = -1;

    public MusicStaffView(Context context, AttributeSet attrs) {
        super(context, attrs);
        d = getResources().getDisplayMetrics().density;
        sp = 9f * d;
        px = 13f * d;
        noteOffset = 1.7f * px;

        linePaint.setColor(Color.parseColor("#BFAE6A"));
        linePaint.setStrokeWidth(1.2f * d);

        barPaint.setColor(Color.parseColor("#6B6238"));
        barPaint.setStrokeWidth(1.4f * d);

        notePaint.setColor(Color.parseColor("#2F6B4F"));
        notePaint.setStyle(Paint.Style.FILL);

        hollowPaint.setColor(Color.parseColor("#2F6B4F"));
        hollowPaint.setStyle(Paint.Style.STROKE);
        hollowPaint.setStrokeWidth(1.8f * d);

        stemPaint.setColor(Color.parseColor("#2F6B4F"));
        stemPaint.setStrokeWidth(1.5f * d);
        stemPaint.setStyle(Paint.Style.STROKE);
        stemPaint.setStrokeCap(Paint.Cap.ROUND);

        clefPaint.setColor(Color.parseColor("#E08A1E"));
        clefPaint.setStyle(Paint.Style.STROKE);
        clefPaint.setStrokeWidth(0.55f * sp);
        clefPaint.setStrokeCap(Paint.Cap.ROUND);

        clefFill.setColor(Color.parseColor("#E08A1E"));
        clefFill.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.parseColor("#8A7A4A"));
        textPaint.setTextSize(12f * d);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);

        namePaint.setColor(Color.parseColor("#8A7A4A"));
        namePaint.setTextSize(10f * d);
        namePaint.setTextAlign(Paint.Align.LEFT);
        namePaint.setTypeface(Typeface.DEFAULT_BOLD);

        lyricPaint.setColor(Color.parseColor("#2B2A22"));
        lyricPaint.setTextSize(13f * d);
        lyricPaint.setTextAlign(Paint.Align.CENTER);

        chordPaint.setColor(Color.parseColor("#E08A1E"));
        chordPaint.setTextSize(13f * d);
        chordPaint.setTextAlign(Paint.Align.CENTER);
        chordPaint.setTypeface(Typeface.DEFAULT_BOLD);

        accPaint.setColor(Color.parseColor("#2F6B4F"));
        accPaint.setTextSize(2.6f * sp);
        accPaint.setTextAlign(Paint.Align.CENTER);

        timePaint.setColor(Color.parseColor("#2B2A22"));
        timePaint.setTextSize(2.3f * sp);
        timePaint.setTextAlign(Paint.Align.CENTER);
        timePaint.setTypeface(Typeface.DEFAULT_BOLD);

        cursorPaint.setColor(Color.parseColor("#F08A24"));
        cursorPaint.setStrokeWidth(2.2f * d);

        cursorGlow.setColor(Color.parseColor("#33F08A24"));
        cursorGlow.setStyle(Paint.Style.FILL);

        // portée par défaut : une note (do central) en clé de sol
        setSingle("treble", Score.code(4, 0, 0), true);
    }

    // ------------------------------------------------------------------ API

    /** Une ou plusieurs voix, avec armure (nombre de dièses > 0, de bémols < 0) et chiffrage. */
    public void setVoices(List<Score.Voice> v, int keySig, String timeSig, boolean names, boolean lyrics) {
        voices = new ArrayList<>(v);
        key = Math.max(-7, Math.min(7, keySig));
        time = timeSig == null ? "" : timeSig;
        showNames = names;
        showLyrics = lyrics;
        single = false;
        cursor = -1;
        requestLayout();
        invalidate();
    }

    /** Une seule note, centrée, sans mesure (exercices et clavier). */
    public void setSingle(String clef, int code, boolean showName) {
        voices = new ArrayList<>();
        voices.add(Score.single(clef, code));
        key = 0;
        time = "";
        showNames = showName;
        showLyrics = false;
        single = true;
        cursor = -1;
        requestLayout();
        invalidate();
    }

    public void setCursor(int sixteenths) {
        if (sixteenths != cursor) {
            cursor = sixteenths;
            invalidate();
        }
    }

    /** Position horizontale (dans la vue) d'un instant exprimé en doubles-croches. */
    public float xOfSixteenths(int sixteenths) {
        return leftArea() + sixteenths * px + noteOffset;
    }

    // ------------------------------------------------------------------ mise en page

    private float leftArea() {
        float w = 34f * d + Math.abs(key) * 0.95f * sp;
        if (!time.isEmpty()) w += 2.4f * sp;
        return w + 4f * d;
    }

    private int maxTotal() {
        int t = 0;
        for (Score.Voice v : voices) t = Math.max(t, v.total);
        return Math.max(t, 1);
    }

    private float contentWidth() {
        if (single) return leftArea() + 8f * sp;
        return leftArea() + maxTotal() * px + noteOffset + 14f * d;
    }

    private boolean hasChords(Score.Voice v) {
        for (Score.Note n : v.notes) if (!n.chord.isEmpty()) return true;
        return false;
    }

    private float blockHeight(int index) {
        float h = 3.4f * sp + 4f * sp + 3.4f * sp;
        if (showNames) h += 17f * d;
        if (showLyrics && (voices.size() == 1 || index == voices.size() - 1)) h += 20f * d;
        return h;
    }

    private float chordRowHeight() {
        return 17f * d;
    }

    private float totalHeight() {
        float h = 6f * d;
        for (int i = 0; i < voices.size(); i++) h += chordRowHeight() + blockHeight(i) + 2f * d;
        return h + 4f * d;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int wMode = MeasureSpec.getMode(widthMeasureSpec);
        int wSize = MeasureSpec.getSize(widthMeasureSpec);
        int w = (int) Math.ceil(contentWidth());
        if (wMode == MeasureSpec.EXACTLY) w = Math.max(w, wSize);
        else if (wMode == MeasureSpec.AT_MOST && single) w = wSize;
        int h = (int) Math.ceil(totalHeight());
        setMeasuredDimension(w, h);
    }

    // ------------------------------------------------------------------ dessin

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (voices.isEmpty()) return;

        float left = leftArea();
        float width = getWidth();
        float endX = single ? width - 8f * d : left + maxTotal() * px + noteOffset * 0.4f;
        int ml = Score.measureLength(time.isEmpty() ? "4/4" : time);

        float y = 6f * d;
        float firstTop = 0, lastBottom = 0;
        float[] topLines = new float[voices.size()];

        for (int vi = 0; vi < voices.size(); vi++) {
            Score.Voice v = voices.get(vi);
            float blockTop = y + chordRowHeight();
            float topLine = blockTop + 3.4f * sp;
            float bottomLine = topLine + 4f * sp;
            topLines[vi] = topLine;
            if (vi == 0) firstTop = topLine;
            lastBottom = bottomLine;

            drawStaff(canvas, v, vi, left, endX, topLine, bottomLine, ml);

            y = blockTop + blockHeight(vi) + 2f * d;
        }

        // trait de liaison à gauche quand il y a plusieurs portées
        if (voices.size() > 1) {
            canvas.drawLine(left - 3f * d, firstTop, left - 3f * d, lastBottom, barPaint);
        }

        // curseur de lecture
        if (cursor >= 0 && !single) {
            float cx = xOfSixteenths(cursor);
            rect.set(cx - 0.7f * px, firstTop - 3.2f * sp, cx + 1.1f * px, lastBottom + 3.2f * sp);
            canvas.drawRect(rect, cursorGlow);
            canvas.drawLine(cx - 0.7f * px, firstTop - 3.2f * sp, cx - 0.7f * px, lastBottom + 3.2f * sp, cursorPaint);
        }
    }

    private float yOfPos(float bottomLine, int pos) {
        return bottomLine - pos * (sp / 2f);
    }

    private int positionOf(String clef, int code) {
        int dia = Score.dia(code);
        if ("bass".equals(clef)) return dia + 10;      // ligne du bas = sol2
        if ("treble8".equals(clef)) return dia + 7 - 2; // écrit une octave plus haut
        return dia - 2;                                 // ligne du bas = mi4
    }

    private int keyAlt(int step) {
        if (key > 0) {
            for (int i = 0; i < key; i++) if (SHARP_STEPS[i] == step) return 1;
        } else if (key < 0) {
            for (int i = 0; i < -key; i++) if (FLAT_STEPS[i] == step) return 2;
        }
        return 0;
    }

    private void drawStaff(Canvas canvas, Score.Voice v, int vi, float left, float endX,
                           float topLine, float bottomLine, int ml) {
        // lignes
        for (int i = 0; i < 5; i++) {
            float ly = topLine + i * sp;
            canvas.drawLine(4f * d, ly, endX, ly, linePaint);
        }
        canvas.drawLine(4f * d, topLine, 4f * d, bottomLine, barPaint);

        // nom de la voix
        if (!v.name.isEmpty() && voices.size() > 1) {
            canvas.drawText(v.name, 6f * d, topLine - 3.1f * sp - 1f * d, namePaint);
        }

        // clé
        boolean bass = "bass".equals(v.clef);
        float clefX = 9f * d;
        if (bass) drawBassClef(canvas, clefX, topLine, sp);
        else drawTrebleClef(canvas, clefX, topLine, sp);
        if ("treble8".equals(v.clef)) {
            Paint p = new Paint(textPaint);
            p.setTextSize(11f * d);
            canvas.drawText("8", clefX + 1.5f * sp, bottomLine + 1.6f * sp, p);
        }

        // armure
        float kx = clefX + 3.9f * sp;
        for (int i = 0; i < Math.abs(key); i++) {
            int dia = key > 0 ? SHARP_DIA[i] : FLAT_DIA[i];
            if (bass) dia -= 14;
            int pos = positionOf(bass ? "bass" : "treble", Score.code(4 + Math.floorDiv(dia, 7), Math.floorMod(dia, 7), 0));
            float ay = yOfPos(bottomLine, pos);
            canvas.drawText(key > 0 ? "♯" : "♭", kx + i * 0.95f * sp, ay + 0.65f * sp, accPaint);
        }

        // chiffrage
        if (!time.isEmpty() && time.contains("/")) {
            String[] p = time.split("/");
            float tx = kx + Math.abs(key) * 0.95f * sp + 0.9f * sp;
            canvas.drawText(p[0].trim(), tx, topLine + 1.85f * sp, timePaint);
            canvas.drawText(p[1].trim(), tx, topLine + 3.85f * sp, timePaint);
        }

        // mesures
        if (!single) {
            int total = v.total;
            for (int t = ml; t < total; t += ml) {
                float bx = left + t * px + noteOffset * 0.35f;
                canvas.drawLine(bx, topLine, bx, bottomLine, barPaint);
            }
            float fx = left + total * px + noteOffset * 0.35f;
            canvas.drawLine(fx - 3.5f * d, topLine, fx - 3.5f * d, bottomLine, barPaint);
            Paint thick = new Paint(barPaint);
            thick.setStrokeWidth(3.4f * d);
            canvas.drawLine(fx, topLine, fx, bottomLine, thick);
        }

        // accords (au-dessus de la portée)
        for (Score.Note n : v.notes) {
            if (n.rest || n.chord.isEmpty()) continue;
            float cx = single ? getWidth() / 2f : left + n.start * px + noteOffset;
            canvas.drawText(n.chord, cx, topLine - 3.5f * sp, chordPaint);
        }

        // notes
        Map<Integer, Integer> state = new HashMap<>();
        int lastMeasure = -1;
        boolean lyricsHere = showLyrics && (voices.size() == 1 || vi == voices.size() - 1);
        float namesY = bottomLine + 3.4f * sp + 12f * d;
        float lyricsY = namesY + (showNames ? 17f * d : 0f) + (showNames ? 0f : -2f * d);

        for (Score.Note n : Score.merged(v)) {
            float cx = single ? getWidth() / 2f : left + n.start * px + noteOffset;
            int measure = n.start / ml;
            if (measure != lastMeasure) {
                state.clear();
                lastMeasure = measure;
            }

            if (n.rest) {
                drawRest(canvas, cx, bottomLine, n.dur);
                continue;
            }

            int pos = positionOf(v.clef, n.code);
            float cy = yOfPos(bottomLine, pos);

            // altérations
            int dia = Score.dia(n.code);
            int alt = Score.alt(n.code);
            int current = state.containsKey(dia) ? state.get(dia) : keyAlt(Score.step(n.code));
            if (alt != current) {
                String sym = alt == 1 ? "♯" : alt == 2 ? "♭" : "♮";
                canvas.drawText(sym, cx - 1.35f * sp, cy + 0.65f * sp, accPaint);
                state.put(dia, alt);
            }

            drawNote(canvas, cx, cy, pos, bottomLine, n.dur);

            if (showNames) {
                canvas.drawText(Score.name(n.code), cx, namesY, textPaint);
            }
            if (lyricsHere && !n.syl.isEmpty()) {
                canvas.drawText(n.syl, cx, lyricsY, lyricPaint);
            }
        }
    }

    private void drawNote(Canvas canvas, float cx, float cy, int pos, float bottomLine, int dur) {
        int base = baseOf(dur);
        boolean dotted = dur != base && dur == base * 3 / 2;
        float hw = 0.68f * sp;   // demi-largeur de la tête
        float hh = 0.46f * sp;   // demi-hauteur

        // lignes supplémentaires
        float lw = 1.15f * sp;
        for (int l = -2; l >= pos; l -= 2) {
            float ly = yOfPos(bottomLine, l);
            canvas.drawLine(cx - lw, ly, cx + lw, ly, linePaint);
        }
        for (int l = 10; l <= pos; l += 2) {
            float ly = yOfPos(bottomLine, l);
            canvas.drawLine(cx - lw, ly, cx + lw, ly, linePaint);
        }

        // tête
        canvas.save();
        canvas.rotate(base == 16 ? 0f : -20f, cx, cy);
        rect.set(cx - (base == 16 ? hw * 1.15f : hw), cy - hh, cx + (base == 16 ? hw * 1.15f : hw), cy + hh);
        if (base >= 8) canvas.drawOval(rect, hollowPaint);
        else canvas.drawOval(rect, notePaint);
        canvas.restore();

        // hampe
        if (base < 16) {
            boolean up = pos < 4;
            float len = 3.4f * sp;
            float sx = up ? cx + hw * 0.92f : cx - hw * 0.92f;
            float ey = up ? cy - len : cy + len;
            canvas.drawLine(sx, cy, sx, ey, stemPaint);

            int flags = base == 2 ? 1 : base == 1 ? 2 : 0;
            for (int f = 0; f < flags; f++) {
                float fy = up ? ey + f * 0.8f * sp : ey - f * 0.8f * sp;
                path.reset();
                path.moveTo(sx, fy);
                if (up) {
                    path.cubicTo(sx + 0.2f * sp, fy + 1.0f * sp, sx + 1.4f * sp, fy + 1.3f * sp, sx + 1.0f * sp, fy + 2.5f * sp);
                } else {
                    path.cubicTo(sx + 0.2f * sp, fy - 1.0f * sp, sx + 1.4f * sp, fy - 1.3f * sp, sx + 1.0f * sp, fy - 2.5f * sp);
                }
                canvas.drawPath(path, stemPaint);
            }
        }

        // point
        if (dotted) {
            float dy = (pos % 2 == 0) ? cy - 0.5f * sp : cy;
            canvas.drawCircle(cx + hw + 0.55f * sp, dy, 0.17f * sp, notePaint);
        }
    }

    private void drawRest(Canvas canvas, float cx, float bottomLine, int dur) {
        int base = baseOf(dur);
        boolean dotted = dur != base && dur == base * 3 / 2;
        float yLine3 = yOfPos(bottomLine, 4);   // 3e ligne
        float yLine4 = yOfPos(bottomLine, 6);   // 4e ligne
        float w = 1.2f * sp;
        float dotY = yLine3;

        if (base == 16) {
            rect.set(cx - w / 2, yLine4, cx + w / 2, yLine4 + 0.5f * sp);
            canvas.drawRect(rect, notePaint);
            dotY = yLine4 + 0.9f * sp;
        } else if (base == 8) {
            rect.set(cx - w / 2, yLine3 - 0.5f * sp, cx + w / 2, yLine3);
            canvas.drawRect(rect, notePaint);
            dotY = yLine3 - 0.9f * sp;
        } else if (base == 4) {
            float top = yLine3 - 1.5f * sp;
            path.reset();
            path.moveTo(cx - 0.35f * sp, top);
            path.lineTo(cx + 0.4f * sp, top + 0.9f * sp);
            path.lineTo(cx - 0.4f * sp, top + 1.8f * sp);
            path.lineTo(cx + 0.35f * sp, top + 2.5f * sp);
            path.cubicTo(cx - 0.7f * sp, top + 2.5f * sp, cx - 0.7f * sp, top + 3.2f * sp, cx + 0.1f * sp, top + 3.4f * sp);
            canvas.drawPath(path, stemPaint);
            dotY = yLine3;
        } else {
            int flags = base == 2 ? 1 : 2;
            float top = yLine3 - 0.8f * sp;
            for (int f = 0; f < flags; f++) {
                canvas.drawCircle(cx - 0.3f * sp, top + f * 0.9f * sp, 0.22f * sp, notePaint);
            }
            canvas.drawLine(cx + 0.35f * sp, top - 0.1f * sp, cx - 0.25f * sp, top + (flags * 0.9f + 1.0f) * sp, stemPaint);
        }
        if (dotted) canvas.drawCircle(cx + 0.9f * sp, dotY, 0.17f * sp, notePaint);
    }

    private static int baseOf(int dur) {
        if (dur >= 16) return 16;
        if (dur >= 8) return 8;
        if (dur >= 4) return 4;
        if (dur >= 2) return 2;
        return 1;
    }

    // ------------------------------------------------------------------ clés dessinées

    private void drawBassClef(Canvas canvas, float x0, float topLine, float u) {
        float yF = topLine + u;   // 4e ligne en partant du bas : la ligne de fa
        path.reset();
        path.moveTo(x0, yF + 0.1f * u);
        path.cubicTo(x0 + 0.2f * u, yF - 1.1f * u, x0 + 2.7f * u, yF - 0.9f * u, x0 + 2.6f * u, yF + 0.6f * u);
        path.cubicTo(x0 + 2.5f * u, yF + 1.7f * u, x0 + 1.4f * u, yF + 2.4f * u, x0 - 0.1f * u, yF + 3.0f * u);
        canvas.drawPath(path, clefPaint);
        canvas.drawCircle(x0 + 0.1f * u, yF, 0.55f * u, clefFill);
        canvas.drawCircle(x0 + 3.5f * u, yF - 0.5f * u, 0.22f * u, clefFill);
        canvas.drawCircle(x0 + 3.5f * u, yF + 0.5f * u, 0.22f * u, clefFill);
    }

    private void drawTrebleClef(Canvas canvas, float x0, float topLine, float u) {
        float yG = topLine + 3f * u;   // 2e ligne en partant du bas : la ligne de sol
        float sx = x0 + 1.5f * u;
        // hampe verticale avec crochet en haut
        path.reset();
        path.moveTo(sx, yG + 2.0f * u);
        path.lineTo(sx, yG - 3.6f * u);
        path.cubicTo(sx + 1.5f * u, yG - 4.4f * u, sx + 2.2f * u, yG - 3.0f * u, sx + 1.4f * u, yG - 1.9f * u);
        canvas.drawPath(path, clefPaint);
        // boucle autour de la ligne de sol
        path.reset();
        path.moveTo(sx, yG - 1.7f * u);
        path.cubicTo(sx + 2.6f * u, yG - 1.7f * u, sx + 2.6f * u, yG + 1.2f * u, sx, yG + 1.0f * u);
        path.cubicTo(sx - 2.0f * u, yG + 0.8f * u, sx - 1.6f * u, yG - 1.7f * u, sx + 0.2f * u, yG - 0.9f * u);
        canvas.drawPath(path, clefPaint);
        // boule en bas
        canvas.drawCircle(sx - 0.6f * u, yG + 2.2f * u, 0.4f * u, clefFill);
    }
}
