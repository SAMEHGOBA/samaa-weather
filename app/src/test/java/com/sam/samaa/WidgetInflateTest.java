package com.sam.samaa;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertNotNull;

/**
 * Inflates every shipped widget the way a launcher does: through RemoteViews.apply against a real
 * Context, not LayoutInflater. This is the path that shows "Can't load widget" on the device, and
 * nothing else in the suite exercised it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class WidgetInflateTest {

    private View apply(Context c, RemoteViews rv) {
        return rv.apply(c, new FrameLayout(c));
    }

    @Test
    public void skyWidgetInflatesWithData() {
        Context c = ApplicationProvider.getApplicationContext();
        Store.saveSnapshot(c, RenderTest.sample());
        Snapshot s = Store.loadSnapshot(c);
        RemoteViews rv = Widgets.sky(c, s, 1, AppWidgetManager.getInstance(c));
        assertNotNull(apply(c, rv));
    }

    @Test
    public void skyWidgetInflatesWithNoData() {
        Context c = ApplicationProvider.getApplicationContext();
        RemoteViews rv = Widgets.sky(c, null, 1, AppWidgetManager.getInstance(c));
        assertNotNull(apply(c, rv));
    }

    @Test
    public void rainWidgetInflates() {
        Context c = ApplicationProvider.getApplicationContext();
        Store.saveSnapshot(c, RenderTest.sample());
        assertNotNull(apply(c, Widgets.rain(c, Store.loadSnapshot(c))));
    }

    @Test
    public void windWidgetInflates() {
        Context c = ApplicationProvider.getApplicationContext();
        Store.saveSnapshot(c, RenderTest.sample());
        assertNotNull(apply(c, Widgets.wind(c, Store.loadSnapshot(c))));
    }

    @Test
    public void gaugeWidgetInflates() {
        Context c = ApplicationProvider.getApplicationContext();
        Store.saveSnapshot(c, RenderTest.sample());
        assertNotNull(apply(c, Widgets.gauge(c, Store.loadSnapshot(c))));
    }
}
