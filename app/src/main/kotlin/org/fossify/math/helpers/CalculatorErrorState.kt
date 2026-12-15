package org.fossify.math.helpers

import org.fossify.math.helpers.ExpressionEvaluator.Reason

/** Keeps feedback tied to the exact editor state that produced it. */
internal data class CalculatorErrorState(val reason: Reason, val expression: String, val wasResult: Boolean) {
    fun matches(input: CalculatorInput): Boolean =
        input.expression == expression && input.isResult == wasResult

    companion object {
        fun record(reason: Reason, input: CalculatorInput): CalculatorErrorState =
            CalculatorErrorState(reason, input.expression, input.isResult)

        fun restore(reasonName: String?, expression: String?, wasResult: Boolean?, current: CalculatorInput): CalculatorErrorState? {
            val reason = Reason.entries.firstOrNull { it.name == reasonName } ?: return null
            if (expression == null || wasResult == null) return null
            return CalculatorErrorState(reason, expression, wasResult).takeIf { it.matches(current) }
        }
    }
}
