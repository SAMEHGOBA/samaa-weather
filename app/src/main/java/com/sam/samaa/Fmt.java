package com.sam.samaa;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class Fmt {

    static final String[] DAYS = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    static final String[] MONTHS = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    public static Date parse(String iso) {
        if (iso == null || iso.length() < 16) return null;
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            return f.parse(iso);
        } catch (Exception e) { return null; }
    }

    /** "2026-12-25T06:45" -> "6:45 ص" */
    public static String hhmm(String iso) {
        if (iso == null || iso.length() < 16) return "--";
        try {
            int h = Integer.parseInt(iso.substring(11, 13));
            String m = iso.substring(14, 16);
            String ap = h < 12 ? "ص" : "م";
            int h12 = h % 12;
            if (h12 == 0) h12 = 12;
            return h12 + ":" + m + " " + ap;
        } catch (Exception e) { return "--"; }
    }

    /** "2026-12-25" -> "الجمعة" */
    public static String dayName(String date) {
        try {
            int y = Integer.parseInt(date.substring(0, 4));
            int mo = Integer.parseInt(date.substring(5, 7));
            int d = Integer.parseInt(date.substring(8, 10));
            Calendar c = Calendar.getInstance();
            c.set(y, mo - 1, d);
            return DAYS[c.get(Calendar.DAY_OF_WEEK) - 1];
        } catch (Exception e) { return ""; }
    }

    public static String dayLabel(String date, int i) {
        if (i == 0) return "النهاردة";
        if (i == 1) return "بكرة";
        return dayName(date);
    }

    public static String dateNice(String date) {
        try {
            int mo = Integer.parseInt(date.substring(5, 7));
            int d = Integer.parseInt(date.substring(8, 10));
            return d + " " + MONTHS[mo - 1];
        } catch (Exception e) { return date; }
    }

    public static String num(double v) { return String.valueOf(Math.round(v)); }

    public static String one(double v) { return String.format(Locale.US, "%.1f", v); }

    public static String temp(double celsius, int units) {
        if (Double.isNaN(celsius)) return "--°";
        double v = units == 1 ? celsius * 9 / 5 + 32 : celsius;
        return Math.round(v) + "°";
    }

    public static double conv(double celsius, int units) {
        if (Double.isNaN(celsius)) return Double.NaN;
        return units == 1 ? celsius * 9 / 5 + 32 : celsius;
    }

    public static String windDir(double deg) {
        if (Double.isNaN(deg)) return "";
        String[] n = {"شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب"};
        int i = (int) Math.round(((deg % 360) / 45.0)) % 8;
        return n[i];
    }

    public static String wave(double m) {
        if (Double.isNaN(m)) return "";
        if (m < 0.3) return "هادي";
        if (m < 0.8) return "معتدل";
        if (m < 1.5) return "مضطرب";
        return "عالي";
    }

    public static String aqiCat(double pm25) {
        if (Double.isNaN(pm25)) return "";
        if (pm25 < 10) return "نضيف";
        if (pm25 < 20) return "مقبول";
        if (pm25 < 25) return "متوسط";
        if (pm25 < 50) return "وحش شوية";
        if (pm25 < 75) return "وحش";
        if (pm25 < 100) return "وحش جدًا";
        return "خطر";
    }

    public static String vis(double m) {
        if (Double.isNaN(m)) return "--";
        if (m >= 1000) return one(m / 1000) + " كم";
        return Math.round(m) + " م";
    }

    public static String uv(double v) {
        if (Double.isNaN(v)) return "--";
        String s;
        if (v < 3) s = "منخفض"; else if (v < 6) s = "متوسط"; else if (v < 8) s = "عالي"; else if (v < 11) s = "عالي جدًا"; else s = "خطر";
        return one(v) + " · " + s;
    }

    public static String windUnit(double kmh, int units) {
        if (Double.isNaN(kmh)) return "--";
        return units == 1 ? Math.round(kmh * 0.621371) + " ميل/س" : Math.round(kmh) + " كم/س";
    }

    public static String cond(int code) {
        if (code == 0) return "صحو";
        if (code == 1) return "صحو إلى حد ما";
        if (code == 2) return "غيوم متفرقة";
        if (code == 3) return "غيوم";
        if (code == 45 || code == 48) return "شبورة";
        if (code == 30 || code == 35) return "تراب";
        if (code >= 51 && code <= 57) return "رذاذ";
        if (code >= 61 && code <= 65) return "مطر";
        if (code == 66 || code == 67) return "مطر متجمد";
        if (code >= 71 && code <= 77) return "تلج";
        if (code >= 80 && code <= 82) return "مطر متقطع";
        if (code == 85 || code == 86) return "تلج متقطع";
        if (code >= 95) return "رعد وبرق";
        return "غيوم";
    }
}
