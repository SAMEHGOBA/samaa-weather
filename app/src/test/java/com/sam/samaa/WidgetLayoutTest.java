package com.sam.samaa;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class WidgetLayoutTest {

    @Test
    public void everyWidgetLayoutInflates() {
        Context c = ApplicationProvider.getApplicationContext();
        int[] layouts = {
                R.layout.widget_sky_small, R.layout.widget_sky_large,
                R.layout.widget_rain, R.layout.widget_wind, R.layout.widget_gauge
        };
        for (int id : layouts) {
            View v = LayoutInflater.from(c).inflate(id, null);
            assertNotNull("layout " + id, v);
            assertNotNull("sky image missing in " + id, v.findViewById(R.id.w_sky));
            assertNotNull("root missing in " + id, v.findViewById(R.id.w_root));
        }
    }

    @Test
    public void skyWidgetShowsTheConditions() {
        Context c = ApplicationProvider.getApplicationContext();
        View v = LayoutInflater.from(c).inflate(R.layout.widget_sky_large, null);
        assertTrue(v.findViewById(R.id.w_temp) instanceof TextView);
        assertNotNull(v.findViewById(R.id.w_cond));
        assertNotNull(v.findViewById(R.id.w_hilow));
        assertNotNull(v.findViewById(R.id.w_date));
        assertNotNull(v.findViewById(R.id.w_feels));
        assertNotNull(v.findViewById(R.id.w_d1_name));
        assertNotNull(v.findViewById(R.id.w_d5_hl));
        assertNotNull(v.findViewById(R.id.w_alert));
    }
}
