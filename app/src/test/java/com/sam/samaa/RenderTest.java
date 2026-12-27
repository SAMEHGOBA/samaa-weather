package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class RenderTest {

    static Snapshot sample() {
        Snapshot s = new Snapshot();
        s.city = new City("القاهرة", "مصر", "محافظة القاهرة", 30.0444, 31.2357, "Africa/Cairo");
        s.fetchedAt = System.currentTimeMillis();
        Snapshot.Current c = new Snapshot.Current();
        c.time = "2026-12-25T06:45";
        c.t = 16.3; c.f = 15.8; c.h = 61; c.w = 1.4; c.wd = 270; c.g = 1.8;
        c.p = 1016.3; c.pr = 0.0; c.dew = 8.8; c.cloud = 55; c.code = 2; c.day = 0;
        s.cur = c;
        for (int i = 0; i < 24; i++) {
            Snapshot.Hour h = new Snapshot.Hour();
            h.time = String.format("2026-12-25T%02d:00", i % 24);
            h.t = 16 + i % 5; h.pop = i % 3 == 0 ? 20 : 0; h.w = 5; h.uv = i > 6 && i < 17 ? 3.5 : 0;
            h.vis = 26000; h.pr = 0; h.code = 2;
            s.hours.add(h);
        }
        String[] dates = {"2026-12-25", "2026-12-26", "2026-12-27", "2026-12-28"};
        double[] hi = {23.5, 20.3, 19.3, 19.0};
        double[] lo = {14.2, 8.3, 7.5, 8.0};
        for (int i = 0; i < dates.length; i++) {
            Snapshot.Day d = new Snapshot.Day();
            d.date = dates[i]; d.code = 3; d.hi = hi[i]; d.lo = lo[i];
            d.sr = dates[i] + "T06:48"; d.ss = dates[i] + "T17:01";
            d.uv = 3.75; d.pr = 0; d.pop = 0; d.wmax = 7.7;
            s.days.add(d);
        }
        Snapshot.Air a = new Snapshot.Air();
        a.pm25 = 74.4; a.pm10 = 225.1; a.aqi = 88; a.us = 178;
        a.t = new ArrayList<>(); a.pm = new ArrayList<>();
        for (int i = 0; i < 24; i++) { a.t.add(String.format("2026-12-25T%02d:00", i)); a.pm.add(i < 8 ? 80.0 : 20.0); }
        s.air = a;

        Snapshot.Sea sea = new Snapshot.Sea();
        sea.id = "med"; sea.name = "البحر المتوسط"; sea.label = "قبالة الإسكندرية";
        sea.distKm = 181; sea.ok = true; sea.wave = 0.54; sea.wdir = 336; sea.period = 5.5; sea.sst = 20.2;
        sea.t = new ArrayList<>(); sea.h = new ArrayList<>();
        for (int i = 0; i < 12; i++) { sea.t.add(String.format("2026-12-25T%02d:00", i)); sea.h.add(-0.4 + i * 0.05); }
        sea.tideNow = -0.44; sea.trend = 1; sea.nextKind = "high"; sea.nextTime = "2026-12-25T11:00"; sea.nextH = -0.25;
        s.sea = sea;

        Snapshot.Climate cl = new Snapshot.Climate();
        cl.ok = true; cl.mmdd = "12-25"; cl.avgHi = 19.59; cl.avgLo = 8.68;
        cl.recLo = 2.7; cl.recLoYear = 1967; cl.recHi = 24.1; cl.recHiYear = 2010;
        s.climate = cl;
        return s;
    }

    @Test
    public void rendersCachedSnapshot() {
        Store.saveSnapshot(ApplicationProvider.getApplicationContext(), sample());
        try (ActivityScenario<MainActivity> sc = ActivityScenario.launch(MainActivity.class)) {
            sc.onActivity(a -> {
                a.snap = sample();
                a.render();
                assertEquals("16°", ((TextView) a.findViewById(R.id.temp)).getText().toString());
                assertEquals("غيوم متفرقة", ((TextView) a.findViewById(R.id.cond)).getText().toString());
                LinearLayout days = a.findViewById(R.id.dailyList);
                assertEquals(4, days.getChildCount());
                assertTrue(((TextView) a.findViewById(R.id.seaTitle)).getText().toString().contains("البحر المتوسط"));
                assertTrue(((TextView) a.findViewById(R.id.tideValue)).getText().toString().contains("المد"));
                assertTrue(((TextView) a.findViewById(R.id.avgValue)).getText().toString().contains("20°"));
                assertEquals(24, ((LinearLayout) a.findViewById(R.id.hourlyRow)).getChildCount());
            });
        }
    }

    @Test
    public void rendersWithNoSeaAndNoClimate() {
        Snapshot s = sample();
        s.sea = null;
        s.climate = null;
        s.air = null;
        Store.saveSnapshot(ApplicationProvider.getApplicationContext(), s);
        try (ActivityScenario<MainActivity> sc = ActivityScenario.launch(MainActivity.class)) {
            sc.onActivity(a -> {
                a.snap = sample();
                a.render();
                assertEquals("16°", ((TextView) a.findViewById(R.id.temp)).getText().toString());
                assertTrue(((TextView) a.findViewById(R.id.seaTitle)).getText().toString().contains("البحر"));
            });
        }
    }
}
