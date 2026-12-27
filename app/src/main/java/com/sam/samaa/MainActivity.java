package com.sam.samaa;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    Snapshot snap;
    boolean loading;
    final Handler ui = new Handler(Looper.getMainLooper());

    TextView cityName, citySub, temp, cond, feels, hilow, updated, footer;
    WeatherIconView icon;
    MaterialCardView alertCard;
    TextView alertTitle, alertBody;
    TextView windValue, windSub, humValue, humSub, pressValue, pressSub, visValue, visSub;
    TextView uvValue, uvSub, cloudValue, cloudSub, dewValue, dewSub, rainValue, rainSub;
    LinearLayout hourlyRow, dailyList;
    TextView srValue, srSub, ssValue, ssSub, dayLenValue, dayLenSub, uvMaxValue, uvMaxSub;
    LinearLayout airRow, tomRow;
    TextView airTitle, airValue, airNote, tomTitle, tomValue, tomNote;
    TextView onTodaySub, avgValue, recLowValue, recLowYear, recHighValue, recHighYear, onTodayCmp, onTodayNote;
    TextView seaTitle, seaSub, waveValue, waveSub, wdirValue, wdirSub, sstValue, sstSub, tideValue, tideSub, nextTide, seaUnavailable, seaNote;
    LinearLayout seaBlock;
    MaterialCardView updateCard;
    TextView updateTitle, updateNotes;
    MaterialButton updateButton;
    Update.Info pendingUpdate;

    @Override
    protected void onCreate(Bundle b) {
        applyTheme();
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        bind();
        MaterialToolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        snap = Store.loadSnapshot(this);
        render();
        refresh();
        checkForUpdate();
        askNotifications();
        RefreshJob.schedule(this);
    }

    void applyTheme() {
        int id = Store.themeId(this);
        setTheme(id == 1 ? R.style.Theme_Samaa_Green : id == 2 ? R.style.Theme_Samaa_Yellow : R.style.Theme_Samaa_Blue);
        int mode = Store.mode(this);
        AppCompatDelegate.setDefaultNightMode(mode == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                : mode == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    int attr(int a) {
        TypedValue tv = new TypedValue();
        getTheme().resolveAttribute(a, tv, true);
        return tv.data;
    }

    int cPrimary() { return attr(com.google.android.material.R.attr.colorPrimary); }
    int cSurface() { return attr(com.google.android.material.R.attr.colorOnSurface); }
    int cVariant() { return attr(com.google.android.material.R.attr.colorOnSurfaceVariant); }
    int cError() { return attr(com.google.android.material.R.attr.colorError); }

    void bind() {
        cityName = findViewById(R.id.cityName);
        citySub = findViewById(R.id.citySub);
        temp = findViewById(R.id.temp);
        cond = findViewById(R.id.cond);
        feels = findViewById(R.id.feels);
        hilow = findViewById(R.id.hilow);
        updated = findViewById(R.id.updated);
        footer = findViewById(R.id.footer);
        icon = findViewById(R.id.icon);
        alertCard = findViewById(R.id.alertCard);
        alertTitle = findViewById(R.id.alertTitle);
        alertBody = findViewById(R.id.alertBody);
        windValue = findViewById(R.id.windValue); windSub = findViewById(R.id.windSub);
        humValue = findViewById(R.id.humValue); humSub = findViewById(R.id.humSub);
        pressValue = findViewById(R.id.pressValue); pressSub = findViewById(R.id.pressSub);
        visValue = findViewById(R.id.visValue); visSub = findViewById(R.id.visSub);
        uvValue = findViewById(R.id.uvValue); uvSub = findViewById(R.id.uvSub);
        cloudValue = findViewById(R.id.cloudValue); cloudSub = findViewById(R.id.cloudSub);
        dewValue = findViewById(R.id.dewValue); dewSub = findViewById(R.id.dewSub);
        rainValue = findViewById(R.id.rainValue); rainSub = findViewById(R.id.rainSub);
        hourlyRow = findViewById(R.id.hourlyRow);
        dailyList = findViewById(R.id.dailyList);
        srValue = findViewById(R.id.srValue); srSub = findViewById(R.id.srSub);
        ssValue = findViewById(R.id.ssValue); ssSub = findViewById(R.id.ssSub);
        dayLenValue = findViewById(R.id.dayLenValue); dayLenSub = findViewById(R.id.dayLenSub);
        uvMaxValue = findViewById(R.id.uvMaxValue); uvMaxSub = findViewById(R.id.uvMaxSub);
        airRow = findViewById(R.id.airRow); tomRow = findViewById(R.id.tomRow);
        airTitle = findViewById(R.id.airTitle); airValue = findViewById(R.id.airValue); airNote = findViewById(R.id.airNote);
        tomTitle = findViewById(R.id.tomTitle); tomValue = findViewById(R.id.tomValue); tomNote = findViewById(R.id.tomNote);
        onTodaySub = findViewById(R.id.onTodaySub); avgValue = findViewById(R.id.avgValue);
        recLowValue = findViewById(R.id.recLowValue); recLowYear = findViewById(R.id.recLowYear);
        recHighValue = findViewById(R.id.recHighValue); recHighYear = findViewById(R.id.recHighYear);
        onTodayCmp = findViewById(R.id.onTodayCmp); onTodayNote = findViewById(R.id.onTodayNote);
        seaTitle = findViewById(R.id.seaTitle); seaSub = findViewById(R.id.seaSub);
        waveValue = findViewById(R.id.waveValue); waveSub = findViewById(R.id.waveSub);
        wdirValue = findViewById(R.id.wdirValue); wdirSub = findViewById(R.id.wdirSub);
        sstValue = findViewById(R.id.sstValue); sstSub = findViewById(R.id.sstSub);
        tideValue = findViewById(R.id.tideValue); tideSub = findViewById(R.id.tideSub);
        nextTide = findViewById(R.id.nextTide); seaUnavailable = findViewById(R.id.seaUnavailable);
        seaNote = findViewById(R.id.seaNote); seaBlock = findViewById(R.id.seaBlock);
        updateCard = findViewById(R.id.updateCard);
        updateTitle = findViewById(R.id.updateTitle);
        updateNotes = findViewById(R.id.updateNotes);
        updateButton = findViewById(R.id.updateButton);
        updateButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { downloadUpdate(); }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu m) {
        getMenuInflater().inflate(R.menu.main_menu, m);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) { refresh(); return true; }
        if (id == R.id.action_cities) { startActivity(new Intent(this, CitiesActivity.class)); return true; }
        if (id == R.id.action_settings) { startActivity(new Intent(this, SettingsActivity.class)); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        City cur = Store.current(this);
        if (snap == null || !snap.city.key().equals(cur.key())) {
            snap = Store.loadSnapshot(this);
            render();
            refresh();
        } else {
            render();
        }
    }

    void refresh() {
        if (loading) return;
        loading = true;
        final City city = Store.current(this);
        new Thread(new Runnable() {
            public void run() {
                String err = null;
                Snapshot s = null;
                try {
                    SeaCatalog.SeaDef sea = SeaCatalog.resolve(MainActivity.this, city);
                    s = Api.load(MainActivity.this, city, sea, false);
                    Store.saveSnapshot(MainActivity.this, s);
                    final Snapshot fs = s;
                    ui.post(new Runnable() { public void run() { snap = fs; render(); } });
                    try {
                        Snapshot.Climate cl = Climate.get(MainActivity.this, city, Climate.mmdd(city));
                        s.climate = cl;
                        Store.saveSnapshot(MainActivity.this, s);
                        final Snapshot.Climate fcl = cl;
                        ui.post(new Runnable() {
                            public void run() {
                                if (snap != null && snap.city.key().equals(fs.city.key())) { snap.climate = fcl; render(); }
                            }
                        });
                    } catch (Exception ignored) {}
                    Alerts.notifyAll(MainActivity.this, s);
                } catch (Exception e) {
                    err = e.getMessage() == null ? "مشكلة في الاتصال" : e.getMessage();
                }
                final String fe = err;
                ui.post(new Runnable() {
                    public void run() {
                        loading = false;
                        if (fe != null) {
                            updated.setText("مش قادر أجيب بيانات جديدة — بيعرض آخر تحديث");
                        }
                        Widgets.updateAll(MainActivity.this);
                    }
                });
            }
        }).start();
    }

    void render() {
        City cur = Store.current(this);
        cityName.setText(cur.name);
        citySub.setText(cur.sub());
        if (snap == null) {
            temp.setText("--°");
            cond.setText("بجيب الجو...");
            return;
        }
        int u = Store.units(this);
        Snapshot.Current c = snap.cur;

        if (c != null) {
            temp.setText(Fmt.temp(c.t, u));
            cond.setText(Fmt.cond(c.code));
            feels.setText("الإحساس " + Fmt.temp(c.f, u));
            icon.set(c.code, c.day == 1, cPrimary(), cSurface(), cVariant());
            updated.setText("محدّث " + Fmt.hhmm(c.time));
            if (!snap.days.isEmpty()) {
                Snapshot.Day d = snap.days.get(0);
                hilow.setText("العظمى " + Fmt.temp(d.hi, u) + " · الصغرى " + Fmt.temp(d.lo, u));
            }
            windValue.setText(Fmt.windUnit(c.w, u) + " · " + Fmt.windDir(c.wd));
            windSub.setText("هبّات " + Fmt.windUnit(c.g, u));
            humValue.setText(c.h + "%");
            humSub.setText(humidityNote(c.h));
            pressValue.setText(Double.isNaN(c.p) ? "--" : Math.round(c.p) + " hPa");
            pressSub.setText("ضغط جوي");
            cloudValue.setText(c.cloud + "%");
            cloudSub.setText("تغطية السما");
            dewValue.setText(Double.isNaN(c.dew) ? "--" : Fmt.temp(c.dew, u));
            dewSub.setText("الرطوبة اللي بتتكثف");
            rainValue.setText(Double.isNaN(c.pr) ? "--" : Fmt.one(c.pr) + " مم");
            rainSub.setText(c.pr > 0 ? "بتمطر" : "مفيش مطر");
        }
        if (!snap.hours.isEmpty()) {
            Snapshot.Hour h0 = snap.hours.get(0);
            visValue.setText(Fmt.vis(h0.vis));
            visSub.setText("أفق واضح");
            uvValue.setText(Fmt.uv(h0.uv));
            uvSub.setText("الآن");
        }
        renderAlerts();
        renderHourly(u);
        renderDaily(u);
        renderSun(u);
        renderExpected(u);
        renderOnToday(u);
        renderSea();
        footer.setText("البيانات من Open-Meteo: توقعات الطقس، جودة الهوا، البحر، وتاريخ ERA5 من 1940.\nسماء 1.0");
    }

    String humidityNote(int h) {
        if (h < 30) return "هوا ناشف";
        if (h < 60) return "مريح";
        if (h < 80) return "رطب";
        return "رطب جدًا";
    }

    void renderAlerts() {
        List<Alerts.A> list = Alerts.evaluate(snap);
        if (list.isEmpty()) { alertCard.setVisibility(View.GONE); return; }
        Alerts.A a = list.get(0);
        alertCard.setVisibility(View.VISIBLE);
        alertTitle.setText(a.title);
        alertBody.setText(a.body);
    }

    void renderHourly(int u) {
        hourlyRow.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        int i = 0;
        for (Snapshot.Hour h : snap.hours) {
            if (i++ >= 24) break;
            View v = inf.inflate(R.layout.item_hour, hourlyRow, false);
            ((TextView) v.findViewById(R.id.hTime)).setText(i == 1 ? "دلوقتي" : Fmt.hhmm(h.time));
            ((WeatherIconView) v.findViewById(R.id.hIcon)).set(h.code, isDayAt(h.time), cPrimary(), cSurface(), cVariant());
            ((TextView) v.findViewById(R.id.hTemp)).setText(Fmt.temp(h.t, u));
            TextView pop = v.findViewById(R.id.hPop);
            pop.setText((!Double.isNaN(h.pop) && h.pop >= 10) ? Math.round(h.pop) + "%" : "");
            hourlyRow.addView(v);
        }
    }

    boolean isDayAt(String iso) {
        try {
            int h = Integer.parseInt(iso.substring(11, 13));
            return h >= 6 && h < 18;
        } catch (Exception e) { return true; }
    }

    void renderDaily(int u) {
        dailyList.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        int i = 0;
        for (Snapshot.Day d : snap.days) {
            View v = inf.inflate(R.layout.item_day, dailyList, false);
            TextView name = v.findViewById(R.id.dName);
            name.setText(Fmt.dayLabel(d.date, i));
            if (i == 0) name.setTextColor(cSurface()); else name.setTextColor(cVariant());
            ((WeatherIconView) v.findViewById(R.id.dIcon)).set(d.code, true, cPrimary(), cSurface(), cVariant());
            TextView pop = v.findViewById(R.id.dPop);
            pop.setText((!Double.isNaN(d.pop) && d.pop >= 10) ? Math.round(d.pop) + "%" : "");
            ((TextView) v.findViewById(R.id.dTemps)).setText("\u202A" + Fmt.temp(d.hi, u) + "  /  " + Fmt.temp(d.lo, u) + "\u202C");
            dailyList.addView(v);
            i++;
        }
    }

    void renderSun(int u) {
        if (snap.days.isEmpty()) return;
        Snapshot.Day d = snap.days.get(0);
        srValue.setText(Fmt.hhmm(d.sr)); srSub.setText("الفجر");
        ssValue.setText(Fmt.hhmm(d.ss)); ssSub.setText("المغرب");
        dayLenValue.setText(dayLength(d.sr, d.ss)); dayLenSub.setText("ساعات النور");
        uvMaxValue.setText(Fmt.uv(d.uv)); uvMaxSub.setText("أعلى اليوم");
    }

    String dayLength(String sr, String ss) {
        try {
            int h1 = Integer.parseInt(sr.substring(11, 13)), m1 = Integer.parseInt(sr.substring(14, 16));
            int h2 = Integer.parseInt(ss.substring(11, 13)), m2 = Integer.parseInt(ss.substring(14, 16));
            int mins = (h2 * 60 + m2) - (h1 * 60 + m1);
            if (mins < 0) mins += 24 * 60;
            return (mins / 60) + " س " + (mins % 60) + " د";
        } catch (Exception e) { return "--"; }
    }

    void renderExpected(int u) {
        if (snap.air != null && !Double.isNaN(snap.air.pm25)) {
            airRow.setVisibility(View.VISIBLE);
            airValue.setText("PM2.5 " + Fmt.num(snap.air.pm25) + " µg/m³ · " + Fmt.aqiCat(snap.air.pm25));
            airNote.setText(airWindow(snap.air));
        } else {
            airRow.setVisibility(View.GONE);
        }
        if (snap.days.size() >= 2) {
            tomRow.setVisibility(View.VISIBLE);
            Snapshot.Day today = snap.days.get(0), tom = snap.days.get(1);
            String word = tom.hi < today.hi - 0.5 ? "غدًا أبرد" : (tom.hi > today.hi + 0.5 ? "غدًا أدفأ" : "غدًا زي النهاردة");
            tomTitle.setText(word);
            tomValue.setText("العظمى " + Fmt.temp(tom.hi, u) + " بدلًا من " + Fmt.temp(today.hi, u));
            double diff = Math.abs(tom.hi - today.hi);
            tomNote.setText(diff >= 0.5 ? "بفارق " + Fmt.num(diff) + "°" : "");
        } else {
            tomRow.setVisibility(View.GONE);
        }
    }

    String airWindow(Snapshot.Air air) {
        double cur = Double.isNaN(air.pm25) ? (air.pm.isEmpty() ? Double.NaN : air.pm.get(0)) : air.pm25;
        if (Double.isNaN(cur)) return "";
        if (cur < 25) return "الهوا نضيف نسبيًا دلوقتي";
        double th = Math.max(25, Math.min(cur * 0.8, 75));
        int end = -1;
        for (int i = 0; i < air.pm.size(); i++) {
            double v = air.pm.get(i);
            if (Double.isNaN(v)) continue;
            if (v < th) { end = i; break; }
        }
        if (end < 0) return "بيفضل عالي لحد آخر التوقعات";
        if (end <= 6) return "بيخف خلال " + end + " ساعات";
        String t = end < air.t.size() ? Fmt.hhmm(air.t.get(end)) : "";
        return "بيفضل عالي لحد حوالي " + t;
    }

    void renderOnToday(int u) {
        Snapshot.Climate cl = snap.climate;
        if (cl == null || !cl.ok) {
            onTodaySub.setText("مفيش بيانات مناخية للمدينة دي دلوقتي");
            avgValue.setText("--"); recLowValue.setText("--"); recHighValue.setText("--");
            recLowYear.setText(""); recHighYear.setText(""); onTodayCmp.setText(""); onTodayNote.setText("");
            return;
        }
        onTodaySub.setText(Fmt.dateNice("2026-" + cl.mmdd) + " · متوسط 1991–2020");
        avgValue.setText("\u202A" + Fmt.temp(cl.avgHi, u) + " / " + Fmt.temp(cl.avgLo, u) + "\u202C");
        recLowValue.setText(Fmt.temp(cl.recLo, u));
        recLowYear.setText(String.valueOf(cl.recLoYear));
        recHighValue.setText(Fmt.temp(cl.recHi, u));
        recHighYear.setText(String.valueOf(cl.recHiYear));
        if (!snap.days.isEmpty() && !Double.isNaN(cl.avgHi)) {
            double diff = snap.days.get(0).hi - cl.avgHi;
            onTodayCmp.setText("العظمى المتوقعة " + Fmt.temp(snap.days.get(0).hi, u) + " "
                    + (diff >= 0 ? "أعلى" : "أقل") + " من المتوسط بمقدار " + Fmt.num(Math.abs(diff)) + "°");
        }
        onTodayNote.setText("تقدير ERA5 لإعادة التحليل من سنة 1940، مش قياس محطة محلية");
    }

    void renderSea() {
        Snapshot.Sea sea = snap.sea;
        if (sea == null) {
            seaTitle.setText("البحر");
            seaSub.setText("مفيش بيانات بحرية متاحة دلوقتي");
            seaBlock.setVisibility(View.GONE);
            seaUnavailable.setVisibility(View.GONE);
            seaNote.setText("");
            return;
        }
        seaTitle.setText("البحر — " + sea.name);
        boolean auto = Store.seaMode(this) == 0;
        String sub = sea.label + (auto ? " · تلقائي، أقرب بحر لمدينتك" : " · مختار يدويًا");
        if (sea.distKm > 0) sub += " (" + Math.round(sea.distKm) + " كم)";
        seaSub.setText(sub);

        if (!sea.ok) {
            seaBlock.setVisibility(View.GONE);
            seaUnavailable.setVisibility(View.VISIBLE);
            seaUnavailable.setText("المصدر مش راجع بيانات موج للبحر ده دلوقتي — مش هعرض أرقام تخمين. جرّب تختار بحر تاني من الإعدادات.");
            seaNote.setText("");
            return;
        }
        seaBlock.setVisibility(View.VISIBLE);
        seaUnavailable.setVisibility(View.GONE);
        waveValue.setText(Fmt.one(sea.wave) + " م · " + Fmt.wave(sea.wave));
        waveSub.setText(Double.isNaN(sea.period) ? "ارتفاع الموج" : "الدورة " + Fmt.one(sea.period) + " ث");
        wdirValue.setText(Fmt.windDir(sea.wdir) + " (" + Math.round(sea.wdir) + "°)");
        wdirSub.setText("جاي من الناحية دي");
        sstValue.setText(Double.isNaN(sea.sst) ? "--" : Fmt.one(sea.sst) + "°");
        sstSub.setText("درجة سطح البحر");
        tideValue.setText(sea.trend > 0 ? "المد" : (sea.trend < 0 ? "الجزر" : "ثابت"));
        tideSub.setText(Double.isNaN(sea.tideNow) ? "منسوب البحر" : "منسوب دلوقتي " + Fmt.one(sea.tideNow) + " م");
        if (!sea.nextTime.isEmpty()) {
            String kind = "high".equals(sea.nextKind) ? "أعلى مد" : "أقل جزر";
            nextTide.setText("الجاي: " + kind + " " + Fmt.one(sea.nextH) + " م الساعة " + Fmt.hhmm(sea.nextTime));
        } else {
            nextTide.setText("");
        }
        seaNote.setText((sea.distKm > 300 ? "أقرب بحر لمدينتك بعيد، والأرقام دي للبحر المختار مش لمكانك.\n" : "")
                + "بيانات الموج والمد من Open-Meteo للبحر المختار، مش من موقعك بالظبط.");
    }

    void checkForUpdate() {
        new Thread(new Runnable() {
            public void run() {
                final Update.Info info = Update.check();
                if (info == null || info.versionCode <= BuildConfig.VERSION_CODE) return;
                ui.post(new Runnable() {
                    public void run() {
                        pendingUpdate = info;
                        updateCard.setVisibility(View.VISIBLE);
                        updateTitle.setText("فيه نسخة " + (info.versionName.isEmpty() ? "جديدة" : info.versionName));
                        String notes = info.notes == null ? "" : info.notes.trim();
                        updateNotes.setText(notes.length() > 0 ? notes : "اضغط عشان تنزّلها وتثبتها.");
                    }
                });
            }
        }).start();
    }

    void downloadUpdate() {
        if (pendingUpdate == null || !updateButton.isEnabled()) return;
        updateButton.setEnabled(false);
        updateButton.setText("بينزّل...");
        new Thread(new Runnable() {
            public void run() {
                try {
                    final File apk = Update.download(MainActivity.this, pendingUpdate);
                    ui.post(new Runnable() { public void run() { handOff(apk); } });
                } catch (Update.HashMismatch hm) {
                    ui.post(new Runnable() {
                        public void run() {
                            updateButton.setEnabled(true);
                            updateButton.setText("نزّل وثبّت");
                            updateNotes.setText("الملف اللي نزل مش مطابق للبصمة اللي في الإصدار، فاتمسح. مش هثبّت حاجة مش متأكد منها.");
                        }
                    });
                } catch (Exception e) {
                    ui.post(new Runnable() {
                        public void run() {
                            updateButton.setEnabled(true);
                            updateButton.setText("نزّل وثبّت");
                            updateNotes.setText("النزول مش نافع دلوقتي، جرّب تاني بعد شوية.");
                        }
                    });
                }
            }
        }).start();
    }

    void handOff(File apk) {
        updateButton.setEnabled(true);
        updateButton.setText("نزّل وثبّت");
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", apk);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "مفيش مثبّت على الجهاز", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "مش قادر أفتح المثبّت", Toast.LENGTH_LONG).show();
        }
    }

    void askNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && Store.alertsOn(this)) {
            try { requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 11); } catch (Exception ignored) {}
        }
    }
}
