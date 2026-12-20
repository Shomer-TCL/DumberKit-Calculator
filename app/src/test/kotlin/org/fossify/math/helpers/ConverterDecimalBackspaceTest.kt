package org.fossify.math.helpers

import java.text.DecimalFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterDecimalBackspaceTest {
    private val formatter = NumberFormatHelper()
    private val point = formatter.decimalSeparator

    @Test fun backspaceKeepsTypedFractionalZeroes() {
        assertEquals("1${point}00", formatter.deleteLastInputCharacter("1${point}002"))
        assertEquals("1${point}0", formatter.deleteLastInputCharacter("1${point}00"))
        assertEquals("1${point}", formatter.deleteLastInputCharacter("1${point}0"))
        assertEquals(DecimalFormat().format(1), formatter.deleteLastInputCharacter("1${point}"))
        assertEquals("-0${point}0", formatter.deleteLastInputCharacter("-0${point}01"))
    }

    @Test fun deletingLastDigitReturnsClearZero() {
        assertEquals("0", formatter.deleteLastInputCharacter("2"))
        assertEquals("0", formatter.deleteLastInputCharacter("-2"))
    }

    @Test fun droppingDigitDoesNotLeaveDanglingGroupingSeparator() {
        val group = formatter.groupingSeparator
        assertEquals(DecimalFormat().format(1000), formatter.deleteLastInputCharacter("10${group}000"))
        assertEquals(DecimalFormat().format(100), formatter.deleteLastInputCharacter("1${group}000"))
    }
}
