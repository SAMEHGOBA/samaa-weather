package com.sam.samaa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * The sky behind the widget: one bundled photograph per condition family and time of day.
 * Nothing is downloaded, so the sky is right when the phone is offline.
 * Falls back to the drawn sky only if an image is missing from the build.
 */
public class SkyPhoto {

    /** 0 clear, 1 partly, 2 cloudy, 3 fog, 4 rain, 5 snow, 6 thunder. */
    static int family(int code) {
        if (code <= 1) return 0;
        if (code == 2) return 1;
        if (code == 3) return 2;
        if (code == 45 || code == 48) return 3;
        if (code >= 51 && code <= 67) return 4;
        if (code >= 71 && code <= 77) return 5;
        if (code >= 80 && code <= 82) return 4;
        if (code == 85 || code == 86) return 5;
        if (code >= 95) return 6;
        return 2;
    }

    static int res(int code, boolean day) {
        switch (family(code)) {
            case 0: return day ? R.drawable.sky_clear_day : R.drawable.sky_clear_night;
            case 1: return day ? R.drawable.sky_partly_day : R.drawable.sky_partly_night;
            case 3: return day ? R.drawable.sky_fog_day : R.drawable.sky_fog_night;
            case 4: return day ? R.drawable.sky_rain_day : R.drawable.sky_rain_night;
            case 5: return day ? R.drawable.sky_cloudy_day : R.drawable.sky_cloudy_night; // snow falls from overcast
            case 6: return day ? R.drawable.sky_thunder_day : R.drawable.sky_thunder_night;
            default: return day ? R.drawable.sky_cloudy_day : R.drawable.sky_cloudy_night;
        }
    }


    public static Bitmap sky(Context c, int w, int h, int code, boolean day) {
        Bitmap src = null;
        try {
            src = BitmapFactory.decodeResource(c.getResources(), res(code, day));
        } catch (Throwable ignored) {}
        if (src == null || w <= 0 || h <= 0) return SkyPainter.sky(w, h, code, day);

        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        float radius = Math.min(w, h) * 0.09f;
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, w, h), radius, radius, Path.Direction.CW);
        cv.save();
        cv.clipPath(clip);
        float sc = Math.max(w / (float) src.getWidth(), h / (float) src.getHeight());
        float dw = src.getWidth() * sc, dh = src.getHeight() * sc;
        Rect dst = new Rect(Math.round((w - dw) / 2f), Math.round((h - dh) / 2f),
                Math.round((w + dw) / 2f), Math.round((h + dh) / 2f));
        cv.drawBitmap(src, null, dst, new Paint(Paint.FILTER_BITMAP_FLAG));
        cv.restore();

        float d = c.getResources().getDisplayMetrics().density;
        Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, d * 0.7f));
        rim.setColor(0x33FFFFFF);
        float hw = rim.getStrokeWidth() / 2f;
        cv.drawRoundRect(new RectF(hw, hw, w - hw, h - hw), radius, radius, rim);
        src.recycle();
        return out;
    }
}
