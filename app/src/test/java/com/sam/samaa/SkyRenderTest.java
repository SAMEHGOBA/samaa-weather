package com.sam.samaa;

import android.graphics.Bitmap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SkyRenderTest {

    @Test
    public void renderSkies() throws Exception {
        int[][] cases = {
                {0, 1},   // clear day
                {2, 1},   // few clouds day
                {3, 1},   // overcast day
                {61, 1},  // rain day
                {95, 1},  // storm day
                {0, 0},   // clear night
                {2, 0},   // clouds night
                {61, 0},  // rain night
        };
        String[] names = {"clear-day", "few-day", "overcast-day", "rain-day", "storm-day",
                "clear-night", "cloud-night", "rain-night"};
        for (int i = 0; i < cases.length; i++) {
            Bitmap bm = SkyPainter.sky(420, 240, cases[i][0], cases[i][1] == 1);
            FileOutputStream out = new FileOutputStream("/workspace/sky-" + names[i] + ".png");
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
        }
    }
}
