package org.fossify.math.helpers

import android.view.KeyEvent

/** Both Android digit key ranges map to the same ten positions in the symbol palette. */
internal fun symbolPaletteDigit(keyCode: Int): Int? = when (keyCode) {
    in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> keyCode - KeyEvent.KEYCODE_0
    in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> keyCode - KeyEvent.KEYCODE_NUMPAD_0
    else -> null
}
