package com.sam.samaa;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;

public class Widgets {

    static int accent(Context c) {
        int id = Store.themeId(c);
        int res = id == 1 ? R.color.widget_accent_green : id == 2 ? R.color.widget_accent_yellow : R.color.widget_accent_blue;
        return c.getResources().getColor(res);
    }

    static PendingIntent open(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(c, 100, i, flags);
    }

    public static void refreshAsync(final Context c) {
        new Thread(new Runnable() {
            public void run() {
                try { RefreshJob.refreshAll(c); } catch (Exception ignored) {}
            }
        }).start();
    }

    public static void updateAll(Context c) {
        try { updateSky(c); } catch (Exception ignored) {}
        try { updateRain(c); } catch (Exception ignored) {}
        try { updateWind(c); } catch (Exception ignored) {}
        try { updateGauge(c); } catch (Exception ignored) {}
    }

    static void paintSky(Context c, RemoteViews v, Snapshot s, int wDp, int hDp) {
        int code = 3;
        boolean isDay = true;
        if (s != null && s.cur != null) { code = s.cur.code; isDay = s.cur.day == 1; }
        float d = c.getResources().getDisplayMetrics().density;
        int wPx = Math.max(120, Math.min(1400, Math.round(wDp * d)));
        int hPx = Math.max(80, Math.min(1000, Math.round(hDp * d)));
        v.setImageViewResource(R.id.w_sky, SkyPhoto.res(code, isDay));
    }

    public static void updateSky(Context c) {
        Snapshot s = Store.loadSnapshot(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, SkyWidgetProvider.class))) {
            m.updateAppWidget(id, sky(c, s, id, m));
        }
    }

    /** id, label, value — the readings he can switch on, in the order they appear. */
    static String[][] items(Context c, Snapshot s) {
        int u = Store.units(c);
        String wind = "", hum = "", press = "", rain = "", uv = "", sun = "", air = "", sea = "";
        if (s != null && s.cur != null) {
            wind = Fmt.windUnit(s.cur.w, u) + " " + Fmt.windDir(s.cur.wd);
            hum = s.cur.h + "%";
            press = Double.isNaN(s.cur.p) ? "" : Math.round(s.cur.p) + " hPa";
        }
        if (s != null && !s.hours.isEmpty()) {
            double maxPop = 0;
            for (int i = 0; i < Math.min(12, s.hours.size()); i++) {
                double v = s.hours.get(i).pop;
                if (!Double.isNaN(v) && v > maxPop) maxPop = v;
            }
            rain = Math.round(maxPop) + "%";
            if (!Double.isNaN(s.hours.get(0).uv)) uv = Fmt.one(s.hours.get(0).uv);
        }
        if (s != null && !s.days.isEmpty()) {
            sun = Fmt.hhmm(s.days.get(0).sr) + " · " + Fmt.hhmm(s.days.get(0).ss);
        }
        if (s != null && s.air != null && !Double.isNaN(s.air.pm25)) air = "PM2.5 " + Fmt.num(s.air.pm25);
        if (s != null && s.sea != null && s.sea.ok) {
            sea = Fmt.one(s.sea.wave) + " م " + (s.sea.trend > 0 ? "مد" : s.sea.trend < 0 ? "جزر" : "");
        }
        return new String[][]{
                {"wind", "رياح", wind},
                {"humidity", "رطوبة", hum},
                {"pressure", "ضغط", press},
                {"rain", "مطر", rain},
                {"uv", "UV", uv},
                {"sun", "شروق وغروب", sun},
                {"air", "هوا", air},
                {"sea", "بحر", sea}
        };
    }

    /** The readings he can put on the widget, in the order they fill the four lines under the temperature. */
    static String[][] infoLines(Context c, Snapshot s) {
        int u = Store.units(c);
        String feels = "", wind = "", sun = "", hum = "", press = "", rain = "", uv = "", air = "", sea = "";
        if (s != null && s.cur != null) {
            feels = "الإحساس " + Fmt.temp(s.cur.f, u);
            wind = "رياح " + Fmt.windUnit(s.cur.w, u) + " " + Fmt.windDir(s.cur.wd);
            hum = "رطوبة " + s.cur.h + "%";
            press = Double.isNaN(s.cur.p) ? "" : "ضغط " + Math.round(s.cur.p) + " hPa";
        }
        if (s != null && !s.days.isEmpty()) {
            sun = "شروق " + Fmt.hhmm(s.days.get(0).sr) + " · غروب " + Fmt.hhmm(s.days.get(0).ss);
        }
        if (s != null && !s.hours.isEmpty()) {
            double maxPop = 0;
            for (int i = 0; i < Math.min(12, s.hours.size()); i++) {
                double v = s.hours.get(i).pop;
                if (!Double.isNaN(v) && v > maxPop) maxPop = v;
            }
            rain = "مطر " + Math.round(maxPop) + "%";
            if (!Double.isNaN(s.hours.get(0).uv)) uv = "UV " + Fmt.one(s.hours.get(0).uv);
        }
        if (s != null && s.air != null && !Double.isNaN(s.air.pm25)) air = "هوا PM2.5 " + Fmt.num(s.air.pm25);
        if (s != null && s.sea != null && s.sea.ok) {
            sea = "بحر " + Fmt.one(s.sea.wave) + " م" + (s.sea.trend > 0 ? " مد" : s.sea.trend < 0 ? " جزر" : "");
        }
        return new String[][]{
                {"feels", feels}, {"wind", wind}, {"sun", sun}, {"humidity", hum},
                {"pressure", press}, {"rain", rain}, {"uv", uv}, {"air", air}, {"sea", sea}
        };
    }

    static Bitmap dayIcon(Context c, int code, boolean day, int px, int accent) {
        Bitmap bm = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        int warm = code <= 2 ? 0xFFFFD24A : accent;
        IconPainter.weather(new android.graphics.Canvas(bm), code, day, px, warm, 0xFFFFFFFF, 0xF2FFFFFF);
        return bm;
    }

    static RemoteViews sky(Context c, Snapshot s, int id, AppWidgetManager m) {
        int minW = 250, minH = 180;
        try {
            Bundle o = m.getAppWidgetOptions(id);
            minW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
            minH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180);
        } catch (Exception ignored) {}
        boolean large = minW >= 250 && minH >= 150;
        return sky(c, s, large, minW, minH);
    }

    static RemoteViews sky(Context c, Snapshot s, boolean large, int minW, int minH) {
        float d = c.getResources().getDisplayMetrics().density;
        int wPx = Math.max(120, Math.min(1600, Math.round(minW * d)));
        int hPx = Math.max(80, Math.min(1200, Math.round(minH * d)));

        int code = 3;
        boolean isDay = true;
        if (s != null && s.cur != null) { code = s.cur.code; isDay = s.cur.day == 1; }
        int u = Store.units(c);

        if (!large) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_sky_small);
            v.setImageViewResource(R.id.w_sky, SkyPhoto.res(code, isDay));
            v.setTextViewText(R.id.w_city, s == null ? "" : s.city.name);
            v.setTextViewText(R.id.w_temp, s == null || s.cur == null ? "--°" : Fmt.temp(s.cur.t, u));
            v.setTextViewText(R.id.w_cond, s == null || s.cur == null ? "" : Fmt.cond(s.cur.code));
            v.setTextViewText(R.id.w_hilow, s == null || s.days.isEmpty() ? ""
                    : "العظمى " + Fmt.temp(s.days.get(0).hi, u) + " · الصغرى " + Fmt.temp(s.days.get(0).lo, u));
            v.setOnClickPendingIntent(R.id.w_root, open(c));
            return v;
        }

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_sky_large);
        v.setImageViewResource(R.id.w_sky, SkyPhoto.res(code, isDay));
        java.util.Set<String> on = Store.widgetItems(c);
        v.setViewVisibility(R.id.w_time, on.contains("clock") ? android.view.View.VISIBLE : android.view.View.GONE);

        v.setTextViewText(R.id.w_city, s == null ? "" : s.city.name);

        String date = "";
        if (s != null && !s.days.isEmpty() && s.days.get(0).date.length() >= 10) {
            date = Fmt.dayName(s.days.get(0).date) + " · " + Fmt.dateNice(s.days.get(0).date);
        }
        v.setTextViewText(R.id.w_date, date);
        v.setViewVisibility(R.id.w_date, on.contains("date") && date.length() > 0
                ? android.view.View.VISIBLE : android.view.View.GONE);

        v.setViewVisibility(R.id.w_time, on.contains("clock") ? android.view.View.VISIBLE : android.view.View.GONE);
        v.setTextViewText(R.id.w_temp, s == null || s.cur == null ? "--°" : Fmt.temp(s.cur.t, u));

        String cond = s == null || s.cur == null ? "" : Fmt.cond(s.cur.code);
        v.setTextViewText(R.id.w_cond, cond);
        v.setViewVisibility(R.id.w_cond, on.contains("condition") && cond.length() > 0
                ? android.view.View.VISIBLE : android.view.View.GONE);

        String hl = "";
        if (s != null && !s.days.isEmpty()) {
            hl = "العظمى " + Fmt.temp(s.days.get(0).hi, u) + " · الصغرى " + Fmt.temp(s.days.get(0).lo, u);
        }
        v.setTextViewText(R.id.w_hilow, hl);
        v.setViewVisibility(R.id.w_hilow, on.contains("hilow") && hl.length() > 0
                ? android.view.View.VISIBLE : android.view.View.GONE);

        int[] lines = {R.id.w_feels, R.id.w_wind, R.id.w_sun}; // three fit at 4x3; the fourth would clip
        int slot = 0;
        for (String[] line : infoLines(c, s)) {
            if (slot >= lines.length) break;
            if (!on.contains(line[0]) || line[1].isEmpty()) continue;
            v.setTextViewText(lines[slot], line[1]);
            v.setViewVisibility(lines[slot], android.view.View.VISIBLE);
            slot++;
        }
        for (int i = slot; i < lines.length; i++) v.setViewVisibility(lines[i], android.view.View.GONE);

        boolean strip = on.contains("strip") && s != null && s.days.size() >= 5;
        v.setViewVisibility(R.id.w_strip, strip ? android.view.View.VISIBLE : android.view.View.GONE);
        if (strip) {
            int accent = accent(c);
            int px = framesDp(c, 28);
            int[] nameIds = {R.id.w_d1_name, R.id.w_d2_name, R.id.w_d3_name, R.id.w_d4_name, R.id.w_d5_name};
            int[] iconIds = {R.id.w_d1_icon, R.id.w_d2_icon, R.id.w_d3_icon, R.id.w_d4_icon, R.id.w_d5_icon};
            int[] hlIds = {R.id.w_d1_hl, R.id.w_d2_hl, R.id.w_d3_hl, R.id.w_d4_hl, R.id.w_d5_hl};
            for (int i = 0; i < 5; i++) {
                Snapshot.Day day = s.days.get(i);
                v.setTextViewText(nameIds[i], Fmt.dayLabel(day.date, i));
                v.setImageViewBitmap(iconIds[i], dayIcon(c, day.code, true, px, accent));
                v.setTextViewText(hlIds[i], Fmt.temp(day.hi, u) + " / " + Fmt.temp(day.lo, u));
            }
        }

        java.util.List<Alerts.A> al = Alerts.evaluate(s);
        if (!al.isEmpty()) {
            v.setTextViewText(R.id.w_alert, al.get(0).title);
            v.setViewVisibility(R.id.w_alert, android.view.View.VISIBLE);
        } else {
            v.setViewVisibility(R.id.w_alert, android.view.View.GONE);
        }

        v.setOnClickPendingIntent(R.id.w_root, open(c));
        return v;
    }

    static int framesDp(Context c, float dp) { return Math.round(dp * c.getResources().getDisplayMetrics().density); }

    public static void updateRain(Context c) {
        Snapshot s = Store.loadSnapshot(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, RainWidgetProvider.class))) {
            m.updateAppWidget(id, rain(c, s));
        }
    }

    public static void updateWind(Context c) {
        Snapshot s = Store.loadSnapshot(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, WindWidgetProvider.class))) {
            m.updateAppWidget(id, wind(c, s));
        }
    }

    public static void updateGauge(Context c) {
        Snapshot s = Store.loadSnapshot(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, GaugeWidgetProvider.class))) {
            m.updateAppWidget(id, gauge(c, s));
        }
    }

    static RemoteViews rain(Context c, Snapshot s) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_rain);
        int accent = accent(c);
        int size = framesDp(c, 26);
        boolean raining = false;
        String main = "مفيش مطر", sub = "";
        if (s == null) {
            main = "بجيب البيانات";
        } else {
            if (s.cur != null) {
                if (s.cur.code >= 51 && s.cur.code <= 67 || s.cur.code >= 80 && s.cur.code <= 82 || s.cur.code >= 95) raining = true;
                if (!Double.isNaN(s.cur.pr) && s.cur.pr > 0.05) raining = true;
            }
            if (raining) {
                main = "بتمطر دلوقتي";
                sub = Fmt.cond(s.cur.code) + (Double.isNaN(s.cur.pr) ? "" : " · " + Fmt.one(s.cur.pr) + " مم");
            } else {
                String next = nextRain(s);
                main = "مفيش مطر";
                sub = next.length() > 0 ? "أقرب مطر: " + next : "مفيش مطر في التوقعات";
            }
        }
        paintSky(c, v, s, 220, 110);
        v.setTextViewText(R.id.w_title, "المطر · " + (s == null ? "" : s.city.name));
        v.setTextViewText(R.id.w_main, main);
        v.setTextViewText(R.id.w_sub, sub);
        v.setTextColor(R.id.w_main, 0xFFFFFFFF);
        v.setTextColor(R.id.w_sub, 0xFFA9C4DC);
        v.setTextColor(R.id.w_title, accent);
        for (int i = 0; i < 3; i++) {
            int id = i == 0 ? R.id.w_icon1 : (i == 1 ? R.id.w_icon2 : R.id.w_icon3);
            Bitmap bm = raining ? IconPainter.rainFrame(i, size, accent)
                    : IconPainter.rainFrame(i, size, 0xFF6E8CA8);
            v.setImageViewBitmap(id, bm);
        }
        v.setInt(R.id.w_flip, "setFlipInterval", 600);
        v.setOnClickPendingIntent(R.id.w_root, open(c));
        return v;
    }

    static String nextRain(Snapshot s) {
        if (s == null) return "";
        for (int i = 0; i < s.hours.size(); i++) {
            Snapshot.Hour h = s.hours.get(i);
            boolean rain = (h.code >= 51 && h.code <= 67) || (h.code >= 80 && h.code <= 82) || h.code >= 95;
            if (!rain && !Double.isNaN(h.pop) && h.pop >= 60 && !Double.isNaN(h.pr) && h.pr >= 0.2) rain = true;
            if (rain) {
                if (i == 0) return "دلوقتي";
                if (i <= 12) return "خلال " + i + " ساعات";
                return Fmt.hhmm(h.time);
            }
        }
        return "";
    }

    static RemoteViews wind(Context c, Snapshot s) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_wind);
        int accent = accent(c);
        int size = framesDp(c, 26);
        String main = "--", sub = "";
        if (s == null) {
            main = "بجيب البيانات";
        } else if (s.cur != null) {
            int u = Store.units(c);
            main = Fmt.windUnit(s.cur.w, u);
            sub = Fmt.windDir(s.cur.wd) + (Double.isNaN(s.cur.g) ? "" : " · هبات " + Fmt.windUnit(s.cur.g, u));
        }
        paintSky(c, v, s, 220, 110);
        v.setTextViewText(R.id.w_title, "الرياح · " + (s == null ? "" : s.city.name));
        v.setTextViewText(R.id.w_main, main);
        v.setTextViewText(R.id.w_sub, sub);
        v.setTextColor(R.id.w_main, 0xFFFFFFFF);
        v.setTextColor(R.id.w_sub, 0xFFA9C4DC);
        v.setTextColor(R.id.w_title, accent);
        for (int i = 0; i < 3; i++) {
            int id = i == 0 ? R.id.w_icon1 : (i == 1 ? R.id.w_icon2 : R.id.w_icon3);
            v.setImageViewBitmap(id, IconPainter.windFrame(i, size, accent));
        }
        v.setInt(R.id.w_flip, "setFlipInterval", 500);
        v.setOnClickPendingIntent(R.id.w_root, open(c));
        return v;
    }

    static RemoteViews gauge(Context c, Snapshot s) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_gauge);
        int accent = accent(c);
        String main = "--", sub = "";
        double t = Double.NaN, lo = Double.NaN, hi = Double.NaN;
        if (s != null && s.cur != null) {
            t = Fmt.conv(s.cur.t, Store.units(c));
            if (!s.days.isEmpty()) {
                lo = Fmt.conv(s.days.get(0).lo, Store.units(c));
                hi = Fmt.conv(s.days.get(0).hi, Store.units(c));
            }
            main = Fmt.temp(s.cur.t, Store.units(c));
            sub = Fmt.cond(s.cur.code) + " · الإحساس " + Fmt.temp(s.cur.f, Store.units(c));
        } else if (s == null) {
            main = "بجيب البيانات";
        }
        // the gauge travels inside the RemoteViews, so it is capped to keep the whole widget
        // inside one binder transaction: a full-density bitmap here was 713 KB on its own
        int w = framesDp(c, 220), h = framesDp(c, 90);
        int capW = 480;
        if (w > capW) { h = Math.round(h * (capW / (float) w)); w = capW; }
        v.setImageViewBitmap(R.id.w_gauge, IconPainter.gauge(t, lo, hi, w, h, 0xFFFFFFFF, 0xFFA9C4DC,
                c.getResources().getDisplayMetrics().density));
        paintSky(c, v, s, 220, 110);
        v.setTextViewText(R.id.w_title, "الحرارة · " + (s == null ? "" : s.city.name));
        v.setTextViewText(R.id.w_sub, sub);
        v.setTextColor(R.id.w_sub, 0xFFA9C4DC);
        v.setTextColor(R.id.w_title, accent);
        v.setOnClickPendingIntent(R.id.w_root, open(c));
        return v;
    }
}
