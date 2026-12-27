package com.sam.samaa;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class Climate {

    public static String mmdd(City city) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(city.tz));
        return String.format(Locale.US, "%02d-%02d", cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    public static String yesterday(City city) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(city.tz));
        cal.add(Calendar.DAY_OF_YEAR, -1);
        return String.format(Locale.US, "%04d-%02d-%02d", cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    public static Snapshot.Climate get(Context c, City city, String mmdd) {
        String key = city.key() + "_" + mmdd;
        String cached = Store.climCache(c, key);
        if (cached != null) {
            try {
                JSONObject o = new JSONObject(cached);
                long at = o.optLong("at", 0);
                if (System.currentTimeMillis() - at < 20L * 24 * 3600 * 1000) return parse(o.optJSONObject("v"));
            } catch (Exception ignored) {}
        }
        try {
            String url = Api.ARCHIVE + "?latitude=" + Api.q(city.lat) + "&longitude=" + Api.q(city.lon)
                    + "&start_date=1940-01-01&end_date=" + yesterday(city)
                    + "&daily=temperature_2m_max,temperature_2m_min&timezone=" + Api.enc(city.tz);
            JSONObject arch = new JSONObject(Api.get(url));
            Snapshot.Climate cl = compute(arch, mmdd);
            JSONObject wrap = new JSONObject();
            wrap.put("at", System.currentTimeMillis());
            wrap.put("v", toJson(cl));
            Store.setClimCache(c, key, wrap.toString());
            return cl;
        } catch (Exception e) {
            try {
                if (cached != null) return parse(new JSONObject(cached).optJSONObject("v"));
            } catch (Exception ignored) {}
            Snapshot.Climate cl = new Snapshot.Climate();
            cl.mmdd = mmdd;
            return cl;
        }
    }

    public static Snapshot.Climate compute(JSONObject arch, String mmdd) {
        Snapshot.Climate cl = new Snapshot.Climate();
        cl.mmdd = mmdd;
        try {
            JSONObject daily = arch.getJSONObject("daily");
            JSONArray t = daily.getJSONArray("time");
            JSONArray hi = daily.optJSONArray("temperature_2m_max");
            JSONArray lo = daily.optJSONArray("temperature_2m_min");
            double sHi = 0, sLo = 0;
            int nHi = 0, nLo = 0;
            double recLo = Double.MAX_VALUE, recHi = -Double.MAX_VALUE;
            int recLoYear = 0, recHiYear = 0;
            for (int i = 0; i < t.length(); i++) {
                String ds = t.optString(i, "");
                if (ds.length() < 10 || !ds.substring(5).equals(mmdd)) continue;
                int year;
                try { year = Integer.parseInt(ds.substring(0, 4)); } catch (Exception e) { continue; }
                double h = val(hi, i), l = val(lo, i);
                if (!Double.isNaN(h) && h > -90) {
                    if (year >= 1991 && year <= 2020) { sHi += h; nHi++; }
                    if (h > recHi) { recHi = h; recHiYear = year; }
                }
                if (!Double.isNaN(l) && l > -90) {
                    if (year >= 1991 && year <= 2020) { sLo += l; nLo++; }
                    if (l < recLo) { recLo = l; recLoYear = year; }
                }
            }
            if (nHi > 0) cl.avgHi = sHi / nHi;
            if (nLo > 0) cl.avgLo = sLo / nLo;
            if (recLo < Double.MAX_VALUE) { cl.recLo = recLo; cl.recLoYear = recLoYear; }
            if (recHi > -Double.MAX_VALUE) { cl.recHi = recHi; cl.recHiYear = recHiYear; }
            cl.ok = nHi > 0 || nLo > 0;
        } catch (Exception ignored) {}
        return cl;
    }

    static double val(JSONArray a, int i) {
        if (a == null || i >= a.length() || a.isNull(i)) return Double.NaN;
        return a.optDouble(i, Double.NaN);
    }

    public static JSONObject toJson(Snapshot.Climate c) {
        JSONObject o = new JSONObject();
        try {
            o.put("ok", c.ok); o.put("mmdd", c.mmdd);
            o.put("avgHi", Snapshot.n(c.avgHi)); o.put("avgLo", Snapshot.n(c.avgLo));
            o.put("recLo", Snapshot.n(c.recLo)); o.put("recHi", Snapshot.n(c.recHi));
            o.put("recLoYear", c.recLoYear); o.put("recHiYear", c.recHiYear);
        } catch (Exception ignored) {}
        return o;
    }

    public static Snapshot.Climate parse(JSONObject o) {
        Snapshot.Climate c = new Snapshot.Climate();
        if (o == null) return c;
        c.ok = o.optBoolean("ok", false); c.mmdd = o.optString("mmdd", "");
        c.avgHi = o.optDouble("avgHi", Double.NaN); c.avgLo = o.optDouble("avgLo", Double.NaN);
        c.recLo = o.optDouble("recLo", Double.NaN); c.recHi = o.optDouble("recHi", Double.NaN);
        c.recLoYear = o.optInt("recLoYear", 0); c.recHiYear = o.optInt("recHiYear", 0);
        return c;
    }
}
