package com.sam.samaa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.MeasureSpec;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;

/** Draws the real widget layout with real text over the real sky, at a launcher-like cell size. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WidgetRenderTest {

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static void set(View v, int id, String text) {
        ((TextView) v.findViewById(id)).setText(text);
    }

    void draw(Context c, String name, int code, boolean day, int wDp, int hDp) throws Exception {
        View v = LayoutInflater.from(c).inflate(R.layout.widget_sky_large, null);
        int w = dp(c, wDp), h = dp(c, hDp);
        int px = dp(c, 26);
        ((ImageView) v.findViewById(R.id.w_sky)).setImageResource(SkyPhoto.res(code, day));
        set(v, R.id.w_city, "القاهرة");
        set(v, R.id.w_date, "الجمعة · ٢٦ ديسمبر");
        ((TextView) v.findViewById(R.id.w_time)).setText("٧:٤٢");
        set(v, R.id.w_temp, "21°");
        set(v, R.id.w_hilow, "العظمى 24° · الصغرى 12°");
        set(v, R.id.w_cond, Fmt.cond(code));
        set(v, R.id.w_feels, "الإحساس 19°");
        set(v, R.id.w_wind, "رياح 7 كم/س غرب");
        set(v, R.id.w_sun, "شروق 6:45 ص · غروب 5:05 م");
        set(v, R.id.w_extra, "رطوبة 36%");
        v.findViewById(R.id.w_extra).setVisibility(View.GONE); // three lines is what the widget shows at 4x3

        int[] names = {R.id.w_d1_name, R.id.w_d2_name, R.id.w_d3_name, R.id.w_d4_name, R.id.w_d5_name};
        int[] icons = {R.id.w_d1_icon, R.id.w_d2_icon, R.id.w_d3_icon, R.id.w_d4_icon, R.id.w_d5_icon};
        int[] hls = {R.id.w_d1_hl, R.id.w_d2_hl, R.id.w_d3_hl, R.id.w_d4_hl, R.id.w_d5_hl};
        String[] dayNames = {"النهاردة", "بكرة", "الأحد", "الاتنين", "التلاتا"};
        int[] codes = {code, 3, 2, 61, 0};
        String[] temps = {"24° / 12°", "22° / 13°", "23° / 14°", "19° / 11°", "25° / 15°"};
        for (int i = 0; i < 5; i++) {
            set(v, names[i], dayNames[i]);
            set(v, hls[i], temps[i]);
            ((ImageView) v.findViewById(icons[i])).setImageBitmap(
                    Widgets.dayIcon(c, codes[i], true, px, 0xFFFFFFFF));
        }

        v.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bm));
        FileOutputStream out = new FileOutputStream("/workspace/" + name + ".png");
        bm.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
    }

    @Test
    public void renderWidgetsWithText() throws Exception {
        Context c = ApplicationProvider.getApplicationContext();
        c.setTheme(R.style.Theme_Samaa_Blue);
        draw(c, "wx-clear", 0, true, 320, 230);
        draw(c, "wx-thunder", 95, true, 320, 230);
        draw(c, "wx-rain", 61, true, 320, 230);
        draw(c, "wx-cloudy", 3, true, 320, 230);
        draw(c, "wx-night", 0, false, 320, 230);
    }
}
