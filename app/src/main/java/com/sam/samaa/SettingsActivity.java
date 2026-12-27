package com.sam.samaa;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        int id = Store.themeId(this);
        setTheme(id == 1 ? R.style.Theme_Samaa_Green : id == 2 ? R.style.Theme_Samaa_Yellow : R.style.Theme_Samaa_Blue);
        int mode = Store.mode(this);
        AppCompatDelegate.setDefaultNightMode(mode == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                : mode == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        MaterialToolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });

        MaterialButtonToggleGroup modeGroup = findViewById(R.id.modeGroup);
        modeGroup.check(mode == 1 ? R.id.modeLight : mode == 2 ? R.id.modeDark : R.id.modeSystem);
        modeGroup.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            public void onButtonChecked(MaterialButtonToggleGroup g, int checkedId, boolean isChecked) {
                if (!isChecked) return;
                Store.setMode(SettingsActivity.this, checkedId == R.id.modeLight ? 1 : checkedId == R.id.modeDark ? 2 : 0);
                recreate();
            }
        });

        MaterialButtonToggleGroup colorGroup = findViewById(R.id.colorGroup);
        colorGroup.check(id == 1 ? R.id.colorGreen : id == 2 ? R.id.colorYellow : R.id.colorBlue);
        colorGroup.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            public void onButtonChecked(MaterialButtonToggleGroup g, int checkedId, boolean isChecked) {
                if (!isChecked) return;
                Store.setThemeId(SettingsActivity.this, checkedId == R.id.colorGreen ? 1 : checkedId == R.id.colorYellow ? 2 : 0);
                recreate();
            }
        });

        MaterialButtonToggleGroup unitGroup = findViewById(R.id.unitGroup);
        unitGroup.check(Store.units(this) == 1 ? R.id.unitF : R.id.unitC);
        unitGroup.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            public void onButtonChecked(MaterialButtonToggleGroup g, int checkedId, boolean isChecked) {
                if (!isChecked) return;
                Store.setUnits(SettingsActivity.this, checkedId == R.id.unitF ? 1 : 0);
            }
        });

        MaterialButtonToggleGroup seaGroup = findViewById(R.id.seaGroup);
        seaGroup.check(Store.seaMode(this) == 1 ? R.id.seaManual : R.id.seaAuto);
        seaGroup.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            public void onButtonChecked(MaterialButtonToggleGroup g, int checkedId, boolean isChecked) {
                if (!isChecked) return;
                Store.setSeaMode(SettingsActivity.this, checkedId == R.id.seaManual ? 1 : 0);
                renderSeas();
            }
        });

        MaterialSwitch sw = findViewById(R.id.alertsSwitch);
        sw.setChecked(Store.alertsOn(this));
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton b, boolean v) {
                Store.setAlertsOn(SettingsActivity.this, v);
                if (v && Build.VERSION.SDK_INT >= 33) {
                    try { requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 12); } catch (Exception ignored) {}
                }
            }
        });

        findViewById(R.id.testSound).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Alerts.post(SettingsActivity.this, new Alerts.A("test", "ده تنبيه تجريبي", "لو سمعت الصوت يبقى التنبيهات شغالة."));
                Toast.makeText(SettingsActivity.this, "اتبعت تنبيه تجريبي", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.widgetRain).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pin(RainWidgetProvider.class); }
        });
        findViewById(R.id.widgetWind).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pin(WindWidgetProvider.class); }
        });
        findViewById(R.id.widgetGauge).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pin(GaugeWidgetProvider.class); }
        });

        findViewById(R.id.exportRow).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new android.content.Intent(SettingsActivity.this, ExportActivity.class));
            }
        });

        buildWidgetItemSwitches();

        renderSeas();
    }

    void buildWidgetItemSwitches() {
        android.widget.LinearLayout box = findViewById(R.id.widgetItemsBox);
        String[][] defs = {
                {"date", "التاريخ"},
                {"clock", "الساعة"},
                {"condition", "حالة الجو"},
                {"hilow", "العظمى والصغرى"},
                {"feels", "الإحساس"},
                {"wind", "الرياح"},
                {"sun", "الشروق والغروب"},
                {"humidity", "الرطوبة"},
                {"pressure", "الضغط"},
                {"rain", "احتمال المطر"},
                {"uv", "الأشعة فوق البنفسجية"},
                {"air", "جودة الهوا"},
                {"sea", "البحر"},
                {"strip", "توقعات خمسة أيام"}
        };
        for (String[] def : defs) {
            final String key = def[0];
            MaterialSwitch sw = new MaterialSwitch(this);
            sw.setText(def[1]);
            sw.setTextSize(14);
            sw.setChecked(Store.widgetItems(this).contains(key));
            sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                    java.util.Set<String> items = Store.widgetItems(SettingsActivity.this);
                    if (checked) items.add(key); else items.remove(key);
                    Store.setWidgetItems(SettingsActivity.this, items);
                    Widgets.updateAll(SettingsActivity.this);
                }
            });
            box.addView(sw);
        }
    }

    void renderSeas() {
        LinearLayout list = findViewById(R.id.seaList);
        list.removeAllViews();
        boolean manual = Store.seaMode(this) == 1;
        for (final SeaCatalog.SeaDef sd : SeaCatalog.ALL) {
            boolean sel = manual && Store.seaId(this).equals(sd.id);
            MaterialButton btn = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            btn.setText(sd.name + " — " + sd.label);
            btn.setAllCaps(false);
            if (sel) btn.setStrokeColor(android.content.res.ColorStateList.valueOf(
                    com.google.android.material.color.MaterialColors.getColor(btn, com.google.android.material.R.attr.colorPrimary)));
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Store.setSeaMode(SettingsActivity.this, 1);
                    Store.setSeaId(SettingsActivity.this, sd.id);
                    ((MaterialButtonToggleGroup) findViewById(R.id.seaGroup)).check(R.id.seaManual);
                    renderSeas();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (6 * getResources().getDisplayMetrics().density);
            list.addView(btn, lp);
        }
        list.setVisibility(manual ? View.VISIBLE : View.GONE);
    }

    void pin(Class<?> provider) {
        AppWidgetManager awm = AppWidgetManager.getInstance(this);
        if (Build.VERSION.SDK_INT >= 26 && awm.isRequestPinAppWidgetSupported()) {
            awm.requestPinAppWidget(new ComponentName(this, provider), null, null);
        } else {
            Toast.makeText(this, "اضغط مطول على الشاشة الرئيسية واختار «ودجات»", Toast.LENGTH_LONG).show();
        }
    }
}
