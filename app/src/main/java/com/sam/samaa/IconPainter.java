package com.sam.samaa;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

public class IconPainter {

    public static void weather(Canvas c, int code, boolean isDay, float s, int accent, int cloud, int dim) {
        if (code == 0) {
            if (isDay) sun(c, s * 0.5f, s * 0.5f, s * 0.20f, accent);
            else moon(c, s * 0.5f, s * 0.52f, s * 0.26f, accent);
            return;
        }
        if (code == 1 || code == 2) {
            if (isDay) sun(c, s * 0.38f, s * 0.34f, s * 0.15f, accent);
            else moon(c, s * 0.38f, s * 0.34f, s * 0.17f, accent);
            cloud(c, s * 0.55f, s * 0.60f, s * 0.62f, cloud);
            return;
        }
        if (code == 3) { cloud(c, s * 0.5f, s * 0.50f, s * 0.72f, cloud); return; }
        if (code == 45 || code == 48) { cloud(c, s * 0.5f, s * 0.42f, s * 0.62f, cloud); fog(c, s, dim); return; }
        if (code == 30 || code == 35) { cloud(c, s * 0.5f, s * 0.42f, s * 0.62f, 0xFFD8B678); dust(c, s, 0xFFD8B678); return; }
        if (code >= 51 && code <= 57) { cloud(c, s * 0.5f, s * 0.40f, s * 0.60f, cloud); drops(c, s, 3, accent); return; }
        if (code >= 61 && code <= 67) { cloud(c, s * 0.5f, s * 0.40f, s * 0.60f, cloud); drops(c, s, 4, accent); return; }
        if (code >= 71 && code <= 77) { cloud(c, s * 0.5f, s * 0.40f, s * 0.60f, cloud); flakes(c, s, 0xFFFFFFFF); return; }
        if (code >= 80 && code <= 82) { cloud(c, s * 0.5f, s * 0.38f, s * 0.60f, cloud); drops(c, s, 4, accent); return; }
        if (code == 85 || code == 86) { cloud(c, s * 0.5f, s * 0.40f, s * 0.60f, cloud); flakes(c, s, 0xFFFFFFFF); return; }
        if (code >= 95) { cloud(c, s * 0.5f, s * 0.36f, s * 0.60f, cloud); bolt(c, s, accent); return; }
        cloud(c, s * 0.5f, s * 0.5f, s * 0.7f, cloud);
    }

    public static void sun(Canvas c, float cx, float cy, float r, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        p.setStrokeWidth(r * 0.20f);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            c.drawLine(cx + (float) Math.cos(a) * r * 1.35f, cy + (float) Math.sin(a) * r * 1.35f,
                    cx + (float) Math.cos(a) * r * 1.85f, cy + (float) Math.sin(a) * r * 1.85f, p);
        }
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, r, p);
    }

    public static void moon(Canvas c, float cx, float cy, float r, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        Path path = new Path();
        path.addCircle(cx, cy, r, Path.Direction.CW);
        Path cut = new Path();
        cut.addCircle(cx + r * 0.66f, cy - r * 0.30f, r * 0.92f, Path.Direction.CW);
        path.op(cut, Path.Op.DIFFERENCE);
        c.drawPath(path, p);
    }

    public static void cloud(Canvas c, float cx, float cy, float w, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        float r = w * 0.21f;
        c.drawCircle(cx - w * 0.24f, cy + r * 0.30f, r, p);
        c.drawCircle(cx + w * 0.00f, cy - r * 0.22f, r * 1.22f, p);
        c.drawCircle(cx + w * 0.25f, cy + r * 0.22f, r * 0.96f, p);
        RectF rr = new RectF(cx - w * 0.45f, cy + r * 0.20f, cx + w * 0.45f, cy + r * 1.02f);
        c.drawRoundRect(rr, r * 0.7f, r * 0.7f, p);
    }

    static void drops(Canvas c, float s, int count, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        p.setStrokeWidth(s * 0.035f);
        p.setStrokeCap(Paint.Cap.ROUND);
        float y0 = s * 0.62f, y1 = s * 0.86f;
        for (int i = 0; i < count; i++) {
            float x = s * (0.30f + i * 0.14f);
            c.drawLine(x, y0, x - s * 0.05f, y1, p);
        }
    }

    static void flakes(Canvas c, float s, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        for (int i = 0; i < 3; i++) c.drawCircle(s * (0.32f + i * 0.15f), s * (i % 2 == 0 ? 0.72f : 0.85f), s * 0.035f, p);
    }

    static void fog(Canvas c, float s, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        p.setStrokeWidth(s * 0.045f);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 3; i++) c.drawLine(s * 0.22f, s * (0.66f + i * 0.10f), s * (0.78f - i * 0.10f), s * (0.66f + i * 0.10f), p);
    }

    static void dust(Canvas c, float s, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        for (int i = 0; i < 5; i++) {
            float x = s * (0.26f + (i * 0.13f)), y = s * (0.70f + (i % 2) * 0.10f);
            c.drawCircle(x, y, s * 0.028f, p);
        }
    }

    static void bolt(Canvas c, float s, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        Path path = new Path();
        path.moveTo(s * 0.52f, s * 0.60f);
        path.lineTo(s * 0.42f, s * 0.80f);
        path.lineTo(s * 0.50f, s * 0.80f);
        path.lineTo(s * 0.45f, s * 0.96f);
        path.lineTo(s * 0.62f, s * 0.74f);
        path.lineTo(s * 0.53f, s * 0.74f);
        path.close();
        c.drawPath(path, p);
    }

    /** Gauge bar with a red marker sitting at the current reading. */
    public static Bitmap gauge(double temp, double lo, double hi, int w, int h, int textCol, int dimCol, float density) {
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        float pad = 18 * density;
        float barTop = h * 0.42f, barH = 16 * density;
        RectF bar = new RectF(pad, barTop, w - pad, barTop + barH);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(bar.left, 0, bar.right, 0,
                new int[]{0xFF4FA8F5, 0xFF4BE08C, 0xFFF6C445, 0xFFFF6B4A},
                new float[]{0f, 0.4f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(bar, barH / 2, barH / 2, p);
        p.setShader(null);

        if (Double.isNaN(temp)) {
            Paint tp0 = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp0.setColor(textCol);
            tp0.setTextSize(30 * density);
            tp0.setTextAlign(Paint.Align.CENTER);
            tp0.setFakeBoldText(true);
            c.drawText("--", w / 2f, h * 0.95f, tp0);
            return bm;
        }
        double span = (Double.isNaN(hi) || Double.isNaN(lo) || hi <= lo) ? 40 : (hi - lo);
        double min = Double.isNaN(lo) ? 0 : lo;
        double frac = (temp - min) / span;
        if (frac < 0) frac = 0;
        if (frac > 1) frac = 1;
        float x = (float) (bar.left + frac * bar.width());

        p.setColor(0xFFFF3B30);
        p.setStrokeWidth(4 * density);
        c.drawLine(x, barTop - 16 * density, x, barTop + barH + 16 * density, p);
        Path tri = new Path();
        tri.moveTo(x, barTop - 16 * density);
        tri.lineTo(x - 9 * density, barTop - 30 * density);
        tri.lineTo(x + 9 * density, barTop - 30 * density);
        tri.close();
        p.setStyle(Paint.Style.FILL);
        c.drawPath(tri, p);

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(textCol);
        tp.setTextSize(30 * density);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setFakeBoldText(true);
        String label = (Math.round(temp)) + "°";
        c.drawText(label, w / 2f, h * 0.95f, tp);
        tp.setColor(dimCol);
        tp.setTextSize(13 * density);
        tp.setTextAlign(Paint.Align.LEFT);
        c.drawText(Math.round(min) + "°", bar.left, barTop - 38 * density, tp);
        tp.setTextAlign(Paint.Align.RIGHT);
        c.drawText(Math.round(min + span) + "°", bar.right, barTop - 38 * density, tp);
        return bm;
    }

    /** Rain animation frames for the widget: drops at different heights. */
    public static Bitmap rainFrame(int frame, int size, int col) {
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        p.setStrokeWidth(size * 0.07f);
        p.setStrokeCap(Paint.Cap.ROUND);
        float[] base = {0.18f, 0.42f, 0.66f, 0.86f};
        for (int i = 0; i < base.length; i++) {
            float y = base[i] + frame * 0.12f;
            if (y > 1f) y -= 1f;
            float x = 0.18f + i * 0.20f;
            c.drawLine(size * x, size * y, size * (x - 0.05f), size * (y + 0.12f), p);
        }
        return bm;
    }

    /** Wind animation frames: gust lines sliding sideways. */
    public static Bitmap windFrame(int frame, int size, int col) {
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        p.setStrokeWidth(size * 0.07f);
        p.setStrokeCap(Paint.Cap.ROUND);
        float off = frame * 0.14f;
        for (int i = 0; i < 3; i++) {
            float y = size * (0.28f + i * 0.22f);
            float x0 = size * (0.10f + off * (i == 1 ? 0.6f : 1f));
            float x1 = x0 + size * (0.55f - i * 0.10f);
            if (x1 > size * 0.92f) { x0 -= size * 0.35f; x1 -= size * 0.35f; }
            c.drawLine(x0, y, x1, y, p);
        }
        return bm;
    }
}
