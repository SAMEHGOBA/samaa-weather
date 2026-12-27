package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import exportkit.BundleZip;
import exportkit.Counts;
import exportkit.SettingsBundle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ImportTest {

    Context ctx() { return ApplicationProvider.getApplicationContext(); }

    static final String OLD_FILE = "{"
            + "\"app\":\"com.sam.samaa\",\"version\":2,\"prefs\":{"
            + "\"theme\":{\"t\":\"i\",\"v\":2},"
            + "\"seaId\":{\"t\":\"s\",\"v\":\"red\"},"
            + "\"clim_27.258_33.812_12-25\":{\"t\":\"s\",\"v\":\"{\\\"cached\\\":true}\"},"
            + "\"al_status\":{\"t\":\"l\",\"v\":1712345678},"
            + "\"cities\":{\"t\":\"s\",\"v\":\"/data/data/com.sam.samaa/files/cities.json\"}"
            + "}}";

    @Test
    public void anOldFileLosesItsCachesAndKeepsTheNamedKeys() {
        Map<String, Object> apply = new HashMap<>();
        Counts counts = SettingsBundle.read(OLD_FILE, "com.sam.samaa", apply, Export.policy());

        assertEquals("only the two named settings may land", 2, counts.applied);
        assertEquals(Integer.valueOf(2), apply.get("theme"));
        assertEquals("red", apply.get("seaId"));
        assertTrue("a cache key must not land", !apply.containsKey("clim_27.258_33.812_12-25"));
        assertTrue("alert bookkeeping must not land", !apply.containsKey("al_status"));
        assertTrue("a path value must not land", !apply.containsKey("cities"));

        assertEquals("caches are refused as unnamed keys", 2, counts.refusedUnknown);
        assertEquals("a path value is refused as a value", 1, counts.refusedValue);
        assertEquals(0, counts.refusedBlocked);
        assertEquals(3, counts.refused());
    }

    @Test
    public void refusesAFileThatIsNotOurs() {
        String other = "{\"app\":\"com.other.app\",\"version\":2,\"prefs\":{\"theme\":{\"t\":\"i\",\"v\":2}}}";
        try {
            SettingsBundle.read(other, "com.sam.samaa", new HashMap<String, Object>(), Export.policy());
            fail("a foreign file must be refused");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("com.sam.samaa"));
        }
    }

    @Test
    public void aNewerFileVersionIsRefused() {
        String newer = "{\"app\":\"com.sam.samaa\",\"version\":99,\"prefs\":{}}";
        try {
            SettingsBundle.read(newer, "com.sam.samaa", new HashMap<String, Object>(), Export.policy());
            fail("a newer file must be refused");
        } catch (IllegalArgumentException expected) {
            assertTrue(true);
        }
    }

    @Test
    public void whatWasExportedCanBeReadBack() throws Exception {
        Context c = ctx();
        SharedPreferences p = Store.p(c);
        p.edit().putInt("theme", 1).putString("seaId", "aqaba").putInt("seaMode", 1).putInt("units", 1).apply();

        File zip = new File(c.getCacheDir(), "roundtrip.zip");
        Export.build(c, zip, new Counts());
        Map<String, byte[]> entries = BundleZip.read(zip);
        String settings = new String(entries.get("settings.json"), "UTF-8");

        Map<String, Object> apply = new HashMap<>();
        Counts counts = SettingsBundle.read(settings, c.getPackageName(), apply, Export.policy());
        assertEquals(Integer.valueOf(1), apply.get("theme"));
        assertEquals("aqaba", apply.get("seaId"));
        assertEquals(Integer.valueOf(1), apply.get("seaMode"));
        assertEquals(Integer.valueOf(1), apply.get("units"));
        assertTrue(counts.applied >= 4);
        zip.delete();
    }
}
