package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;

public class UpdateHashTest {

    static final String GOOD = "2b9da423164e75caacf7462430e46c74e6e5a5593a39e02d9b2d32fe04d8a2a3";

    @Test public void readsTheBareHashLine() {
        assertEquals(GOOD, Update.parseSha256("versionCode: 3\nSHA-256: " + GOOD + "\n\n## 1.1"));
        assertEquals(GOOD, Update.parseSha256("sha256:" + GOOD));
        assertEquals(GOOD, Update.parseSha256("  SHA-256:   " + GOOD.toUpperCase() + "  "));
    }

    @Test public void missingHashIsNull() {
        assertNull(Update.parseSha256("versionCode: 3\n## 1.1\n- no hash here"));
        assertNull(Update.parseSha256(""));
        assertNull(Update.parseSha256(null));
    }

    @Test public void malformedHashIsNull() {
        assertNull(Update.parseSha256("SHA-256: " + GOOD + " extra"));
        assertNull(Update.parseSha256("SHA-256: 2b9da423"));
        assertNull(Update.parseSha256("SHA-256: zzzzda423164e75caacf7462430e46c74e6e5a5593a39e02d9b2d32fe04d8a2a3"));
        assertNull(Update.parseSha256("SHA-256:"));
    }

    @Test public void duplicateHashes() {
        assertEquals(GOOD, Update.parseSha256("SHA-256: " + GOOD + "\nSHA-256: " + GOOD));
        assertNull(Update.parseSha256("SHA-256: " + GOOD + "\nSHA-256: " + GOOD.replace('2', '3')));
    }

    @Test public void hashesTheFileItWasGiven() throws Exception {
        File f = File.createTempFile("samaa", ".bin");
        FileOutputStream o = new FileOutputStream(f);
        o.write("hello".getBytes("UTF-8"));
        o.close();
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", Update.sha256Hex(f));
        f.delete();
    }

    @Test public void matchingFileIsKept() throws Exception {
        File f = File.createTempFile("samaa", ".bin");
        FileOutputStream o = new FileOutputStream(f);
        o.write("hello".getBytes("UTF-8"));
        o.close();
        File kept = Update.verifyOrDelete(f, "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824");
        assertTrue(kept.exists());
        kept.delete();
    }

    @Test public void mismatchedFileIsDeleted() throws Exception {
        File f = File.createTempFile("samaa", ".bin");
        FileOutputStream o = new FileOutputStream(f);
        o.write("hello".getBytes("UTF-8"));
        o.close();
        try {
            Update.verifyOrDelete(f, GOOD);
            fail("expected HashMismatch");
        } catch (Update.HashMismatch expected) {
            assertFalse("the file must be gone", f.exists());
        }
    }

    @Test public void missingExpectedHashRefusesAndDeletes() throws Exception {
        File f = File.createTempFile("samaa", ".bin");
        FileOutputStream o = new FileOutputStream(f);
        o.write("hello".getBytes("UTF-8"));
        o.close();
        try {
            Update.verifyOrDelete(f, null);
            fail("expected HashMismatch");
        } catch (Update.HashMismatch expected) {
            assertFalse(f.exists());
        }
    }
}
