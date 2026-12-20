package org.fossify.math.helpers

import org.fossify.math.dpad.OkKey
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPickerStepInputTest {
    private val input = ColorPickerStepInput<Any>()
    private val hue = Any()
    private val shade = Any()
    private val enter = OkKey(160, 1, 40) // Physical numpad Enter.
    private val back = OkKey(4, 1, 50)

    @Test fun numpadEnterMovesOnlyOnceOnOwnedRelease() {
        input.down(enter, hue, repeatCount = 0, canceled = false)
        input.down(enter, hue, repeatCount = 1, canceled = false)
        assertTrue(input.release(enter, hue, canceled = false))
        assertFalse(input.release(enter, hue, canceled = false))
    }

    @Test fun unmatchedOrRepeatedDownCannotMove() {
        assertFalse(input.release(enter, hue, canceled = false))
        input.down(enter, hue, repeatCount = 1, canceled = false)
        assertFalse(input.release(enter, hue, canceled = false))
    }

    @Test fun differentKeyDeviceAndPressDoNotOwnTheRelease() {
        input.down(enter, hue, repeatCount = 0, canceled = false)
        assertFalse(input.release(enter.copy(code = 66), hue, canceled = false))
        assertFalse(input.release(enter.copy(deviceId = 2), hue, canceled = false))
        assertFalse(input.release(enter.copy(downTime = 41), hue, canceled = false))
        assertTrue(input.release(enter, hue, canceled = false))
    }

    @Test fun cancelOrFocusLossKeepsTheCurrentStep() {
        input.down(enter, hue, repeatCount = 0, canceled = false)
        assertFalse(input.release(enter, hue, canceled = true))
        input.down(enter, hue, repeatCount = 0, canceled = false)
        assertFalse(input.release(enter, shade, canceled = false))
        input.down(enter, hue, repeatCount = 0, canceled = false)
        input.cancel()
        assertFalse(input.release(enter, hue, canceled = false))
    }

    @Test fun aNewBackPressSupersedesThePriorAdvance() {
        input.down(enter, shade, repeatCount = 0, canceled = false)
        input.down(back, shade, repeatCount = 0, canceled = false)
        assertFalse(input.release(enter, shade, canceled = false))
        assertTrue(input.release(back, shade, canceled = false))
    }
}
