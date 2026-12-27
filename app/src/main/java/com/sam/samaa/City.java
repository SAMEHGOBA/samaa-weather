package com.sam.samaa;

import org.json.JSONObject;
import java.util.Locale;

public class City {
    public String name = "", country = "", admin = "", tz = "Africa/Cairo";
    public double lat, lon;

    public City() {}

    public City(String name, String country, String admin, double lat, double lon, String tz) {
        this.name = name == null ? "" : name;
        this.country = country == null ? "" : country;
        this.admin = admin == null ? "" : admin;
        this.lat = lat; this.lon = lon;
        if (tz != null && tz.length() > 0) this.tz = tz;
    }

    public String key() { return String.format(Locale.US, "%.3f_%.3f", lat, lon); }

    public String sub() {
        String s = admin != null && admin.length() > 0 && !admin.equals(name) ? admin : country;
        return s == null ? "" : s;
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("name", name); o.put("country", country); o.put("admin", admin);
            o.put("lat", lat); o.put("lon", lon); o.put("tz", tz);
        } catch (Exception ignored) {}
        return o;
    }

    public static City fromJson(JSONObject o) {
        City c = new City();
        c.name = o.optString("name", "");
        c.country = o.optString("country", "");
        c.admin = o.optString("admin", "");
        c.lat = o.optDouble("lat", 30.0444);
        c.lon = o.optDouble("lon", 31.2357);
        c.tz = o.optString("tz", "Africa/Cairo");
        return c;
    }
}
