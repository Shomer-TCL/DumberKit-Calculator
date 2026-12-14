package org.fossify.math.helpers

import java.math.BigDecimal
import org.fossify.math.helpers.ExpressionEvaluator.EvaluationException
import org.fossify.math.helpers.ExpressionEvaluator.Reason
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class ExpressionNestingTest {
    @Test fun ordinaryGroupsAndFlatTermsRemainValid() {
        assertEquals(BigDecimal("3"), ExpressionEvaluator.evaluate("(".repeat(24) + "1+2" + ")".repeat(24)))
        assertEquals(0, BigDecimal("180").compareTo(ExpressionEvaluator.evaluate(List(180) { "1" }.joinToString("+"))))
    }

    @Test fun excessGroupAndPrefixDepthUsesTheNormalInvalidExpressionPath() {
        for (expression in listOf("(".repeat(64) + "1" + ")".repeat(64), "√".repeat(64) + "1")) {
            try {
                ExpressionEvaluator.evaluate(expression)
                fail("Expression nesting beyond the budget should be rejected")
            } catch (e: EvaluationException) {
                assertEquals(Reason.INVALID, e.reason)
            }
        }
        assertEquals(BigDecimal("3"), ExpressionEvaluator.evaluate("1+2"))
    }

    @Test fun powerChainSharesTheSameDepthBudget() {
        try {
            ExpressionEvaluator.evaluate(List(65) { "1" }.joinToString("^"))
            fail("Expression nesting beyond the budget should be rejected")
        } catch (e: EvaluationException) {
            assertEquals(Reason.INVALID, e.reason)
        }
    }
}
