package com.sam.samaa;

import android.content.Context;
import android.os.Parcel;
import android.widget.RemoteViews;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertTrue;

/**
 * The launcher receives a widget through the binder, which caps a transaction at about 1 MB.
 * A RemoteViews over that limit never arrives and the launcher shows "Can't load widget".
 * So the size we hand over is a correctness property, not a nicety.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, qualifiers = "xxhdpi")
public class ParcelTest {

    /** Comfortably under the binder cap, with room for the launcher's own bookkeeping. */
    private static final int LIMIT = 600_000;

    private int size(RemoteViews rv) {
        Parcel p = Parcel.obtain();
        try {
            rv.writeToParcel(p, 0);
            return p.dataSize();
        } finally {
            p.recycle();
        }
    }

    @Test
    public void everyWidgetFitsInOneTransaction() {
        Context c = ApplicationProvider.getApplicationContext();
        Store.saveSnapshot(c, RenderTest.sample());
        Snapshot s = Store.loadSnapshot(c);

        int[][] cells = {{320, 220}, {320, 300}, {360, 340}, {420, 400}};
        for (int[] cell : cells) {
            int n = size(Widgets.sky(c, s, true, cell[0], cell[1]));
            System.out.println("parcel large " + cell[0] + "x" + cell[1] + "dp = " + n);
            assertTrue("large widget at " + cell[0] + "x" + cell[1] + "dp is " + n + " bytes", n < LIMIT);
        }
        int small = size(Widgets.sky(c, s, false, 200, 140));
        System.out.println("parcel small = " + small);
        assertTrue("small widget is " + small + " bytes", small < LIMIT);

        int rain = size(Widgets.rain(c, s));
        int wind = size(Widgets.wind(c, s));
        int gauge = size(Widgets.gauge(c, s));
        System.out.println("parcel rain=" + rain + " wind=" + wind + " gauge=" + gauge);
        assertTrue("rain widget is " + rain + " bytes", rain < LIMIT);
        assertTrue("wind widget is " + wind + " bytes", wind < LIMIT);
        assertTrue("gauge widget is " + gauge + " bytes", gauge < LIMIT);
    }
}
