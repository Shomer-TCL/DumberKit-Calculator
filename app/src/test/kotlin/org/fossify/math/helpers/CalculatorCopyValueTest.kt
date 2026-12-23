package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorCopyValueTest {
    @Test fun startingMinusIsNotACopyableResult() {
        val input = CalculatorInput()
        input.arrowOperator(ExpressionEvaluator.MINUS)
        assertNull(input.valueForCopy())
        input.digit(7)
        assertEquals("−7", input.valueForCopy())
    }

    @Test fun copyKeepsCompleteValueButRejectsInvalidArithmetic() {
        assertEquals("7.20", CalculatorInput("7.20").valueForCopy())
        assertEquals("3", CalculatorInput("1+2").valueForCopy())
        assertEquals("9", CalculatorInput("9", evaluated = true).valueForCopy())
        assertNull(CalculatorInput("1÷0").valueForCopy())
    }
}
