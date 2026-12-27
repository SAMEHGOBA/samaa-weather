package com.sam.samaa;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Store {
    static final String P = "samaa";

    public static SharedPreferences p(Context c) { return c.getSharedPreferences(P, Context.MODE_PRIVATE); }

    public static List<City> cities(Context c) {
        List<City> out = new ArrayList<>();
        String raw = p(c).getString("cities", "");
        try {
            if (raw != null && raw.length() > 0) {
                JSONArray a = new JSONArray(raw);
                for (int i = 0; i < a.length(); i++) out.add(City.fromJson(a.getJSONObject(i)));
            }
        } catch (Exception ignored) {}
        if (out.isEmpty()) {
            out.add(new City("القاهرة", "مصر", "محافظة القاهرة", 30.0444, 31.2357, "Africa/Cairo"));
            saveCities(c, out);
        }
        return out;
    }

    public static void saveCities(Context c, List<City> list) {
        JSONArray a = new JSONArray();
        for (City x : list) a.put(x.toJson());
        p(c).edit().putString("cities", a.toString()).apply();
    }

    public static int currentIdx(Context c) {
        int i = p(c).getInt("idx", 0);
        int n = cities(c).size();
        return i < 0 || i >= n ? 0 : i;
    }

    public static void setCurrentIdx(Context c, int i) { p(c).edit().putInt("idx", i).apply(); }

    public static City current(Context c) { return cities(c).get(currentIdx(c)); }

    public static int themeId(Context c) { return p(c).getInt("theme", 0); }
    public static void setThemeId(Context c, int v) { p(c).edit().putInt("theme", v).apply(); }

    /** 0 = follow system, 1 = light, 2 = dark */
    public static int mode(Context c) { return p(c).getInt("mode", 0); }
    public static void setMode(Context c, int v) { p(c).edit().putInt("mode", v).apply(); }

    public static boolean dark(Context c) {
        int m = mode(c);
        if (m == 1) return false;
        if (m == 2) return true;
        int night = c.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    /** 0 = automatic (nearest sea), 1 = picked by hand */
    public static int seaMode(Context c) { return p(c).getInt("seaMode", 0); }
    public static void setSeaMode(Context c, int v) { p(c).edit().putInt("seaMode", v).apply(); }
    public static String seaId(Context c) { return p(c).getString("seaId", "med"); }
    public static void setSeaId(Context c, String v) { p(c).edit().putString("seaId", v).apply(); }

    public static boolean alertsOn(Context c) { return p(c).getBoolean("alerts", true); }
    public static void setAlertsOn(Context c, boolean v) { p(c).edit().putBoolean("alerts", v).apply(); }

    /** 0 = °C, 1 = °F */
    public static int units(Context c) { return p(c).getInt("units", 0); }
    public static void setUnits(Context c, int v) { p(c).edit().putInt("units", v).apply(); }

    public static File snapFile(Context c, City city) { return new File(c.getFilesDir(), "snap_" + city.key() + ".json"); }

    public static void saveSnapshot(Context c, Snapshot s) {
        try {
            File f = snapFile(c, s.city);
            FileOutputStream o = new FileOutputStream(f);
            o.write(s.toJson().toString().getBytes("UTF-8"));
            o.close();
        } catch (Exception ignored) {}
    }

    public static Snapshot loadSnapshot(Context c) { return loadSnapshot(c, current(c)); }

    public static Snapshot loadSnapshot(Context c, City city) {
        try {
            File f = snapFile(c, city);
            if (!f.exists()) return null;
            byte[] b = new byte[(int) f.length()];
            FileInputStream in = new FileInputStream(f);
            int off = 0;
            while (off < b.length) { int n = in.read(b, off, b.length - off); if (n < 0) break; off += n; }
            in.close();
            return Snapshot.fromJson(new JSONObject(new String(b, "UTF-8")));
        } catch (Exception e) { return null; }
    }

    public static String climCache(Context c, String key) { return p(c).getString("clim_" + key, null); }
    public static void setClimCache(Context c, String key, String json) { p(c).edit().putString("clim_" + key, json).apply(); }

    /** Which readings he wants on the widget. Nothing unnamed shows. */
    public static java.util.Set<String> widgetItems(Context c) {
        String raw = p(c).getString("widgetItemsV2", null);
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        if (raw == null) {
            out.add("date");
            out.add("clock");
            out.add("condition");
            out.add("hilow");
            out.add("feels");
            out.add("wind");
            out.add("sun");
            out.add("strip");
            setWidgetItems(c, out);
            return out;
        }
        try {
            org.json.JSONArray a = new org.json.JSONArray(raw);
            for (int i = 0; i < a.length(); i++) out.add(a.optString(i, ""));
        } catch (Exception ignored) {}
        out.remove("");
        return out;
    }

    public static void setWidgetItems(Context c, java.util.Set<String> items) {
        org.json.JSONArray a = new org.json.JSONArray();
        for (String s : items) a.put(s);
        p(c).edit().putString("widgetItemsV2", a.toString()).apply();
    }

    public static long alertSeen(Context c, String key) { return p(c).getLong("al_" + key, 0L); }
    public static void setAlertSeen(Context c, String key, long t) { p(c).edit().putLong("al_" + key, t).apply(); }
}
