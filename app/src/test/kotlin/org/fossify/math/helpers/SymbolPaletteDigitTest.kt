package org.fossify.math.helpers

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SymbolPaletteDigitTest {
    @Test fun everyNumericKeypadDigitSelectsTheSameTileAsThePhoneKey() {
        for (digit in 0..9) {
            assertEquals(digit, symbolPaletteDigit(KeyEvent.KEYCODE_0 + digit))
            assertEquals(digit, symbolPaletteDigit(KeyEvent.KEYCODE_NUMPAD_0 + digit))
        }
    }

    @Test fun cursorAndConfirmationKeysStayOutsideDigitShortcuts() {
        assertNull(symbolPaletteDigit(KeyEvent.KEYCODE_DPAD_CENTER))
        assertNull(symbolPaletteDigit(KeyEvent.KEYCODE_NUMPAD_ENTER))
        assertNull(symbolPaletteDigit(KeyEvent.KEYCODE_NUMPAD_ADD))
    }
}
