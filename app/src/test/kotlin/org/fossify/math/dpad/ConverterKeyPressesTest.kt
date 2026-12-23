package org.fossify.math.dpad

import android.view.KeyEvent
import org.fossify.math.dpad.ConverterKeyPresses.BackAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConverterKeyPressesTest {
    private val keys = ConverterKeyPresses<Any>()
    private val back = OkKey(KeyEvent.KEYCODE_BACK, 1, 10)
    private val ok = OkKey(KeyEvent.KEYCODE_DPAD_CENTER, 1, 20)
    private val row = Any()

    @Test fun backNeedsItsOwnDownAndShortPressOnlyActsOnce() {
        assertEquals(BackAction.NONE, keys.back(back, false, true, 0, false))
        assertEquals(BackAction.NONE, keys.back(back, true, false, 1, false))
        keys.back(back, true, false, 0, false)
        assertEquals(BackAction.NONE, keys.back(back.copy(deviceId = 2), false, true, 0, false))
        assertEquals(BackAction.TAP, keys.back(back, false, true, 0, false))
        assertEquals(BackAction.NONE, keys.back(back, false, true, 0, false))
    }

    @Test fun holdingBackClearsOnlyOnceAndDoesNotThenDelete() {
        keys.back(back, true, false, 0, false)
        assertEquals(BackAction.HOLD, keys.back(back, true, false, 1, false))
        assertEquals(BackAction.NONE, keys.back(back, true, false, 2, false))
        assertEquals(BackAction.NONE, keys.back(back, false, true, 0, false))
    }

    @Test fun canceledOrInterruptedBackCannotChangeInput() {
        keys.back(back, true, false, 0, false)
        assertEquals(BackAction.NONE, keys.back(back, false, true, 0, true))
        keys.back(back, true, false, 0, false)
        keys.firstKeyDown(KeyEvent.KEYCODE_DPAD_DOWN)
        assertEquals(BackAction.NONE, keys.back(back, false, true, 0, false))
    }

    @Test fun confirmNeedsTheSameRowAndCancellationDiscardsItsPress() {
        assertFalse(keys.choose(ok, row, false, true, 0, false))
        keys.choose(ok, row, true, false, 0, false)
        assertFalse(keys.choose(ok, Any(), false, true, 0, false))
        keys.choose(ok, row, true, false, 0, false)
        keys.cancel()
        assertFalse(keys.choose(ok, row, false, true, 0, false))
        keys.choose(ok, row, true, false, 0, false)
        assertFalse(keys.choose(ok.copy(code = KeyEvent.KEYCODE_ENTER), row, false, true, 0, false))
        assertTrue(keys.choose(ok, row, false, true, 0, false))
    }

    @Test fun eitherNumericKeypadDecimalKeyUsesTheSharedDecimalPath() {
        assertTrue(isConverterDecimal(KeyEvent.KEYCODE_NUMPAD_COMMA))
        assertTrue(isConverterDecimal(KeyEvent.KEYCODE_NUMPAD_DOT))
        assertTrue(isConverterDecimal(KeyEvent.KEYCODE_STAR))
        assertFalse(isConverterDecimal(KeyEvent.KEYCODE_POUND))
        assertTrue(isConverterDecimal(KeyEvent.KEYCODE_COMMA))
        assertFalse(isConverterDecimal(KeyEvent.KEYCODE_NUMPAD_ENTER))
    }
}
