package com.sam.samaa;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import exportkit.BundleZip;
import exportkit.Counts;
import exportkit.SettingsBundle;

public class ExportActivity extends AppCompatActivity {

    static final int CREATE_ZIP = 4242;
    static final int OPEN_ZIP = 4243;
    final Handler ui = new Handler(Looper.getMainLooper());
    TextView result;

    @Override
    protected void onCreate(Bundle b) {
        int id = Store.themeId(this);
        setTheme(id == 1 ? R.style.Theme_Samaa_Green : id == 2 ? R.style.Theme_Samaa_Yellow : R.style.Theme_Samaa_Blue);
        int mode = Store.mode(this);
        AppCompatDelegate.setDefaultNightMode(mode == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                : mode == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        super.onCreate(b);
        setContentView(R.layout.activity_export);
        MaterialToolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        result = findViewById(R.id.exportResult);
        findViewById(R.id.exportButton).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickDestination(); }
        });
        findViewById(R.id.importButton).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickSource(); }
        });
    }

    void pickDestination() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/zip");
        i.putExtra(Intent.EXTRA_TITLE, "samaa-" + Export.versionName(this) + "-export.zip");
        try {
            startActivityForResult(i, CREATE_ZIP);
        } catch (Exception e) {
            result.setText("مفيش تطبيق على الجهاز يختار مكان الحفظ.");
        }
    }

    void pickSource() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/octet-stream"});
        try {
            startActivityForResult(i, OPEN_ZIP);
        } catch (Exception e) {
            result.setText("مفيش تطبيق على الجهاز يفتح الملفات.");
        }
    }

    void importFrom(final Uri source) {
        result.setText("بيقرا الملف...");
        new Thread(new Runnable() {
            public void run() {
                final String message = doImport(source);
                ui.post(new Runnable() { public void run() { result.setText(message); } });
            }
        }).start();
    }

    String doImport(Uri source) {
        File tmp = new File(getCacheDir(), "import.zip");
        try {
            InputStream in = getContentResolver().openInputStream(source);
            if (in == null) return "مش قادر أفتح الملف.";
            OutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close();
            in.close();

            Map<String, byte[]> entries = BundleZip.read(tmp);
            byte[] settingsBytes = entries.get("settings.json");
            if (settingsBytes == null) return "الملف ده مش ملف سماء.";

            Map<String, Object> apply = new HashMap<>();
            Counts counts;
            try {
                counts = SettingsBundle.read(new String(settingsBytes, "UTF-8"), getPackageName(), apply, Export.policy());
            } catch (IllegalArgumentException notOurs) {
                return "الملف ده مش ملف سماء، أو معمول بنسخة أحدث من التطبيق.";
            }

            android.content.SharedPreferences.Editor ed = Store.p(this).edit();
            for (Map.Entry<String, Object> e : apply.entrySet()) {
                Object v = e.getValue();
                if (v instanceof Boolean) ed.putBoolean(e.getKey(), (Boolean) v);
                else if (v instanceof Integer) ed.putInt(e.getKey(), (Integer) v);
                else if (v instanceof Long) ed.putLong(e.getKey(), (Long) v);
                else if (v instanceof String) ed.putString(e.getKey(), (String) v);
            }
            ed.apply();

            int cities = 0;
            byte[] citiesBytes = entries.get("data/cities.json");
            if (citiesBytes != null) cities = restoreCities(new String(citiesBytes, "UTF-8"));

            StringBuilder sb = new StringBuilder();
            sb.append("تم: ").append(counts.applied).append(" إعداد، ").append(cities).append(" مدينة.");
            if (counts.refused() > 0) {
                sb.append("\nاتجاهل ").append(counts.refused()).append(" حقل مش بيتنقل");
                sb.append(" (").append(counts.refusedBlocked).append(" محجوب، ")
                  .append(counts.refusedUnknown).append(" مش معروف، ")
                  .append(counts.refusedValue).append(" قيم مش بتنفع).");
            }
            return sb.toString();
        } catch (Exception e) {
            return "الملف مش مقروء أو مش ملف سماء.";
        } finally {
            tmp.delete();
        }
    }

    int restoreCities(String json) {
        try {
            JSONArray a = new JSONArray(json);
            List<City> list = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                City c = City.fromJson(o);
                if (c.name == null || c.name.isEmpty()) continue;
                if (Double.isNaN(c.lat) || Double.isNaN(c.lon)) continue;
                list.add(c);
            }
            if (list.isEmpty()) return 0;
            Store.saveCities(this, list);
            if (Store.currentIdx(this) >= list.size()) Store.setCurrentIdx(this, 0);
            return list.size();
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == OPEN_ZIP) {
            if (res == Activity.RESULT_OK && data != null && data.getData() != null) importFrom(data.getData());
            return;
        }
        if (req != CREATE_ZIP) return;
        if (res != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Uri target = data.getData();
        result.setText("بيجهّز الملف...");
        new Thread(new Runnable() {
            public void run() {
                final Counts counts = new Counts();
                String message;
                try {
                    File tmp = new File(getCacheDir(), "export.zip");
                    Export.build(ExportActivity.this, tmp, counts);
                    copy(tmp, target);
                    tmp.delete();
                    message = "تم. الملف غير مشفّر. احفظه في مكان آمن.\nاتجاهل " + counts.refused() + " حقل مش بيتنقل.";
                } catch (Exception e) {
                    message = "التصدير مش نافع دلوقتي. جرّب تاني.";
                }
                final String m = message;
                ui.post(new Runnable() { public void run() { result.setText(m); } });
            }
        }).start();
    }

    void copy(File from, Uri to) throws Exception {
        InputStream in = new FileInputStream(from);
        OutputStream out = getContentResolver().openOutputStream(to);
        if (out == null) throw new Exception("no output stream");
        byte[] buf = new byte[65536];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush();
        out.close();
        in.close();
    }
}
