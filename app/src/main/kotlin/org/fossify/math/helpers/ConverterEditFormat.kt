package org.fossify.math.helpers

/** Saves editable text without parsing or rounding partial signs, decimals or trailing zeroes. */
internal class ConverterEditFormat(
    private val decimal: String,
    private val grouping: String,
    private val negativePrefix: String,
    zeroDigit: Char
) {
    val fingerprint = listOf(decimal, grouping, negativePrefix, zeroDigit.toString()).joinToString("\u001f")

    fun portable(display: String): String {
        val signNormalized = if (negativePrefix.isNotEmpty() && display.startsWith(negativePrefix)) {
            "-" + display.removePrefix(negativePrefix)
        } else {
            display
        }
        val ungrouped = if (grouping.isEmpty()) signNormalized else signNormalized.replace(grouping, "")
        return ungrouped.replace(decimal, ".").map { ch ->
            ch.digitToIntOrNull()?.digitToChar() ?: ch
        }.joinToString("")
    }

    fun restore(display: String, portable: String?, originalFingerprint: String?): String =
        if (portable == null || originalFingerprint == null || originalFingerprint == fingerprint) {
            display
        } else {
            portable.replace(".", decimal)
        }
}
