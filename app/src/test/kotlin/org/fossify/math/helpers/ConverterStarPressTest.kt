package org.fossify.math.helpers

import org.fossify.math.helpers.CalculatorKeyPress.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterStarPressTest {
    private val press = CalculatorKeyPress()

    @Test fun unmatchedReleaseAndRepeatDoNothing() {
        assertEquals(Result.NONE, press.accept(false, true, 0, false))
        assertEquals(Result.NONE, press.accept(true, false, 1, false))
    }

    @Test fun focusLossDiscardsPendingTapAndUnownedRepeat() {
        press.accept(true, false, 0, false)
        press.cancel()
        assertEquals(Result.NONE, press.accept(true, false, 1, false))
        assertEquals(Result.NONE, press.accept(false, true, 0, false))
        press.accept(true, false, 0, false)
        assertEquals(Result.TAP, press.accept(false, true, 0, false))
    }

    @Test fun canceledTapDoesNotMakeFollowingReleaseAct() {
        press.accept(true, false, 0, false)
        assertEquals(Result.NONE, press.accept(false, true, 0, true))
        assertEquals(Result.NONE, press.accept(false, true, 0, false))
    }

    @Test fun heldPressActsOnceAndDoesNotAlsoTap() {
        press.accept(true, false, 0, false)
        assertEquals(Result.HOLD, press.accept(true, false, 1, false))
        assertEquals(Result.NONE, press.accept(true, false, 2, false))
        assertEquals(Result.NONE, press.accept(false, true, 0, false))
    }
}
