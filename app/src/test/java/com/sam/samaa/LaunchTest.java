package com.sam.samaa;

import static org.junit.Assert.assertNotNull;

import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class LaunchTest {

    @Test
    public void mainActivityLaunches() {
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
            s.onActivity(a -> {
                assertNotNull(a.findViewById(R.id.temp));
                assertNotNull(a.findViewById(R.id.hourlyRow));
                assertNotNull(a.findViewById(R.id.seaTitle));
            });
        }
    }

    @Test
    public void settingsActivityLaunches() {
        try (ActivityScenario<SettingsActivity> s = ActivityScenario.launch(SettingsActivity.class)) {
            s.onActivity(a -> assertNotNull(a.findViewById(R.id.alertsSwitch)));
        }
    }

    @Test
    public void citiesActivityLaunches() {
        try (ActivityScenario<CitiesActivity> s = ActivityScenario.launch(CitiesActivity.class)) {
            s.onActivity(a -> assertNotNull(a.findViewById(R.id.cityList)));
        }
    }
}
