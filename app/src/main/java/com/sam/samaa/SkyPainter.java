package com.sam.samaa;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * The sky behind a widget. It is drawn from the current condition, not decorated:
 * clear day is a pure blue, cloud is the same blue with the clouds actually in it,
 * rain draws rain, and night is a black sky that still shows its clouds.
 */
public class SkyPainter {

    public static Bitmap sky(int w, int h, int code, boolean isDay) {
        Bitmap bm = Bitmap.createBitmap(Math.max(1, w), Math.max(1, h), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        boolean rain = (code >= 51 && code <= 67) || (code >= 80 && code <= 82) || code >= 95;
        boolean storm = code >= 95;
        boolean fog = code == 45 || code == 48;
        int clouds = cloudiness(code);

        int top, bottom;
        if (isDay) {
            if (rain || storm) { top = 0xFF4A6B86; bottom = 0xFF8FA9BE; }
            else if (clouds >= 3) { top = 0xFF3E8FD0; bottom = 0xFF9ACBF0; }
            else { top = 0xFF1E88E5; bottom = 0xFF7FC8FF; }
        } else {
            if (rain || storm) { top = 0xFF05080F; bottom = 0xFF16202E; }
            else { top = 0xFF04060C; bottom = 0xFF0D1626; }
        }
        p.setShader(new LinearGradient(0, 0, 0, h, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        float unit = Math.min(w, h);

        if (!isDay && clouds <= 1 && !rain) stars(c, w, h, unit);

        if (clouds <= 2) {
            float cx = w * 0.16f, cy = h * 0.26f, r = unit * 0.11f;
            if (isDay) sunDisc(c, cx, cy, r);
            else moonDisc(c, cx, cy, r);
        }

        if (clouds >= 1) drawClouds(c, w, h, unit, clouds, isDay, rain || storm);
        if (rain) rainStreaks(c, w, h, unit, storm);
        if (fog) fogBands(c, w, h, unit, isDay);
        if (storm) bolt(c, w, h, unit);
        Paint scrim = new Paint(Paint.ANTI_ALIAS_FLAG);
        scrim.setShader(new LinearGradient(0, h * 0.40f, 0, h,
                isDay ? 0x00000000 : 0x40000000,
                isDay ? 0x9E000000 : 0xCC000000, Shader.TileMode.CLAMP));
        c.drawRect(0, h * 0.40f, w, h, scrim);
        return bm;
    }

    /** 0 clear, 1 few, 2 broken, 3 overcast */
    static int cloudiness(int code) {
        if (code == 0) return 0;
        if (code == 1) return 1;
        if (code == 2) return 2;
        if (code == 3) return 3;
        if (code == 45 || code == 48) return 3;
        if (code == 30 || code == 35) return 3;
        return 3;
    }

    static void sunDisc(Canvas c, float cx, float cy, float r) {
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setShader(new android.graphics.RadialGradient(cx, cy, r * 3.2f,
                new int[]{0x88FFF6D6, 0x33FFF6D6, 0x00FFF6D6}, new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r * 3.2f, glow);
        glow.setShader(null);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFF6D6);
        c.drawCircle(cx, cy, r, p);
    }

    static void moonDisc(Canvas c, float cx, float cy, float r) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new android.graphics.RadialGradient(cx, cy, r * 3.0f,
                new int[]{0x55DCE6FF, 0x22DCE6FF, 0x00DCE6FF}, new float[]{0f, 0.4f, 1f},
                Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r * 3.0f, p);
        p.setShader(null);
        p.setColor(0xFFE8EEFF);
        Path path = new Path();
        path.addCircle(cx, cy, r, Path.Direction.CW);
        Path cut = new Path();
        cut.addCircle(cx + r * 0.62f, cy - r * 0.30f, r * 0.92f, Path.Direction.CW);
        path.op(cut, Path.Op.DIFFERENCE);
        c.drawPath(path, p);
    }

    static void stars(Canvas c, int w, int h, float unit) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        long seed = 20261225L;
        for (int i = 0; i < 26; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float x = (Math.abs(seed >> 16) % 1000) / 1000f * w;
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float y = (Math.abs(seed >> 16) % 1000) / 1000f * h * 0.7f;
            float r = unit * (0.004f + (i % 3) * 0.003f);
            p.setColor(i % 4 == 0 ? 0xCCFFFFFF : 0x88FFFFFF);
            c.drawCircle(x, y, r, p);
        }
    }

    static void drawClouds(Canvas c, int w, int h, float unit, int clouds, boolean isDay, boolean heavy) {
        int body = isDay ? (heavy ? 0xF2E4EDF5 : 0xFAFFFFFF) : (heavy ? 0xFF5A6A80 : 0xFF64748C);
        int shade = isDay ? (heavy ? 0xE0B9C8D6 : 0xE0DCE8F3) : 0xFF3E4A5C;
        int count = clouds >= 3 ? 4 : clouds == 2 ? 3 : 2;
        // clouds hug the lower edge and the corners, so the text above them stays readable
        float[][] spots = {
                {0.80f, 1.06f, 0.15f}, {0.50f, 1.12f, 0.13f}, {0.97f, 1.10f, 0.12f},
                {0.26f, 1.10f, 0.11f}
        };
        for (int i = 0; i < count; i++) {
            float cx = w * spots[i][0], cy = h * spots[i][1], r = unit * spots[i][2];
            puff(c, cx, cy, r, body, shade);
        }
    }

    static void puff(Canvas c, float cx, float cy, float r, int body, int shade) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(shade);
        c.drawCircle(cx - r * 0.55f, cy + r * 0.30f, r * 0.62f, p);
        c.drawCircle(cx + r * 0.55f, cy + r * 0.28f, r * 0.55f, p);
        RectF base = new RectF(cx - r * 1.05f, cy + r * 0.18f, cx + r * 1.05f, cy + r * 0.78f);
        c.drawRoundRect(base, r * 0.3f, r * 0.3f, p);
        p.setColor(body);
        c.drawCircle(cx - r * 0.50f, cy, r * 0.66f, p);
        c.drawCircle(cx + r * 0.10f, cy - r * 0.26f, r * 0.78f, p);
        c.drawCircle(cx + r * 0.62f, cy + r * 0.06f, r * 0.58f, p);
        RectF top = new RectF(cx - r * 0.98f, cy + r * 0.02f, cx + r * 0.98f, cy + r * 0.62f);
        c.drawRoundRect(top, r * 0.3f, r * 0.3f, p);
    }

    static void rainStreaks(Canvas c, int w, int h, float unit, boolean storm) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(storm ? 0xCCCFE6FF : 0x99CFE6FF);
        p.setStrokeWidth(Math.max(1f, unit * 0.006f));
        p.setStrokeCap(Paint.Cap.ROUND);
        int n = storm ? 30 : 20;
        long seed = 991L;
        for (int i = 0; i < n; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float x = (Math.abs(seed >> 18) % 1000) / 1000f * w;
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float y = h * (0.45f + (Math.abs(seed >> 18) % 450) / 1000f);
            c.drawLine(x, y, x - unit * 0.02f, y + unit * 0.075f, p);
        }
    }

    static void fogBands(Canvas c, int w, int h, float unit, boolean isDay) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(isDay ? 0x66FFFFFF : 0x44AFC4DA);
        p.setStrokeWidth(unit * 0.03f);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 3; i++) {
            float y = h * (0.55f + i * 0.12f);
            c.drawLine(w * 0.06f, y, w * (0.94f - i * 0.10f), y, p);
        }
    }

    static void bolt(Canvas c, int w, int h, float unit) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFE066);
        Path path = new Path();
        float x = w * 0.62f, y = h * 0.42f, s = unit * 0.16f;
        path.moveTo(x, y);
        path.lineTo(x - s * 0.35f, y + s * 0.55f);
        path.lineTo(x + s * 0.05f, y + s * 0.55f);
        path.lineTo(x - s * 0.25f, y + s * 1.05f);
        path.lineTo(x + s * 0.45f, y + s * 0.42f);
        path.lineTo(x + s * 0.05f, y + s * 0.42f);
        path.close();
        c.drawPath(path, p);
    }
}
