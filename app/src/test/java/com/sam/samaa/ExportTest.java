package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.Map;

import exportkit.BundleZip;
import exportkit.Counts;
import exportkit.ExportPolicy;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ExportTest {

    Context ctx() { return ApplicationProvider.getApplicationContext(); }

    @Test
    public void bundleCarriesTheAppTheSettingsAndHisCities() throws Exception {
        Context c = ctx();
        SharedPreferences p = Store.p(c);
        p.edit()
                .putInt("theme", 2)
                .putInt("mode", 1)
                .putString("seaId", "red")
                .putInt("seaMode", 1)
                .putBoolean("alerts", false)
                .putInt("units", 1)
                .putString("cities", "[{\"name\":\"الغردقة\"}]")
                .putString("clim_27.258_33.812_12-25", "{\"cached\":true}")
                .putLong("al_status", 123L)
                .apply();

        Counts counts = new Counts();
        File out = new File(c.getCacheDir(), "test-export.zip");
        Export.build(c, out, counts);
        assertTrue(out.exists());

        Map<String, byte[]> entries = BundleZip.read(out);
        assertTrue("README missing", entries.containsKey("README.txt"));
        assertTrue("settings missing", entries.containsKey("settings.json"));
        assertTrue("his cities missing", entries.containsKey("data/cities.json"));
        String apkKey = "app/" + c.getPackageName() + ".apk";
        assertTrue("the app itself missing: " + entries.keySet(), entries.containsKey(apkKey));
        byte[] apk = entries.get(apkKey);
        assertNotNull(apk);
        assertTrue("apk entry looks empty", apk.length > 10000);
        assertEquals('P', (char) apk[0]);
        assertEquals('K', (char) apk[1]);

        String settings = new String(entries.get("settings.json"), "UTF-8");
        assertTrue("theme should travel", settings.contains("theme"));
        assertTrue("seaId should travel", settings.contains("seaId"));
        assertFalse("a cache key must not travel", settings.contains("clim_27"));
        assertFalse("alert bookkeeping must not travel", settings.contains("al_status"));
        assertTrue("the refusal must be counted", counts.refused() > 0);
        out.delete();
    }

    @Test
    public void aPathValueNeverTravels() {
        ExportPolicy policy = Export.policy();
        assertFalse(policy.exports("cities", "file:///data/user/0/com.sam.samaa/x.json"));
        assertFalse(policy.exports("cities", "/data/data/com.sam.samaa/cities.json"));
        assertTrue(policy.exports("cities", "[{\"name\":\"القاهرة\"}]"));
    }

    @Test
    public void unknownKeysAreNeverExported() {
        ExportPolicy policy = Export.policy();
        assertEquals(ExportPolicy.BLOCK, policy.classify("clim"));
        assertEquals(ExportPolicy.UNKNOWN, policy.classify("something_new_in_2_0"));
        assertFalse(policy.exports("something_new_in_2_0", "x"));
        assertTrue(policy.exports("theme", 1));
        assertTrue(policy.exports("seaMode", 0));
    }
}
