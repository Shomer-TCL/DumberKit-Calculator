package org.fossify.math.helpers

import org.fossify.math.dpad.OkKey
import org.fossify.math.dpad.OkPress

/** Step navigation is separate from the dialog's native Save and Cancel clicks. */
internal class ColorPickerStepInput<T : Any> {
    private val press = OkPress<T>()

    fun down(key: OkKey, target: T, repeatCount: Int, canceled: Boolean) {
        if (canceled) {
            cancel()
        } else if (repeatCount == 0) {
            press.start(key, target)
        }
    }

    fun release(key: OkKey, target: T, canceled: Boolean): Boolean = press.release(key, target, canceled)

    fun cancel() = press.cancel()
}
