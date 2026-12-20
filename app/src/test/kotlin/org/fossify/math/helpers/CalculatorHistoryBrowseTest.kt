package org.fossify.math.helpers

import org.junit.Assert.*
import org.junit.Test

class CalculatorHistoryBrowseTest {
    @Test fun recreationAndSeveralHistoryMovesPreserveOriginalDraft() {
        val browse = CalculatorHistoryBrowse()
        browse.select(90L, CalculatorInput("8×"))
        browse.select(70L, CalculatorInput("9+1"))
        val restored = CalculatorHistoryBrowse().apply { restore(browse.snapshot) }
        assertEquals(2, restored.positionIn(listOf(4L, 5L, 70L, 90L)))
        assertEquals("8×", restored.leave()?.expression)
        assertNull(restored.leave())
    }

    @Test fun previousResultRemainsAResultWhenRestored() {
        val browse = CalculatorHistoryBrowse()
        browse.select(2L, CalculatorInput("42", evaluated = true))
        val restored = CalculatorHistoryBrowse().apply { restore(browse.snapshot) }
        val input = checkNotNull(restored.leave())
        assertTrue(input.isResult)
        input.digit(7)
        assertEquals("7", input.expression)
    }

    @Test fun clearedOrRefreshedHistoryDoesNotPromoteTheRecalledFormula() {
        val browse = CalculatorHistoryBrowse()
        browse.select(3L, CalculatorInput("11−"))
        assertEquals(0, browse.positionIn(listOf(3L, 4L)))
        assertEquals(2, browse.positionIn(listOf(7L, 8L, 3L, 4L)))
        assertEquals(-1, browse.positionIn(listOf(7L, 8L)))
        assertEquals("11−", browse.leave()?.expression)
        assertNull(browse.positionIn(listOf(3L)))
    }

    @Test fun duplicateDecimalAndRejectedParenthesisKeepTheOriginalDraft() {
        val browse = CalculatorHistoryBrowse()
        val input = CalculatorInput("2.5")
        browse.select(4L, CalculatorInput("11−"))
        assertFalse(browse.applyEdit(input) { input.decimalPoint() })
        assertFalse(browse.applyEdit(input) { input.closeParenthesis() })
        assertEquals("2.5", input.expression)
        assertEquals(1, browse.positionIn(listOf(3L, 4L)))
        assertEquals("11−", browse.leave()?.expression)
    }

    @Test fun anAcceptedEditStillLeavesHistory() {
        val browse = CalculatorHistoryBrowse()
        val input = CalculatorInput("2.5")
        browse.select(4L, CalculatorInput("11−"))
        assertTrue(browse.applyEdit(input) { input.digit(6) })
        assertEquals("2.56", input.expression)
        assertNull(browse.leave())
    }

    @Test fun leavingResultModeCountsEvenIfTheTextIsIdentical() {
        val browse = CalculatorHistoryBrowse()
        val input = CalculatorInput("42", evaluated = true)
        browse.select(4L, CalculatorInput("11−"))
        assertTrue(browse.applyEdit(input) { input.load("42") })
        assertEquals("42", input.expression)
        assertFalse(input.isResult)
        assertNull(browse.leave())
    }

    @Test fun deliberateEditingClearsRecoveryEvenWhenTheOldEntryReappears() {
        val browse = CalculatorHistoryBrowse()
        browse.select(3L, CalculatorInput("draft"))
        browse.discard()
        assertNull(browse.positionIn(listOf(3L)))
        assertNull(browse.leave())
    }
}
