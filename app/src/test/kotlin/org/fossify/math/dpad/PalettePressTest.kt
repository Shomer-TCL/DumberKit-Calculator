package org.fossify.math.dpad

import android.view.KeyEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PalettePressTest {
    private val palette = PalettePress<Any>()
    private val tile = Any()
    private val digit = OkKey(KeyEvent.KEYCODE_1, 1, 11)
    private val star = OkKey(KeyEvent.KEYCODE_STAR, 1, 21)

    @Test fun openingStarAndEarlierDigitReleaseBelongToThePreviousLayer() {
        palette.cancel()
        assertFalse(palette.close(star, false, true, 0, false))
        assertFalse(palette.pick(digit, tile, false, true, 0, false))
    }

    @Test fun aValidPhoneOrNumericKeypadDigitCanPickOnce() {
        for (key in listOf(digit, digit.copy(code = KeyEvent.KEYCODE_NUMPAD_1))) {
            assertFalse(palette.pick(key, tile, true, false, 0, false))
            assertTrue(palette.pick(key, tile, false, true, 0, false))
            assertFalse(palette.pick(key, tile, false, true, 0, false))
        }
    }

    @Test fun focusOrDirectionChangesPreventAnotherTileFromBeingSelected() {
        val ok = OkKey(KeyEvent.KEYCODE_DPAD_CENTER, 1, 31)
        palette.pick(ok, tile, true, false, 0, false)
        assertFalse(palette.pick(ok, Any(), false, true, 0, false))
        palette.pick(ok, tile, true, false, 0, false)
        palette.cancel()
        assertFalse(palette.pick(ok, tile, false, true, 0, false))
        palette.pick(ok, tile, true, false, 0, false)
        assertTrue(palette.pick(ok, tile, false, true, 0, false))
    }

    @Test fun olderSameCodeReleaseCannotClaimANewClosingPress() {
        val newerStar = star.copy(downTime = 42)
        palette.close(newerStar, true, false, 0, false)
        assertFalse(palette.close(star, false, true, 0, false))
        assertTrue(palette.close(newerStar, false, true, 0, false))
    }

    @Test fun cancellationAndUnknownOwnerNeverCloseThePalette() {
        val back = OkKey(KeyEvent.KEYCODE_BACK, 2, 100)
        palette.close(back, true, false, 0, false)
        assertFalse(palette.close(back.copy(deviceId = 3), false, true, 0, false))
        assertFalse(palette.close(back, false, true, 0, true))
        assertFalse(palette.close(back, false, true, 0, false))
        palette.close(back, true, false, 0, false)
        assertTrue(palette.close(back, false, true, 0, false))
    }
}
