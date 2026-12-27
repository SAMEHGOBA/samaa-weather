package com.sam.samaa;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Snapshot {
    public City city = new City();
    public long fetchedAt;
    public Current cur;
    public List<Hour> hours = new ArrayList<>();
    public List<Day> days = new ArrayList<>();
    public Air air;
    public Sea sea;
    public Climate climate;

    public static class Current {
        public String time = "";
        public double t = Double.NaN, f = Double.NaN, w = Double.NaN, wd = Double.NaN, g = Double.NaN;
        public double p = Double.NaN, pr = Double.NaN, dew = Double.NaN;
        public int h, code, day, cloud;
    }

    public static class Hour {
        public String time = "";
        public double t = Double.NaN, pop = Double.NaN, w = Double.NaN, uv = Double.NaN, vis = Double.NaN, pr = Double.NaN;
        public int code;
    }

    public static class Day {
        public String date = "", sr = "", ss = "";
        public int code;
        public double hi = Double.NaN, lo = Double.NaN, uv = Double.NaN, pr = Double.NaN, pop = Double.NaN, wmax = Double.NaN;
    }

    public static class Air {
        public double pm25 = Double.NaN, pm10 = Double.NaN, aqi = Double.NaN, us = Double.NaN;
        public List<String> t = new ArrayList<>();
        public List<Double> pm = new ArrayList<>();
    }

    public static class Sea {
        public String id = "", name = "", label = "";
        public double distKm = -1;
        public boolean ok = false;
        public String reason = "";
        public double wave = Double.NaN, wdir = Double.NaN, period = Double.NaN, sst = Double.NaN;
        public List<String> t = new ArrayList<>();
        public List<Double> h = new ArrayList<>();
        public double tideNow = Double.NaN;
        public int trend; // 1 rising, -1 falling, 0 unknown
        public String nextKind = ""; // "high" / "low"
        public String nextTime = "";
        public double nextH = Double.NaN;
    }

    public static class Climate {
        public boolean ok = false;
        public String mmdd = "";
        public double avgHi = Double.NaN, avgLo = Double.NaN, recLo = Double.NaN, recHi = Double.NaN;
        public int recLoYear, recHiYear;
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("city", city.toJson());
            o.put("fetchedAt", fetchedAt);
            if (cur != null) {
                JSONObject c = new JSONObject();
                c.put("time", cur.time); c.put("t", n(cur.t)); c.put("f", n(cur.f));
                c.put("w", n(cur.w)); c.put("wd", n(cur.wd)); c.put("g", n(cur.g));
                c.put("p", n(cur.p)); c.put("pr", n(cur.pr)); c.put("dew", n(cur.dew));
                c.put("h", cur.h); c.put("code", cur.code); c.put("day", cur.day); c.put("cloud", cur.cloud);
                o.put("cur", c);
            }
            JSONArray hs = new JSONArray();
            for (Hour h : hours) {
                JSONObject c = new JSONObject();
                c.put("time", h.time); c.put("t", n(h.t)); c.put("pop", n(h.pop)); c.put("w", n(h.w));
                c.put("uv", n(h.uv)); c.put("vis", n(h.vis)); c.put("pr", n(h.pr)); c.put("code", h.code);
                hs.put(c);
            }
            o.put("hours", hs);
            JSONArray ds = new JSONArray();
            for (Day d : days) {
                JSONObject c = new JSONObject();
                c.put("date", d.date); c.put("sr", d.sr); c.put("ss", d.ss); c.put("code", d.code);
                c.put("hi", n(d.hi)); c.put("lo", n(d.lo)); c.put("uv", n(d.uv)); c.put("pr", n(d.pr));
                c.put("pop", n(d.pop)); c.put("wmax", n(d.wmax));
                ds.put(c);
            }
            o.put("days", ds);
            if (air != null) {
                JSONObject a = new JSONObject();
                a.put("pm25", n(air.pm25)); a.put("pm10", n(air.pm10)); a.put("aqi", n(air.aqi)); a.put("us", n(air.us));
                a.put("t", new JSONArray(air.t));
                JSONArray v = new JSONArray();
                for (Double d : air.pm) v.put(n(d));
                a.put("pm", v);
                o.put("air", a);
            }
            if (sea != null) {
                JSONObject s = new JSONObject();
                s.put("id", sea.id); s.put("name", sea.name); s.put("label", sea.label);
                s.put("distKm", sea.distKm); s.put("ok", sea.ok); s.put("reason", sea.reason);
                s.put("wave", n(sea.wave)); s.put("wdir", n(sea.wdir)); s.put("period", n(sea.period)); s.put("sst", n(sea.sst));
                s.put("t", new JSONArray(sea.t));
                JSONArray v = new JSONArray();
                for (Double d : sea.h) v.put(n(d));
                s.put("h", v);
                s.put("tideNow", n(sea.tideNow)); s.put("trend", sea.trend);
                s.put("nextKind", sea.nextKind); s.put("nextTime", sea.nextTime); s.put("nextH", n(sea.nextH));
                o.put("sea", s);
            }
            if (climate != null) {
                JSONObject c = new JSONObject();
                c.put("ok", climate.ok); c.put("mmdd", climate.mmdd);
                c.put("avgHi", n(climate.avgHi)); c.put("avgLo", n(climate.avgLo));
                c.put("recLo", n(climate.recLo)); c.put("recHi", n(climate.recHi));
                c.put("recLoYear", climate.recLoYear); c.put("recHiYear", climate.recHiYear);
                o.put("climate", c);
            }
        } catch (Exception ignored) {}
        return o;
    }

    public static Snapshot fromJson(JSONObject o) {
        Snapshot s = new Snapshot();
        try {
            s.city = City.fromJson(o.optJSONObject("city"));
            s.fetchedAt = o.optLong("fetchedAt", 0);
            JSONObject c = o.optJSONObject("cur");
            if (c != null) {
                Current x = new Current();
                x.time = c.optString("time", ""); x.t = c.optDouble("t", Double.NaN); x.f = c.optDouble("f", Double.NaN);
                x.w = c.optDouble("w", Double.NaN); x.wd = c.optDouble("wd", Double.NaN); x.g = c.optDouble("g", Double.NaN);
                x.p = c.optDouble("p", Double.NaN); x.pr = c.optDouble("pr", Double.NaN); x.dew = c.optDouble("dew", Double.NaN);
                x.h = c.optInt("h", 0); x.code = c.optInt("code", 0); x.day = c.optInt("day", 1); x.cloud = c.optInt("cloud", 0);
                s.cur = x;
            }
            JSONArray hs = o.optJSONArray("hours");
            if (hs != null) for (int i = 0; i < hs.length(); i++) {
                JSONObject x = hs.getJSONObject(i);
                Hour h = new Hour();
                h.time = x.optString("time", ""); h.t = x.optDouble("t", Double.NaN); h.pop = x.optDouble("pop", Double.NaN);
                h.w = x.optDouble("w", Double.NaN); h.uv = x.optDouble("uv", Double.NaN); h.vis = x.optDouble("vis", Double.NaN);
                h.pr = x.optDouble("pr", Double.NaN); h.code = x.optInt("code", 0);
                s.hours.add(h);
            }
            JSONArray ds = o.optJSONArray("days");
            if (ds != null) for (int i = 0; i < ds.length(); i++) {
                JSONObject x = ds.getJSONObject(i);
                Day d = new Day();
                d.date = x.optString("date", ""); d.sr = x.optString("sr", ""); d.ss = x.optString("ss", "");
                d.code = x.optInt("code", 0); d.hi = x.optDouble("hi", Double.NaN); d.lo = x.optDouble("lo", Double.NaN);
                d.uv = x.optDouble("uv", Double.NaN); d.pr = x.optDouble("pr", Double.NaN);
                d.pop = x.optDouble("pop", Double.NaN); d.wmax = x.optDouble("wmax", Double.NaN);
                s.days.add(d);
            }
            JSONObject a = o.optJSONObject("air");
            if (a != null) {
                Air x = new Air();
                x.pm25 = a.optDouble("pm25", Double.NaN); x.pm10 = a.optDouble("pm10", Double.NaN);
                x.aqi = a.optDouble("aqi", Double.NaN); x.us = a.optDouble("us", Double.NaN);
                JSONArray t = a.optJSONArray("t"), v = a.optJSONArray("pm");
                if (t != null) for (int i = 0; i < t.length(); i++) x.t.add(t.optString(i, ""));
                if (v != null) for (int i = 0; i < v.length(); i++) x.pm.add(v.isNull(i) ? Double.NaN : v.optDouble(i, Double.NaN));
                s.air = x;
            }
            JSONObject se = o.optJSONObject("sea");
            if (se != null) {
                Sea x = new Sea();
                x.id = se.optString("id", ""); x.name = se.optString("name", ""); x.label = se.optString("label", "");
                x.distKm = se.optDouble("distKm", -1); x.ok = se.optBoolean("ok", false); x.reason = se.optString("reason", "");
                x.wave = se.optDouble("wave", Double.NaN); x.wdir = se.optDouble("wdir", Double.NaN);
                x.period = se.optDouble("period", Double.NaN); x.sst = se.optDouble("sst", Double.NaN);
                JSONArray t = se.optJSONArray("t"), v = se.optJSONArray("h");
                if (t != null) for (int i = 0; i < t.length(); i++) x.t.add(t.optString(i, ""));
                if (v != null) for (int i = 0; i < v.length(); i++) x.h.add(v.isNull(i) ? Double.NaN : v.optDouble(i, Double.NaN));
                x.tideNow = se.optDouble("tideNow", Double.NaN); x.trend = se.optInt("trend", 0);
                x.nextKind = se.optString("nextKind", ""); x.nextTime = se.optString("nextTime", "");
                x.nextH = se.optDouble("nextH", Double.NaN);
                s.sea = x;
            }
            JSONObject cl = o.optJSONObject("climate");
            if (cl != null) {
                Climate x = new Climate();
                x.ok = cl.optBoolean("ok", false); x.mmdd = cl.optString("mmdd", "");
                x.avgHi = cl.optDouble("avgHi", Double.NaN); x.avgLo = cl.optDouble("avgLo", Double.NaN);
                x.recLo = cl.optDouble("recLo", Double.NaN); x.recHi = cl.optDouble("recHi", Double.NaN);
                x.recLoYear = cl.optInt("recLoYear", 0); x.recHiYear = cl.optInt("recHiYear", 0);
                s.climate = x;
            }
        } catch (Exception ignored) {}
        return s;
    }

    static Object n(double v) { return Double.isNaN(v) ? JSONObject.NULL : (Object) v; }
}
