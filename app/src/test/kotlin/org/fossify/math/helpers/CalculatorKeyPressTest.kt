package org.fossify.math.helpers

import org.fossify.math.helpers.CalculatorKeyPress.Result
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorKeyPressTest {
    @Test fun shortTapOnlyOnRelease() {
        val key = CalculatorKeyPress()
        assertEquals(Result.NONE, key.accept(true, false, 0, false))
        assertEquals(Result.TAP, key.accept(false, true, 0, false))
        assertEquals(Result.NONE, key.accept(false, true, 0, false))
    }

    @Test fun holdIgnoresFurtherRepeatsAndRelease() {
        val key = CalculatorKeyPress()
        assertEquals(Result.NONE, key.accept(true, false, 0, false))
        assertEquals(Result.HOLD, key.accept(true, false, 1, false))
        assertEquals(Result.NONE, key.accept(true, false, 2, false))
        assertEquals(Result.NONE, key.accept(false, true, 0, false))
        assertEquals(Result.NONE, key.accept(true, false, 0, false))
        assertEquals(Result.TAP, key.accept(false, true, 0, false))
    }

    @Test fun orphanedRepeatAndCanceledReleaseDoNothing() {
        val key = CalculatorKeyPress()
        assertEquals(Result.NONE, key.accept(true, false, 1, false))
        key.accept(true, false, 0, false)
        assertEquals(Result.NONE, key.accept(false, true, 0, true))
        assertEquals(Result.NONE, key.accept(false, true, 0, false))
    }

    @Test fun historyTraversesNewestToOldestAndThenRestoresDraft() {
        assertNull(historyTarget(0, -1, -1))
        assertNull(historyTarget(3, -1, 1))
        assertEquals(2, historyTarget(3, -1, -1))
        assertEquals(1, historyTarget(3, 2, -1))
        assertNull(historyTarget(3, 0, -1))
        assertEquals(2, historyTarget(3, 1, 1))
        assertEquals(-1, historyTarget(3, 2, 1))
    }

    @Test fun localDecimalAndGroupingPreserveTypedDigits() {
        assertEquals("1 234,50", ExpressionDisplay.formatNumber("1234.50", ",", " "))
        assertEquals("1,234.50", ExpressionDisplay.formatNumber("1234.50", ".", ","))
        assertEquals("0,", ExpressionDisplay.formatNumber("0.", ",", "."))
        val input = CalculatorInput("1234.50+0.001")
        assertEquals("1234.50+0.001" to "1234.501", input.evaluate())
    }
}
