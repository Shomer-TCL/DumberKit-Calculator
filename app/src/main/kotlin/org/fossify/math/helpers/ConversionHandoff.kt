package org.fossify.math.helpers

/** A restored calculator keeps its current work; only fresh delivery can replace it. */
internal fun conversionHandoff(restoring: Boolean, value: () -> String?): CalculatorInput? {
    if (restoring) return null
    val incoming = value()?.takeIf { it.isNotEmpty() } ?: return null
    return CalculatorInput(incoming, evaluated = true)
}
