package org.fossify.math.dpad

import android.view.KeyEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EqualsPressTest {
    private val press = EqualsPress()
    private val key = OkKey(KeyEvent.KEYCODE_DPAD_CENTER, 1, 10)

    @Test fun unmatchedReleaseAfterNavigationNeverEvaluates() {
        assertFalse(press.accept(key, false, true, 0, false))
        press.accept(key, true, false, 0, false)
        press.cancel()
        assertFalse(press.accept(key, false, true, 0, false))
    }

    @Test fun aDifferentKeyDeviceOrDownTimeCannotClaimTheActivePress() {
        press.accept(key, true, false, 0, false)
        for (other in listOf(key.copy(code = KeyEvent.KEYCODE_CALL), key.copy(deviceId = 2), key.copy(downTime = 9))) {
            assertFalse(press.accept(other, false, true, 0, false))
        }
        assertTrue(press.accept(key, false, true, 0, false))
    }

    @Test fun holdEvaluatesOnlyOnceOnItsRelease() {
        assertFalse(press.accept(key, true, false, 0, false))
        assertFalse(press.accept(key, true, false, 1, false))
        assertFalse(press.accept(key, true, false, 4, false))
        assertTrue(press.accept(key, false, true, 0, false))
        assertFalse(press.accept(key, false, true, 0, false))
    }

    @Test fun canceledDownOrCanceledUpCannotBeReplayed() {
        press.accept(key, true, false, 0, true)
        assertFalse(press.accept(key, false, true, 0, false))
        press.accept(key, true, false, 0, false)
        assertFalse(press.accept(key, false, true, 0, true))
        assertFalse(press.accept(key, false, true, 0, false))
    }

    @Test fun allExistingEqualsShortcutsRemainAvailable() {
        val codes = listOf(
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_CALL, KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_NUMPAD_EQUALS
        )
        assertTrue(codes.all(::isEqualsShortcut))
        assertFalse(isEqualsShortcut(KeyEvent.KEYCODE_POUND))
    }
}
