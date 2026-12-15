package org.fossify.math.helpers

import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class ConverterZeroMarkerTest {
    private inline fun inFormat(tag: String, check: (NumberFormatHelper) -> Unit) {
        val original = Locale.getDefault(Locale.Category.FORMAT)
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag(tag))
            check(NumberFormatHelper())
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, original)
        }
    }

    @Test fun aDecimalEntryDeletedToLocalZeroCanStillExit() {
        for (tag in listOf("en-US", "ar-EG", "fa-IR")) inFormat(tag) { formatter ->
            val zero = formatter.deleteLastInputCharacter("0" + formatter.decimalSeparator)
            assertEquals(formatter.displayZero, zero)
            assertTrue(converterBackMayExit(zero, true, "32", formatter.displayZero))
            assertFalse(converterBackMayExit(zero, false, "32", formatter.displayZero))
            assertTrue(converterBackMayExit(zero, false, formatter.displayZero, formatter.displayZero))
        }
    }

    @Test fun digitsAndSignTreatLocalAndAsciiZeroAsAnEmptyMarker() {
        inFormat("ar-EG") { formatter ->
            for (input in listOf("0", formatter.displayZero)) {
                assertEquals(input, formatter.appendInputDigit(input, 0))
                assertEquals("7", formatter.removeGroupingSeparator(formatter.appendInputDigit(input, 7))
                    .map { it.digitToIntOrNull()?.digitToChar() ?: it }.joinToString(""))
                assertEquals("-", formatter.toggleInputSign(input))
            }
        }
    }

    @Test fun fractionalAndSignedZeroAreStillEditable() {
        inFormat("ar-EG") { formatter ->
            val zero = formatter.displayZero
            for (input in listOf(
                zero + formatter.decimalSeparator,
                zero + formatter.decimalSeparator + zero,
                "-" + zero
            )) {
                assertFalse(formatter.isZeroMarker(input))
                assertFalse(converterBackMayExit(input, true, zero, zero))
            }
        }
    }

    @Test fun togglingALoneSignRestoresTheClearMarkerAndBackBehavior() {
        for (tag in listOf("en-US", "ar-EG", "fa-IR")) inFormat(tag) { formatter ->
            val zero = formatter.displayZero
            val loneSign = formatter.toggleInputSign(zero)
            assertEquals("-", loneSign)
            assertFalse(converterBackMayExit(loneSign, true, "32", zero))

            val restored = formatter.toggleInputSign(loneSign)
            assertEquals("0", restored)
            assertTrue(formatter.isZeroMarker(restored))
            assertTrue(converterBackMayExit(restored, true, "32", zero))
            assertFalse(converterBackMayExit(restored, false, "32", zero))
        }
    }

    @Test fun reversingASignPreservesTypedDecimalPrecision() {
        for (tag in listOf("en-US", "ar-EG")) inFormat(tag) { formatter ->
            val value = "0" + formatter.decimalSeparator + "050"
            val negative = formatter.toggleInputSign(value)
            assertEquals("-" + value, negative)
            assertEquals(value, formatter.toggleInputSign(negative))
            assertFalse(formatter.isZeroMarker(value))
        }
    }
}
