package org.fossify.math.helpers

/** Invalid persisted keys leave a converter on its already initialized defaults. */
internal fun <T : Any> storedConverterUnits(encoded: String?, units: List<T>, key: (T) -> String): Pair<T, T>? {
    val keys = encoded?.split(',', limit = 3) ?: return null
    if (keys.size != 2 || keys.any { it.isEmpty() } || keys[0] == keys[1]) return null
    val top = units.firstOrNull { key(it) == keys[0] } ?: return null
    val bottom = units.firstOrNull { key(it) == keys[1] } ?: return null
    return top to bottom
}

internal data class SavedConverterInput<T>(val top: T, val bottom: T, val value: String, val inputTop: Boolean)

/** The input value is meaningful only together with the two saved units. */
internal fun <T : Any> savedConverterInput(
    units: List<T>,
    topIndex: Int,
    bottomIndex: Int,
    value: String?,
    inputTop: Boolean
): SavedConverterInput<T>? {
    if (value == null || topIndex == bottomIndex) return null
    val top = units.getOrNull(topIndex) ?: return null
    val bottom = units.getOrNull(bottomIndex) ?: return null
    return SavedConverterInput(top, bottom, value, inputTop)
}
