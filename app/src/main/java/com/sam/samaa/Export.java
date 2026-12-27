package com.sam.samaa;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import exportkit.ApkInBundle;
import exportkit.BundleZip;
import exportkit.Counts;
import exportkit.ExportPolicy;
import exportkit.SettingsBundle;

/**
 * Samaa's side of the export kit: its own name lists, its own data, and nothing else.
 *
 * The allow-list is the whole safety story. A key that is not named here stays home, including
 * any key a future version adds. Caches (clim_*, al_*) are not named, so they never travel.
 */
public class Export {

    public static final Set<String> ALLOWED = new LinkedHashSet<>(Arrays.asList(
            "cities",   // his saved cities
            "theme",    // blue / green / yellow
            "mode",     // light / dark / follow system
            "seaMode",  // automatic or by hand
            "seaId",    // which sea he picked
            "alerts",   // sound alerts on or off
            "units",    // °C or °F
            "widgetItems", // which readings he wants on the widget (v1, kept for old exports)
            "widgetItemsV2" // the current widget choices
    ));

    public static final Set<String> BLOCKED = new LinkedHashSet<>(Arrays.asList(
            // nothing of Samaa's is secret, but these are caches and stay home by being unnamed;
            // they are listed so an old file carrying them is refused on import too.
            "clim", "alerts_seen"
    ));

    public static ExportPolicy policy() {
        return new ExportPolicy(ALLOWED, BLOCKED);
    }

    public static Map<String, Object> settingsMap(Context c) {
        SharedPreferences p = Store.p(c);
        Map<String, Object> map = new HashMap<>();
        for (Map.Entry<String, ?> e : p.getAll().entrySet()) map.put(e.getKey(), e.getValue());
        return map;
    }

    public static String settingsJson(Context c, Counts counts) {
        return SettingsBundle.write(c.getPackageName(), settingsMap(c), policy(), counts);
    }

    public static String citiesJson(Context c) {
        JSONArray a = new JSONArray();
        List<City> cities = Store.cities(c);
        for (City city : cities) a.put(city.toJson());
        return a.toString();
    }

    /** Writes the whole bundle to a plain file. The caller copies it to the place he picked. */
    public static File build(Context c, File target, Counts counts) throws Exception {
        String settings = settingsJson(c, counts);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("data/cities.json", citiesJson(c).getBytes("UTF-8"));
        ApkInBundle.add(c, entries);
        String readme = BundleZip.readme("سماء", versionName(c), null);
        return BundleZip.write(target, readme, settings, entries);
    }

    public static String versionName(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }
}
