package com.sam.samaa;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.List;

public class CitiesActivity extends AppCompatActivity {

    LinearLayout results, cityList;
    TextInputEditText input;
    TextView status;
    final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        int id = Store.themeId(this);
        setTheme(id == 1 ? R.style.Theme_Samaa_Green : id == 2 ? R.style.Theme_Samaa_Yellow : R.style.Theme_Samaa_Blue);
        int mode = Store.mode(this);
        AppCompatDelegate.setDefaultNightMode(mode == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                : mode == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        super.onCreate(b);
        setContentView(R.layout.activity_cities);
        MaterialToolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        results = findViewById(R.id.results);
        cityList = findViewById(R.id.cityList);
        status = findViewById(R.id.status);
        input = findViewById(R.id.searchInput);

        findViewById(R.id.searchBtn).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doSearch(); }
        });
        findViewById(R.id.myLocation).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { useMyLocation(); }
        });
        renderList();
    }

    void renderList() {
        cityList.removeAllViews();
        List<City> cities = Store.cities(this);
        int cur = Store.currentIdx(this);
        LayoutInflater inf = LayoutInflater.from(this);
        for (int i = 0; i < cities.size(); i++) {
            final City c = cities.get(i);
            final int idx = i;
            View v = inf.inflate(R.layout.item_city, cityList, false);
            TextView name = v.findViewById(R.id.cName);
            name.setText(c.name + (i == cur ? "  ·  الحالية" : ""));
            ((TextView) v.findViewById(R.id.cSub)).setText(c.sub());
            MaterialButton del = v.findViewById(R.id.cDelete);
            if (cities.size() <= 1) del.setVisibility(View.GONE);
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    List<City> cs = Store.cities(CitiesActivity.this);
                    cs.remove(idx);
                    Store.saveCities(CitiesActivity.this, cs);
                    if (Store.currentIdx(CitiesActivity.this) >= cs.size()) Store.setCurrentIdx(CitiesActivity.this, 0);
                    renderList();
                }
            });
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    Store.setCurrentIdx(CitiesActivity.this, idx);
                    finish();
                }
            });
            cityList.addView(v);
        }
    }

    void doSearch() {
        final String q = input.getText() == null ? "" : input.getText().toString().trim();
        if (q.length() < 2) { status.setText("اكتب حرفين على الأقل"); return; }
        status.setText("بيدور...");
        results.removeAllViews();
        new Thread(new Runnable() {
            public void run() {
                try {
                    final List<City> found = Api.geocode(q);
                    ui.post(new Runnable() { public void run() { showResults(found); } });
                } catch (Exception e) {
                    ui.post(new Runnable() { public void run() { status.setText("البحث مش شغال دلوقتي، جرّب تاني"); } });
                }
            }
        }).start();
    }

    void showResults(List<City> found) {
        results.removeAllViews();
        if (found.isEmpty()) { status.setText("مفيش نتايج"); return; }
        status.setText("اختار مدينة");
        LayoutInflater inf = LayoutInflater.from(this);
        for (final City c : found) {
            View v = inf.inflate(R.layout.item_city, results, false);
            ((TextView) v.findViewById(R.id.cName)).setText(c.name);
            ((TextView) v.findViewById(R.id.cSub)).setText(c.sub() + (c.country.length() > 0 ? " · " + c.country : ""));
            v.findViewById(R.id.cDelete).setVisibility(View.GONE);
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) { addCity(c); }
            });
            results.addView(v);
        }
    }

    void addCity(City c) {
        List<City> cs = Store.cities(this);
        for (City x : cs) {
            if (x.key().equals(c.key())) {
                Store.setCurrentIdx(this, cs.indexOf(x));
                finish();
                return;
            }
        }
        cs.add(c);
        Store.saveCities(this, cs);
        Store.setCurrentIdx(this, cs.size() - 1);
        finish();
    }

    void useMyLocation() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, 21);
            status.setText("وافق على صلاحية الموقع وبعدين دوس تاني");
            return;
        }
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        Location best = null;
        try {
            for (String pr : new String[]{LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER}) {
                Location l = lm.getLastKnownLocation(pr);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Exception ignored) {}
        if (best == null) { status.setText("مش لاقي موقعك دلوقتي — اكتب اسم المدينة"); return; }
        final double lat = best.getLatitude(), lon = best.getLongitude();
        status.setText("بجيب اسم المكان...");
        new Thread(new Runnable() {
            public void run() {
                String name = "موقعي";
                String sub = "إحداثيات " + Api.q(lat) + " / " + Api.q(lon);
                try {
                    JSONObject o = new JSONObject(Api.get("https://api.bigdatacloud.net/data/reverse-geocode-client?latitude="
                            + Api.q(lat) + "&longitude=" + Api.q(lon) + "&localityLanguage=ar"));
                    String city = o.optString("city", "");
                    String loc = o.optString("locality", "");
                    if (city.length() > 0) name = city;
                    else if (loc.length() > 0) name = loc;
                    sub = o.optString("countryName", sub);
                } catch (Exception ignored) {}
                final City c = new City(name, sub, "", lat, lon, "Africa/Cairo");
                ui.post(new Runnable() { public void run() { addCity(c); } });
            }
        }).start();
    }
}
