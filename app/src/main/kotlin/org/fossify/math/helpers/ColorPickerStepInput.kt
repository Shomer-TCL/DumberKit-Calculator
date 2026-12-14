package org.fossify.math.helpers

/** The hue/shade picker must keep its current step when Android cancels a keypad release. */
internal fun commitColorPickerStep(released: Boolean, canceled: Boolean): Boolean =
    released && !canceled
