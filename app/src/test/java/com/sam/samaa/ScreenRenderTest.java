package com.sam.samaa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.MeasureSpec;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScreenRenderTest {

    void render(Context c, String name, int layout, int wDp, int hDp) throws Exception {
        View v = LayoutInflater.from(c).inflate(layout, null);
        float d = c.getResources().getDisplayMetrics().density;
        int w = Math.round(wDp * d), h = Math.round(hDp * d);
        v.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bm));
        FileOutputStream out = new FileOutputStream("/workspace/" + name + ".png");
        bm.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
    }

    @Test
    public void renderExportScreen() throws Exception {
        Context c = ApplicationProvider.getApplicationContext();
        c.setTheme(R.style.Theme_Samaa_Blue);
        render(c, "screen-export", R.layout.activity_export, 390, 760);
        render(c, "screen-settings", R.layout.activity_settings, 390, 900);
    }
}
