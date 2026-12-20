package org.fossify.math.helpers

/** Only complete plain zero markers are empty; an in-progress token is not. */
internal fun isConverterZeroMarker(input: String, displayZero: String): Boolean =
    input == "0" || input == displayZero

/** Back may exit only at the empty-input marker, not on a focused nonzero converted value. */
internal fun converterBackMayExit(
    input: String,
    focusIsInput: Boolean,
    output: String,
    displayZero: String
): Boolean = isConverterZeroMarker(input, displayZero) && (focusIsInput || output == displayZero)
