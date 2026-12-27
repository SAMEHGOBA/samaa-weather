package com.sam.samaa;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;

public class Alerts {

    public static final String CHANNEL = "samaa_alerts";

    public static class A {
        public String key, title, body;
        A(String k, String t, String b) { key = k; title = t; body = b; }
    }

    public static List<A> evaluate(Snapshot s) {
        List<A> out = new ArrayList<>();
        if (s == null) return out;
        String city = s.city.name;

        if (s.cur != null) {
            if (s.cur.code >= 95) out.add(new A("storm", "عواصف رعدية في " + city,
                    "متوقع رعد وبرق دلوقتي. خد بالك وانت برة."));
            if (s.cur.code == 30 || s.cur.code == 35) out.add(new A("dust", "عاصفة ترابية في " + city,
                    "في تراب في الهوا. حاول تقلل الخروج واقفل الشبابيك."));
            if (!Double.isNaN(s.cur.w) && s.cur.w >= 50) out.add(new A("wind", "رياح قوية في " + city,
                    "سرعة الرياح " + Math.round(s.cur.w) + " كم/س. خد بالك من حاجات خفيفة برة."));
        }

        if (!s.hours.isEmpty()) {
            for (int i = 0; i < Math.min(6, s.hours.size()); i++) {
                Snapshot.Hour h = s.hours.get(i);
                if (!Double.isNaN(h.pop) && h.pop >= 60 && !Double.isNaN(h.pr) && h.pr >= 0.3) {
                    out.add(new A("rain", "المطر جاي في " + city,
                            "احتمال مطر " + Math.round(h.pop) + "% خلال " + (i == 0 ? "الساعة الجاية" : i + " ساعات") + ". خد شمسية معاك."));
                    break;
                }
            }
            for (int i = 0; i < Math.min(12, s.hours.size()); i++) {
                Snapshot.Hour h = s.hours.get(i);
                if (h.code >= 95) {
                    out.add(new A("storm", "عواصف رعدية في " + city, "متوقع رعد وبرق خلال 12 ساعة."));
                    break;
                }
            }
            for (int i = 0; i < Math.min(12, s.hours.size()); i++) {
                Snapshot.Hour h = s.hours.get(i);
                if (!Double.isNaN(h.w) && h.w >= 55) {
                    out.add(new A("wind", "رياح قوية في " + city, "متوقع رياح لحد " + Math.round(h.w) + " كم/س خلال 12 ساعة."));
                    break;
                }
            }
        }

        if (!s.days.isEmpty()) {
            Snapshot.Day d = s.days.get(0);
            if (!Double.isNaN(d.hi) && d.hi >= 40) out.add(new A("heat", "موجة حر في " + city,
                    "العظمى النهاردة " + Math.round(d.hi) + "°. اشرب مية كتير وابعد عن الشمس."));
            if (!Double.isNaN(d.lo) && d.lo <= 4) out.add(new A("cold", "برد قارس في " + city,
                    "الصغرى النهاردة " + Math.round(d.lo) + "°. البس تقيل."));
            if (!Double.isNaN(d.pr) && d.pr >= 10) out.add(new A("heavyrain", "أمطار غزيرة متوقعة في " + city,
                    "متوقع " + Math.round(d.pr) + " مم مطر النهاردة."));
        }

        if (s.air != null && !Double.isNaN(s.air.pm25) && s.air.pm25 >= 100) {
            out.add(new A("air", "هوا ملوث في " + city,
                    "PM2.5 وصل " + Math.round(s.air.pm25) + " µg/m³. يفضل تقفل الشبابيك."));
        }

        if (s.sea != null && s.sea.ok && !Double.isNaN(s.sea.wave) && s.sea.wave >= 1.5) {
            out.add(new A("sea", "بحر مضطرب — " + s.sea.name,
                    "ارتفاع الموج " + fmt1(s.sea.wave) + " م. مش وقت سباحة."));
        }
        return out;
    }

    static String fmt1(double v) { return String.format(java.util.Locale.US, "%.1f", v); }

    public static void notifyAll(Context c, Snapshot s) {
        if (!Store.alertsOn(c)) return;
        List<A> list = evaluate(s);
        long now = System.currentTimeMillis();
        for (A a : list) {
            long seen = Store.alertSeen(c, a.key);
            if (now - seen < 3L * 3600 * 1000) continue;
            Store.setAlertSeen(c, a.key, now);
            post(c, a);
        }
    }

    static void post(Context c, A a) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "تنبيهات الجو", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيهات المطر والرياح والجو");
            ch.enableVibration(true);
            ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null);
            nm.createNotificationChannel(ch);
        }
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, a.key.hashCode(), i, flags);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(c, CHANNEL);
        else b = new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(a.title)
                .setContentText(a.body)
                .setStyle(new Notification.BigTextStyle().bigText(a.body))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setVibrate(new long[]{0, 250, 150, 250});
        nm.notify(a.key.hashCode(), b.build());
    }
}
