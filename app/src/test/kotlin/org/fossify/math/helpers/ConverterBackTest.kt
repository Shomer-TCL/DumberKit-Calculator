package org.fossify.math.helpers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConverterBackTest {
    @Test fun aNonzeroFocusedOutputDoesNotExitEvenIfTheTypedRowIsZero() {
        assertFalse(converterBackMayExit("0", false, "32", "0"))
        assertFalse(converterBackMayExit("0", false, "273,15", "0"))
    }

    @Test fun aGenuinelyEmptyFocusedValueKeepsTheExistingExit() {
        assertTrue(converterBackMayExit("0", true, "32", "0"))
        assertTrue(converterBackMayExit("0", false, "0", "0"))
        assertTrue(converterBackMayExit("0", false, "٠", "٠"))
    }

    @Test fun typedOrIncompleteInputAlwaysKeepsBackInEditing() {
        for (typed in listOf("0.", "−", "−0", "32", "0.0")) {
            assertFalse(converterBackMayExit(typed, true, "0", "0"))
            assertFalse(converterBackMayExit(typed, false, "0", "0"))
        }
    }
}
