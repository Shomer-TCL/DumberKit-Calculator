package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorInputTest {
    /** Types like the keypad: digits, u d l r the arrows, '*' decimal point, '#' ±, '=' OK, '<' Back. */
    private fun type(keys: String, input: CalculatorInput = CalculatorInput()): CalculatorInput {
        keys.forEach {
            when (it) {
                in '0'..'9' -> input.digit(it - '0')
                'u' -> input.arrowOperator(ExpressionEvaluator.PLUS)
                'd' -> input.arrowOperator(ExpressionEvaluator.MINUS)
                'r' -> input.arrowOperator(ExpressionEvaluator.TIMES)
                'l' -> input.arrowOperator(ExpressionEvaluator.DIVIDE)
                '*' -> input.decimalPoint()
                '#' -> input.toggleSign()
                '=' -> input.evaluate()
                '<' -> input.backspace()
            }
        }
        return input
    }

    @Test
    fun arrowsTypeOperators() {
        assertEquals("5+", type("5u").expression)
        assertEquals("5−", type("5d").expression)
        assertEquals("5×", type("5r").expression)
        assertEquals("5÷", type("5l").expression)
        assertEquals("5×3", type("5r3").expression)
    }

    @Test
    fun anotherArrowReplacesTheOperator() {
        assertEquals("5−", type("5ud").expression)
        assertEquals("5÷", type("5rl").expression)
        assertEquals("5+", type("5du").expression)
        assertEquals("5+", type("5*u").expression)
        // also one with a sign after it
        assertEquals("5÷", type("5r#l").expression)
        assertEquals("5−", type("5r#d").expression)
    }

    @Test
    fun negativeAtStart() {
        assertEquals("−", type("d").expression)
        assertEquals("−", type("dd").expression)
        assertEquals("", type("du").expression)
        assertEquals("", type("r").expression)
        assertEquals("−5+2", type("d5u2").expression)
        assertEquals("−3", type("d5u2=").expression)
        val parentheses = CalculatorInput().apply { openParenthesis() }
        assertEquals("(−2", type("d2", parentheses).expression)
    }

    @Test
    fun poundTurnsTheSign() {
        assertEquals("−5", type("5#").expression)
        assertEquals("5", type("5##").expression)
        assertEquals("6×−2", type("6r2#").expression)
        assertEquals("−12", type("6r2#=").expression)
        assertEquals("−5", type("2u3=#").expression)
    }

    @Test
    fun decimals() {
        assertEquals("0.5", type("*5").expression)
        assertEquals("1.25", type("1*2*5").expression)
        assertEquals("3+0.5", type("3u*5").expression)
        assertEquals("0.3", type("0*1u0*2=").expression)
        assertEquals("7", type("007").expression)
    }

    @Test
    fun resultContinues() {
        val input = type("2u3=")
        assertEquals("5", input.expression)
        assertTrue(input.isResult)
        assertEquals("5+", type("u", input).expression)
        assertEquals("9", type("9", type("2u3=")).expression)
    }

    @Test
    fun orderOfOperations() {
        assertEquals("11", type("10d2u3=").expression)
        assertEquals("14", type("2u3r4=").expression)
    }

    @Test
    fun backspace() {
        assertEquals("12", type("123<").expression)
        assertEquals("", type("2u3=<").expression)
        assertFalse(CalculatorInput().backspace())
    }

    @Test
    fun moreFunctions() {
        val percent = type("50u10").apply { percent() }
        assertEquals("55", type("=", percent).expression)

        val sign = type("5r").apply { toggleSign() }
        assertEquals("5×−", sign.expression)
        assertEquals("-15", type("3=", sign).expression.replace('−', '-'))

        val root = CalculatorInput().apply { root() }
        assertEquals("3", type("9=", root).expression)

        val rootOfResult = type("4u5=").apply { root() }
        assertEquals("3", type("=", rootOfResult).expression)

        val parentheses = CalculatorInput().apply { openParenthesis() }
        type("2u3", parentheses)
        assertTrue(parentheses.closeParenthesis())
        parentheses.arrowOperator(ExpressionEvaluator.TIMES)
        assertEquals("20", type("4=", parentheses).expression)
    }

    @Test
    fun historyFormula() {
        assertEquals("12+4" to "16", type("12u4*").evaluate())
        val parentheses = CalculatorInput().apply { openParenthesis() }
        assertEquals("(2+3)" to "5", type("2u3", parentheses).evaluate())
    }

    @Test
    fun bigResults() {
        assertEquals("1E+20", type("10000000000r10000000000=").expression)
        assertEquals("2E+20", type("10000000000r10000000000r2=").expression)
        assertEquals("0.3333333333333", type("1l3=").expression.take(15))
    }

    @Test
    fun preview() {
        assertEquals(null, type("5").preview())
        assertEquals("8", type("5u3").preview()?.toPlainString())
        assertEquals(null, type("5u").preview())
    }
}
