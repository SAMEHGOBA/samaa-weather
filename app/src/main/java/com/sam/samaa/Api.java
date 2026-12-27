package com.sam.samaa;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.zip.GZIPInputStream;

public class Api {

    public static final String FORECAST = "https://api.open-meteo.com/v1/forecast";
    public static final String AIR = "https://air-quality-api.open-meteo.com/v1/air-quality";
    public static final String MARINE = "https://marine-api.open-meteo.com/v1/marine";
    public static final String ARCHIVE = "https://archive-api.open-meteo.com/v1/archive";
    public static final String GEO = "https://geocoding-api.open-meteo.com/v1/search";

    public static String get(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(12000);
        c.setReadTimeout(25000);
        c.setRequestProperty("User-Agent", "Samaa/1.0 (Android)");
        c.setRequestProperty("Accept-Encoding", "gzip");
        int code = c.getResponseCode();
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        if (in == null) throw new IOException("HTTP " + code);
        if ("gzip".equalsIgnoreCase(c.getContentEncoding())) in = new GZIPInputStream(in);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        in.close();
        c.disconnect();
        String s = new String(bo.toByteArray(), "UTF-8");
        if (code >= 400) throw new IOException("HTTP " + code + ": " + s);
        return s;
    }

    public static String q(double v) { return String.format(Locale.US, "%.4f", v); }

    public static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    public static String nowIso(City city) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone(city.tz));
        return f.format(Calendar.getInstance().getTime());
    }

    static String forecastUrl(City c) {
        return FORECAST + "?latitude=" + q(c.lat) + "&longitude=" + q(c.lon)
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,"
                + "weather_code,cloud_cover,pressure_msl,wind_speed_10m,wind_direction_10m,wind_gusts_10m,dew_point_2m"
                + "&hourly=temperature_2m,precipitation,precipitation_probability,weather_code,wind_speed_10m,uv_index,visibility"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,"
                + "precipitation_sum,precipitation_probability_max,wind_speed_10m_max"
                + "&forecast_days=8&timezone=" + enc(c.tz);
    }

    static String airUrl(City c) {
        return AIR + "?latitude=" + q(c.lat) + "&longitude=" + q(c.lon)
                + "&current=pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,ozone,us_aqi,european_aqi"
                + "&hourly=pm2_5,pm10&forecast_days=3&timezone=" + enc(c.tz);
    }

    static String marineUrl(SeaCatalog.SeaDef sea, String tz) {
        return MARINE + "?latitude=" + q(sea.lat) + "&longitude=" + q(sea.lon)
                + "&hourly=wave_height,wave_direction,wave_period,sea_level_height_msl,sea_surface_temperature"
                + "&forecast_days=3&timezone=" + enc(tz);
    }

    public static Snapshot load(Context ctx, City city, SeaCatalog.SeaDef sea, boolean withClimate) throws Exception {
        Snapshot s = new Snapshot();
        s.city = city;
        s.fetchedAt = System.currentTimeMillis();
        JSONObject f = new JSONObject(get(forecastUrl(city)));
        parseForecast(s, f, city);
        try { parseAir(s, new JSONObject(get(airUrl(city))), city); } catch (Exception e) { s.air = null; }
        try { parseSea(s, new JSONObject(get(marineUrl(sea, city.tz))), sea, city); } catch (Exception e) { s.sea = null; }
        if (withClimate) {
            try { s.climate = Climate.get(ctx, city, Climate.mmdd(city)); } catch (Exception e) { s.climate = null; }
        }
        return s;
    }

    static void parseForecast(Snapshot s, JSONObject o, City city) throws Exception {
        JSONObject cu = o.getJSONObject("current");
        Snapshot.Current c = new Snapshot.Current();
        c.time = cu.optString("time", "");
        c.t = cu.optDouble("temperature_2m", Double.NaN);
        c.f = cu.optDouble("apparent_temperature", Double.NaN);
        c.h = cu.optInt("relative_humidity_2m", 0);
        c.w = cu.optDouble("wind_speed_10m", Double.NaN);
        c.wd = cu.optDouble("wind_direction_10m", Double.NaN);
        c.g = cu.optDouble("wind_gusts_10m", Double.NaN);
        c.p = cu.optDouble("pressure_msl", Double.NaN);
        c.pr = cu.optDouble("precipitation", Double.NaN);
        c.dew = cu.optDouble("dew_point_2m", Double.NaN);
        c.cloud = cu.optInt("cloud_cover", 0);
        c.code = cu.optInt("weather_code", 0);
        c.day = cu.optInt("is_day", 1);
        s.cur = c;

        JSONObject hr = o.getJSONObject("hourly");
        JSONArray ht = hr.getJSONArray("time");
        JSONArray tt = hr.optJSONArray("temperature_2m");
        JSONArray pp = hr.optJSONArray("precipitation_probability");
        JSONArray wc = hr.optJSONArray("weather_code");
        JSONArray ws = hr.optJSONArray("wind_speed_10m");
        JSONArray uv = hr.optJSONArray("uv_index");
        JSONArray vs = hr.optJSONArray("visibility");
        JSONArray pr = hr.optJSONArray("precipitation");
        String now = nowIso(city);
        int start = 0;
        for (int i = 0; i < ht.length(); i++) {
            String t = ht.optString(i, "");
            if (t.compareTo(now) <= 0) start = i; else break;
        }
        for (int i = start; i < ht.length() && s.hours.size() < 48; i++) {
            Snapshot.Hour h = new Snapshot.Hour();
            h.time = ht.optString(i, "");
            h.t = v(tt, i); h.pop = v(pp, i); h.w = v(ws, i); h.uv = v(uv, i);
            h.vis = v(vs, i); h.pr = v(pr, i);
            h.code = wc == null || i >= wc.length() ? 0 : wc.optInt(i, 0);
            s.hours.add(h);
        }

        JSONObject dy = o.getJSONObject("daily");
        JSONArray dt = dy.getJSONArray("time");
        JSONArray dc = dy.optJSONArray("weather_code");
        JSONArray dhi = dy.optJSONArray("temperature_2m_max");
        JSONArray dlo = dy.optJSONArray("temperature_2m_min");
        JSONArray dsr = dy.optJSONArray("sunrise");
        JSONArray dss = dy.optJSONArray("sunset");
        JSONArray duv = dy.optJSONArray("uv_index_max");
        JSONArray dpr = dy.optJSONArray("precipitation_sum");
        JSONArray dpp = dy.optJSONArray("precipitation_probability_max");
        JSONArray dwm = dy.optJSONArray("wind_speed_10m_max");
        for (int i = 0; i < dt.length() && s.days.size() < 8; i++) {
            Snapshot.Day d = new Snapshot.Day();
            d.date = dt.optString(i, "");
            d.code = dc == null || i >= dc.length() ? 0 : dc.optInt(i, 0);
            d.hi = v(dhi, i); d.lo = v(dlo, i);
            d.sr = dsr == null || i >= dsr.length() ? "" : dsr.optString(i, "");
            d.ss = dss == null || i >= dss.length() ? "" : dss.optString(i, "");
            d.uv = v(duv, i); d.pr = v(dpr, i); d.pop = v(dpp, i); d.wmax = v(dwm, i);
            s.days.add(d);
        }
    }

    static void parseAir(Snapshot s, JSONObject o, City city) {
        JSONObject cu = o.optJSONObject("current");
        if (cu == null) return;
        Snapshot.Air a = new Snapshot.Air();
        a.pm25 = cu.optDouble("pm2_5", Double.NaN);
        a.pm10 = cu.optDouble("pm10", Double.NaN);
        a.aqi = cu.optDouble("european_aqi", Double.NaN);
        a.us = cu.optDouble("us_aqi", Double.NaN);
        JSONObject hr = o.optJSONObject("hourly");
        if (hr != null) {
            JSONArray ht = hr.optJSONArray("time");
            JSONArray pm = hr.optJSONArray("pm2_5");
            String now = nowIso(city);
            int start = 0;
            if (ht != null) for (int i = 0; i < ht.length(); i++) {
                String t = ht.optString(i, "");
                if (t.compareTo(now) <= 0) start = i; else break;
            }
            if (ht != null && pm != null) for (int i = start; i < ht.length() && i < pm.length() && a.t.size() < 48; i++) {
                a.t.add(ht.optString(i, ""));
                a.pm.add(v(pm, i));
            }
        }
        s.air = a;
    }

    static void parseSea(Snapshot s, JSONObject o, SeaCatalog.SeaDef def, City city) {
        Snapshot.Sea sea = new Snapshot.Sea();
        sea.id = def.id; sea.name = def.name; sea.label = def.label;
        sea.distKm = SeaCatalog.distKm(city.lat, city.lon, def.lat, def.lon);
        JSONObject hr = o.optJSONObject("hourly");
        if (hr == null) { sea.reason = "مفيش بيانات بحرية"; s.sea = sea; return; }
        JSONArray ht = hr.optJSONArray("time");
        JSONArray wh = hr.optJSONArray("wave_height");
        JSONArray wd = hr.optJSONArray("wave_direction");
        JSONArray wp = hr.optJSONArray("wave_period");
        JSONArray sl = hr.optJSONArray("sea_level_height_msl");
        JSONArray st = hr.optJSONArray("sea_surface_temperature");
        if (ht == null) { sea.reason = "مفيش بيانات بحرية"; s.sea = sea; return; }
        String now = nowIso(city);
        int idx = 0;
        for (int i = 0; i < ht.length(); i++) {
            String t = ht.optString(i, "");
            if (t.compareTo(now) <= 0) idx = i; else break;
        }
        sea.wave = v(wh, idx);
        sea.wdir = v(wd, idx);
        sea.period = v(wp, idx);
        sea.sst = v(st, idx);
        for (int i = idx; i < ht.length() && sea.t.size() < 49; i++) {
            sea.t.add(ht.optString(i, ""));
            sea.h.add(v(sl, i));
        }
        tide(sea, idx);
        sea.ok = !Double.isNaN(sea.wave);
        if (!sea.ok) sea.reason = "المصدر مش راجع بيانات موج لهذا البحر";
        s.sea = sea;
    }

    static void tide(Snapshot.Sea sea, int idx) {
        int n = sea.h.size();
        if (n == 0) return;
        sea.tideNow = sea.h.get(0);
        int nextMax = -1, nextMin = -1;
        for (int i = 1; i < n - 1; i++) {
            double a = sea.h.get(i - 1), b = sea.h.get(i), c = sea.h.get(i + 1);
            if (Double.isNaN(a) || Double.isNaN(b) || Double.isNaN(c)) continue;
            if (nextMax < 0 && b >= a && b > c) nextMax = i;
            if (nextMin < 0 && b <= a && b < c) nextMin = i;
            if (nextMax >= 0 && nextMin >= 0) break;
        }
        if (nextMax >= 0 && (nextMin < 0 || nextMax < nextMin)) {
            sea.trend = 1; sea.nextKind = "high"; sea.nextTime = sea.t.get(nextMax); sea.nextH = sea.h.get(nextMax);
        } else if (nextMin >= 0) {
            sea.trend = -1; sea.nextKind = "low"; sea.nextTime = sea.t.get(nextMin); sea.nextH = sea.h.get(nextMin);
        } else {
            sea.trend = 0;
        }
    }

    static double v(JSONArray a, int i) {
        if (a == null || i < 0 || i >= a.length() || a.isNull(i)) return Double.NaN;
        return a.optDouble(i, Double.NaN);
    }

    public static List<City> geocode(String query) throws Exception {
        String url = GEO + "?name=" + enc(query) + "&count=12&language=ar&format=json";
        JSONObject o = new JSONObject(get(url));
        List<City> out = new ArrayList<>();
        JSONArray a = o.optJSONArray("results");
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject r = a.optJSONObject(i);
            if (r == null) continue;
            out.add(new City(r.optString("name", ""), r.optString("country", ""), r.optString("admin1", ""),
                    r.optDouble("latitude", 0), r.optDouble("longitude", 0), r.optString("timezone", "Africa/Cairo")));
        }
        return out;
    }
}
