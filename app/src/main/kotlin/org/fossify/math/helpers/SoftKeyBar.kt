package org.fossify.math.helpers

import androidx.annotation.StringRes
import androidx.core.graphics.ColorUtils
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.math.databinding.ViewSoftKeysBinding

private const val BAR_TINT = 0.12f

/** The labels over the left soft key, the centre key and the right soft key; 0 leaves one empty. */
internal fun ViewSoftKeysBinding.setLabels(@StringRes left: Int, @StringRes center: Int, @StringRes right: Int) {
    listOf(softKeyLeft to left, softKeyCenter to center, softKeyRight to right).forEach { (view, label) ->
        view.text = if (label == 0) "" else root.context.getString(label)
    }
}

/** The bar in the app's own colours, a little apart from the screen above it. */
internal fun ViewSoftKeysBinding.updateColors() {
    val text = root.context.getProperTextColor()
    root.setBackgroundColor(ColorUtils.blendARGB(root.context.getProperBackgroundColor(), text, BAR_TINT))
    listOf(softKeyLeft, softKeyCenter, softKeyRight).forEach { it.setTextColor(text) }
}
