package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;

/**
 * Runs the updater against the real published release. Proves the body is parsed the way the
 * release agent writes it, and that the downloaded APK matches the SHA-256 it advertises.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class UpdateLiveTest {

    @Test
    public void readsTheRealReleaseAndVerifiesTheDownload() throws Exception {
        Update.Info info = Update.check();
        assertNotNull("no release parsed from GitHub", info);
        assertTrue("versionCode must parse to a real number", info.versionCode > 0);
        assertTrue("versionName must come from the tag", info.versionName.length() > 0);
        assertTrue("sha256 must be 64 hex chars", info.sha256.matches("[0-9a-f]{64}"));
        assertTrue(info.apkUrl.endsWith(".apk"));

        File apk = Update.download(ApplicationProvider.getApplicationContext(), info);
        assertTrue("downloaded file missing", apk.exists());
        assertTrue(apk.length() > 1000000);
        assertEquals(info.sha256, Update.sha256Hex(apk));
        apk.delete();
    }
}
