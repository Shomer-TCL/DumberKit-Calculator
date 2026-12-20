package org.fossify.math.helpers

import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterLocalizedSignTest {
    @Test fun convertedNegativeCanBeReadBackAndSentToCalculator() = inLocales {
        val expected = BigDecimal("-123.45")
        val rendered = bigDecimalToString(expected)
        assertEquals(expected, removeGroupingSeparator(rendered).toBigDecimal())
    }

    @Test fun flipSignOnRenderedComputedRowRemovesTheExistingSign() = inLocales {
        val rendered = bigDecimalToString(BigDecimal("-12"))
        assertEquals(BigDecimal("12"), removeGroupingSeparator(toggleInputSign(rendered)).toBigDecimal())
        assertEquals(BigDecimal("-12"), removeGroupingSeparator(toggleInputSign("12")).toBigDecimal())
    }

    private fun inLocales(test: NumberFormatHelper.() -> Unit) {
        val original = Locale.getDefault(Locale.Category.FORMAT)
        try {
            for (tag in listOf("en-US", "sv-SE", "ar-EG")) {
                Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag(tag))
                NumberFormatHelper().test()
            }
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, original)
        }
    }
}
