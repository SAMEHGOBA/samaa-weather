package com.sam.samaa;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

public class GaugeWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        Widgets.updateAll(c);
        Widgets.refreshAsync(c);
    }
    @Override public void onEnabled(Context c) { Widgets.refreshAsync(c); }
}
