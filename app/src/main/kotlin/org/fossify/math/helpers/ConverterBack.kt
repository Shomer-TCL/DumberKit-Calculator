package org.fossify.math.helpers

/** Back may exit only at the original empty-input marker, not on a focused converted value. */
internal fun converterBackMayExit(
    input: String,
    focusIsInput: Boolean,
    output: String,
    displayZero: String
): Boolean = input == "0" && (focusIsInput || output == displayZero)
