package com.sam.samaa;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public class SeaCatalog {

    public static class SeaDef {
        public final String id, name, label;
        public final double lat, lon;
        public SeaDef(String id, String name, String label, double lat, double lon) {
            this.id = id; this.name = name; this.label = label; this.lat = lat; this.lon = lon;
        }
    }

    public static final List<SeaDef> ALL = new ArrayList<>();
    static {
        ALL.add(new SeaDef("med", "البحر المتوسط", "قبالة الإسكندرية", 31.20, 29.90));
        ALL.add(new SeaDef("red", "البحر الأحمر", "قبالة الغردقة", 27.25, 33.85));
        ALL.add(new SeaDef("aqaba", "خليج العقبة", "قبالة دهب", 28.50, 34.52));
    }

    public static SeaDef byId(String id) {
        for (SeaDef s : ALL) if (s.id.equals(id)) return s;
        return ALL.get(0);
    }

    public static double distKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.asin(Math.sqrt(a));
    }

    /** Automatic mode only weighs the two main seas, so a city near a gulf still reads as the sea people know. */
    public static SeaDef nearest(double lat, double lon) {
        SeaDef best = ALL.get(0);
        double bd = Double.MAX_VALUE;
        for (SeaDef s : ALL) {
            if (!"med".equals(s.id) && !"red".equals(s.id)) continue;
            double d = distKm(lat, lon, s.lat, s.lon);
            if (d < bd) { bd = d; best = s; }
        }
        return best;
    }

    /** Automatic mode follows the closest sea to the city; manual mode uses the picked one. */
    public static SeaDef resolve(Context c, City city) {
        if (Store.seaMode(c) == 1) return byId(Store.seaId(c));
        return nearest(city.lat, city.lon);
    }

    public static boolean isManual(Context c) { return Store.seaMode(c) == 1; }
}
