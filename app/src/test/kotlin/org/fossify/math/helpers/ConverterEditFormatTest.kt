package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterEditFormatTest {
    private val german = ConverterEditFormat(",", ".", "-", '0')
    private val english = ConverterEditFormat(".", ",", "-", '0')
    private val arabic = ConverterEditFormat("٫", "٬", "\u061c-", '٠')

    @Test fun decimalAndGroupingCannotTurnASavedFractionIntoAnInteger() {
        assertEquals("1.25", english.restore("1,25", german.portable("1,25"), german.fingerprint))
        assertEquals("1234.500", english.restore("1.234,500", german.portable("1.234,500"), german.fingerprint))
        assertEquals("1234,500", german.restore("1,234.500", english.portable("1,234.500"), english.fingerprint))
    }

    @Test fun sameLocalePreservesTheExactEditablePresentation() {
        val value = "1.234,500"
        assertEquals(value, german.restore(value, german.portable(value), german.fingerprint))
    }

    @Test fun incompleteDecimalAndNegativeSignSurviveWithoutParsing() {
        assertEquals("0.", english.restore("0,", german.portable("0,"), german.fingerprint))
        assertEquals("-", english.restore("-", german.portable("-"), german.fingerprint))
    }

    @Test fun localizedDigitsAndBidiMinusRestoreAsTheSameValue() {
        val value = "\u061c-١٬٢٣٤٫٥٠"
        assertEquals("-1234.50", english.restore(value, arabic.portable(value), arabic.fingerprint))
        assertEquals(value, arabic.restore(value, arabic.portable(value), arabic.fingerprint))
        assertEquals("-1234٫50", arabic.restore("-1,234.50", english.portable("-1,234.50"), english.fingerprint))
    }

    @Test fun olderBundlesWithoutAFormatOrTokenKeepTheirExistingFallback() {
        assertEquals("1,25", english.restore("1,25", null, null))
        assertEquals("1,25", english.restore("1,25", "1.25", null))
        assertEquals("1,25", english.restore("1,25", null, german.fingerprint))
    }
}
