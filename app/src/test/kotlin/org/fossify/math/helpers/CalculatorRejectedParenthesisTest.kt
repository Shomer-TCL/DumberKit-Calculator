package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorRejectedParenthesisTest {
    @Test fun rejectedCloseDoesNotAppendNextDigitToAResult() {
        val input = CalculatorInput("12", evaluated = true)
        assertFalse(input.closeParenthesis())
        assertTrue(input.isResult)
        input.digit(3)
        assertEquals("3", input.expression)
    }

    @Test fun rejectedCloseDoesNotTurnBackIntoSingleCharacterDeletion() {
        val input = CalculatorInput("12", evaluated = true)
        assertFalse(input.closeParenthesis())
        assertTrue(input.backspace())
        assertTrue(input.isEmpty)
    }

    @Test fun validCloseStillClosesAnOpenGroup() {
        val input = CalculatorInput("(2+3")
        assertTrue(input.closeParenthesis())
        assertEquals("(2+3)", input.expression)
    }
}
