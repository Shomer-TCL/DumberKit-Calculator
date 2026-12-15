package org.fossify.math.helpers

import android.view.KeyEvent
import org.fossify.math.dpad.OkKey

import org.fossify.math.helpers.CalculatorKeyPress.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterStarPressTest {
    private val owner = OkKey(KeyEvent.KEYCODE_STAR, 1, 10)
    private val press = CalculatorKeyPress()

    @Test fun unmatchedReleaseAndRepeatDoNothing() {
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, false))
        assertEquals(Result.NONE, press.accept(owner, true, false, 1, false))
    }

    @Test fun focusLossDiscardsPendingTapAndUnownedRepeat() {
        press.accept(owner, true, false, 0, false)
        press.cancel()
        assertEquals(Result.NONE, press.accept(owner, true, false, 1, false))
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, false))
        press.accept(owner, true, false, 0, false)
        assertEquals(Result.TAP, press.accept(owner, false, true, 0, false))
    }

    @Test fun canceledTapDoesNotMakeFollowingReleaseAct() {
        press.accept(owner, true, false, 0, false)
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, true))
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, false))
    }

    @Test fun anOlderStarReleaseCannotSwapDuringANewerHold() {
        val newer = owner.copy(downTime = 20)
        press.accept(newer, true, false, 0, false)
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, false))
        assertEquals(Result.HOLD, press.accept(newer, true, false, 1, false))
        assertEquals(Result.NONE, press.accept(newer, false, true, 0, false))
    }

    @Test fun heldPressActsOnceAndDoesNotAlsoTap() {
        press.accept(owner, true, false, 0, false)
        assertEquals(Result.HOLD, press.accept(owner, true, false, 1, false))
        assertEquals(Result.NONE, press.accept(owner, true, false, 2, false))
        assertEquals(Result.NONE, press.accept(owner, false, true, 0, false))
    }
}
