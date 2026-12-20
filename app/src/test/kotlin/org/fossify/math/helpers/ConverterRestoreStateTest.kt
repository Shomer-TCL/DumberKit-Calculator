package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ConverterRestoreStateTest {
    private val units = listOf("celsius", "fahrenheit", "kelvin")

    @Test fun knownSavedPreferenceKeysPreserveRowOrder() {
        assertEquals("kelvin" to "celsius", storedConverterUnits("kelvin,celsius", units) { it })
    }

    @Test fun missingUnknownOrMisShapedPreferenceKeysKeepDefaults() {
        for (invalid in listOf(null, "", "celsius", "celsius,", ",kelvin", "old,celsius", "celsius,old", "celsius,kelvin,fahrenheit")) {
            assertNull(storedConverterUnits(invalid, units) { it })
        }
    }

    @Test fun duplicateStoredUnitsCannotBecomeTheSameUnit() {
        assertNull(storedConverterUnits("celsius,celsius", units) { it })
    }

    @Test fun missingOutOfRangeOrEqualSavedIndicesRejectTheWholeInput() {
        for ((top, bottom) in listOf(-1 to 0, 0 to -1, 9 to 1, 1 to 9, 1 to 1)) {
            assertNull(savedConverterInput(units, top, bottom, "41.5", inputTop = false))
        }
        assertNull(savedConverterInput(units, 0, 1, null, inputTop = true))
    }

    @Test fun aValidBottomInputRestoresItsOwnValueAndExactUnitPair() {
        val stored = checkNotNull(savedConverterInput(units, 2, 0, "41.5", inputTop = false))
        assertEquals("kelvin", stored.top)
        assertEquals("celsius", stored.bottom)
        assertEquals("41.5", stored.value)
        assertFalse(stored.inputTop)
    }

    @Test fun explicitlySavedEmptyInputIsStillValid() {
        assertEquals("", savedConverterInput(units, 0, 1, "", inputTop = true)?.value)
    }
}
