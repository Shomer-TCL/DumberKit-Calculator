package org.fossify.math.dpad

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OkPressTest {
    private val press = OkPress<Any>()
    private val key = OkKey(23, 1, 10)
    private val row = Any()

    @Test fun matchingReleaseClicksOnlyOnce() {
        press.start(key, row)
        assertTrue(press.release(key, row, canceled = false))
        assertFalse(press.release(key, row, canceled = false))
    }

    @Test fun movementOrCancellationCannotClickAnotherRow() {
        press.start(key, row)
        assertFalse(press.release(key, Any(), canceled = false))
        press.start(key, row)
        assertFalse(press.release(key, row, canceled = true))
        press.start(key, row)
        press.cancel()
        assertFalse(press.release(key, row, canceled = false))
    }

    @Test fun staleReleaseAndRepeatCannotClaimCurrentPress() {
        press.start(key, row)
        for (other in listOf(key.copy(code = 66), key.copy(deviceId = 2), key.copy(downTime = 9))) {
            assertFalse(press.repeat(other, row))
            assertFalse(press.release(other, row, canceled = false))
        }
        assertTrue(press.release(key, row, canceled = false))
    }

    @Test fun repeatHasOneLongClickAndPreventsShortClick() {
        press.start(key, row)
        assertTrue(press.repeat(key, row))
        assertFalse(press.repeat(key, row))
        assertFalse(press.release(key, row, canceled = false))
    }

    @Test fun repeatOnDifferentTargetCancelsEvenIfFocusReturns() {
        press.start(key, row)
        assertFalse(press.repeat(key, Any()))
        assertFalse(press.release(key, row, canceled = false))
    }
}
