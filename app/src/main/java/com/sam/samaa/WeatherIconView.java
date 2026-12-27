package com.sam.samaa;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

public class WeatherIconView extends View {
    int code;
    boolean isDay = true;
    int accent, cloud, dim;

    public WeatherIconView(Context c) { super(c); }

    public WeatherIconView(Context c, AttributeSet a) { super(c, a); }

    public WeatherIconView(Context c, AttributeSet a, int defStyleAttr) { super(c, a, defStyleAttr); }

    public void set(int code, boolean isDay, int accent, int cloud, int dim) {
        this.code = code; this.isDay = isDay; this.accent = accent; this.cloud = cloud; this.dim = dim;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight());
        IconPainter.weather(c, code, isDay, s, accent, cloud, dim);
    }
}
