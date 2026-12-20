package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenAwakeTest {
    @Test fun changingTheSettingReconcilesTheForegroundWindowImmediately() {
        val flags = mutableListOf<Boolean>()
        val policy = ScreenAwake { flags += it }
        policy.resume(false)
        policy.changed(true)
        policy.changed(false)
        assertEquals(listOf(false, true, false), flags)
    }

    @Test fun pausingAlwaysClearsTheFlagAndResumeReadsTheCurrentSetting() {
        val flags = mutableListOf<Boolean>()
        val policy = ScreenAwake { flags += it }
        policy.resume(true)
        policy.pause()
        policy.changed(true)
        assertEquals(listOf(true, false), flags)
        policy.resume(false)
        policy.pause()
        policy.resume(true)
        assertEquals(listOf(true, false, false, false, true), flags)
    }
}
