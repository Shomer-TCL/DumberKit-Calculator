package org.fossify.math.helpers

import org.fossify.math.helpers.ExpressionEvaluator.Reason
import org.junit.Assert.*
import org.junit.Test

class CalculatorErrorStateTest {
    @Test fun appliesTheOriginalReasonToTheSameRestoredExpression() {
        val input = CalculatorInput("8÷0")
        val original = CalculatorErrorState.record(Reason.DIVISION_BY_ZERO, input)
        val restored = CalculatorErrorState.restore(original.reason.name, original.expression, original.wasResult, CalculatorInput("8÷0"))
        assertEquals(original, restored)
    }

    @Test fun oldOrMalformedStateDoesNotInventAnError() {
        val current = CalculatorInput("8÷0")
        assertNull(CalculatorErrorState.restore(null, null, null, current))
        assertNull(CalculatorErrorState.restore("UNKNOWN", "8÷0", false, current))
        assertNull(CalculatorErrorState.restore(Reason.DIVISION_BY_ZERO.name, "8÷0", null, current))
    }

    @Test fun aChangedDraftOrEvaluatedMarkerCannotInheritTheError() {
        val reason = Reason.INVALID.name
        assertNull(CalculatorErrorState.restore(reason, "8÷0", false, CalculatorInput("8")))
        assertNull(CalculatorErrorState.restore(reason, "42", false, CalculatorInput("42", evaluated = true)))
    }

    @Test fun aRealEditInvalidatesAnAlreadyRecordedError() {
        val current = CalculatorInput("8÷0")
        val original = CalculatorErrorState.record(Reason.DIVISION_BY_ZERO, current)
        current.backspace()
        assertFalse(original.matches(current))
    }
}
