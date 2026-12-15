package org.fossify.math.dpad

import android.view.KeyEvent

/** The equals shortcut commits once, on the release of its own physical press. */
internal class EqualsPress {
    private val press = OkPress<Unit>()

    fun accept(key: OkKey, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean {
        if (down && repeat == 0) press.start(key, if (canceled) null else Unit)
        return up && press.release(key, Unit, canceled)
    }

    fun cancel() = press.cancel()
}

internal fun isEqualsShortcut(code: Int): Boolean = when (code) {
    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_CALL, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
    KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_NUMPAD_EQUALS -> true
    else -> false
}
