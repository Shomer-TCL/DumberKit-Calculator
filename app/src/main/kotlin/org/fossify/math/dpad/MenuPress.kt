package org.fossify.math.dpad

import android.view.KeyEvent

/** A side-key menu opens on release only if its press began on this surface. */
internal class MenuPress {
    private val press = OkPress<Unit>()

    fun accept(key: OkKey, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean {
        if (down && repeat == 0) press.start(key, if (canceled) null else Unit)
        return up && press.release(key, Unit, canceled)
    }

    fun cancel() = press.cancel()
}

internal fun isMenuShortcut(code: Int): Boolean = code == KeyEvent.KEYCODE_MENU || code == KeyEvent.KEYCODE_SOFT_LEFT
