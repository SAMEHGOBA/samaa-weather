package com.sam.samaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class UpdateParseTest {

    @Test public void higherCodeParses() {
        assertEquals(Integer.valueOf(7), Update.parseVersionCode("سماء 1.1\nversionCode: 7\n- إصلاحات"));
    }

    @Test public void equalAndLowerStillParse() {
        assertEquals(Integer.valueOf(3), Update.parseVersionCode("versionCode: 3"));
        assertEquals(Integer.valueOf(1), Update.parseVersionCode("versionCode: 1"));
    }

    @Test public void missingLineIsNull() {
        assertNull(Update.parseVersionCode("سماء 1.2 — تحسينات\nنسخة جديدة"));
        assertNull(Update.parseVersionCode(""));
        assertNull(Update.parseVersionCode(null));
    }

    @Test public void trailingWordsAreNull() {
        assertNull(Update.parseVersionCode("versionCode: 7 beta"));
        assertNull(Update.parseVersionCode("versionCode: 7.1"));
    }

    @Test public void numberInProseIsNotAVersion() {
        assertNull(Update.parseVersionCode("النسخة الجديدة versionCode 9 فيها تحسينات"));
        assertNull(Update.parseVersionCode("- versionCode: 9"));
        assertNull(Update.parseVersionCode("versionCode:"));
    }

    @Test public void duplicateIdenticalIsAccepted() {
        assertEquals(Integer.valueOf(5), Update.parseVersionCode("versionCode: 5\nnotes\nversionCode: 5"));
    }

    @Test public void duplicateConflictingIsRefused() {
        assertNull(Update.parseVersionCode("versionCode: 5\nnotes\nversionCode: 6"));
    }

    @Test public void indentedLineIsStillRead() {
        assertEquals(Integer.valueOf(4), Update.parseVersionCode("  versionCode: 4  "));
    }
}
