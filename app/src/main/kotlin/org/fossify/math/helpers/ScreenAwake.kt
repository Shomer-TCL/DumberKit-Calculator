package org.fossify.math.helpers

import android.view.Window
import android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON

/** Reconcile the app's own window flag with its foreground and setting. */
internal class ScreenAwake(private val apply: (Boolean) -> Unit) {
    private var foreground = false

    fun resume(enabled: Boolean) {
        foreground = true
        apply(enabled)
    }

    fun changed(enabled: Boolean) {
        if (foreground) apply(enabled)
    }

    fun pause() {
        foreground = false
        apply(false)
    }
}

internal fun Window.setCalculatorKeepScreenOn(enabled: Boolean) {
    setFlags(if (enabled) FLAG_KEEP_SCREEN_ON else 0, FLAG_KEEP_SCREEN_ON)
}
