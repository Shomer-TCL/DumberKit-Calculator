package org.fossify.math.dpad

import android.view.KeyEvent

/** A converter confirmation belongs to the row that received its press. */
internal class ConverterKeyPresses<T : Any> {
    enum class BackAction { NONE, TAP, HOLD }

    private val back = OkPress<Unit>()
    private val choice = OkPress<T>()

    fun cancel() {
        back.cancel()
        choice.cancel()
    }

    fun firstKeyDown(keyCode: Int) {
        if (keyCode != KeyEvent.KEYCODE_BACK) back.cancel()
        if (!isOk(keyCode)) choice.cancel()
    }

    fun back(key: OkKey, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): BackAction = when {
        down && repeat == 0 -> {
            back.start(key, Unit.takeUnless { canceled })
            BackAction.NONE
        }
        down && !canceled && back.repeat(key, Unit) -> BackAction.HOLD
        up && back.release(key, Unit, canceled) -> BackAction.TAP
        else -> BackAction.NONE
    }

    fun choose(key: OkKey, row: T?, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean {
        if (down && repeat == 0) choice.start(key, row.takeUnless { canceled })
        return up && choice.release(key, row, canceled)
    }
}

internal fun isConverterDecimal(code: Int): Boolean = when (code) {
    KeyEvent.KEYCODE_POUND, KeyEvent.KEYCODE_PERIOD, KeyEvent.KEYCODE_COMMA,
    KeyEvent.KEYCODE_NUMPAD_DOT, KeyEvent.KEYCODE_NUMPAD_COMMA -> true
    else -> false
}
