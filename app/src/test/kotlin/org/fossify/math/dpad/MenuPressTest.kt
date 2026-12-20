package org.fossify.math.dpad

import android.view.KeyEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuPressTest {
    private val press = MenuPress()
    private val soft = OkKey(KeyEvent.KEYCODE_SOFT_LEFT, 1, 10)

    @Test fun aReleaseFromThePreviousSurfaceCannotOpenThisMenu() {
        assertFalse(press.accept(soft, false, true, 0, false))
        press.accept(soft, true, false, 0, false)
        press.cancel()
        assertFalse(press.accept(soft, false, true, 0, false))
    }

    @Test fun holdAndRepeatOpenOnlyOnceOnTheMatchingRelease() {
        assertFalse(press.accept(soft, true, false, 0, false))
        assertFalse(press.accept(soft, true, false, 1, false))
        assertFalse(press.accept(soft, true, false, 2, false))
        assertTrue(press.accept(soft, false, true, 0, false))
        assertFalse(press.accept(soft, false, true, 0, false))
    }

    @Test fun aDifferentDeviceOrOlderPressCannotConsumeTheActiveMenuPress() {
        press.accept(soft, true, false, 0, false)
        for (other in listOf(soft.copy(code = KeyEvent.KEYCODE_MENU), soft.copy(deviceId = 2), soft.copy(downTime = 9))) {
            assertFalse(press.accept(other, false, true, 0, false))
        }
        assertTrue(press.accept(soft, false, true, 0, false))
    }

    @Test fun aCanceledReleaseCannotBeReplayed() {
        press.accept(soft, true, false, 0, false)
        assertFalse(press.accept(soft, false, true, 0, true))
        assertFalse(press.accept(soft, false, true, 0, false))
    }

    @Test fun bothExistingAliasesAndNoOtherKeysOpenMenus() {
        assertTrue(isMenuShortcut(KeyEvent.KEYCODE_SOFT_LEFT))
        assertTrue(isMenuShortcut(KeyEvent.KEYCODE_MENU))
        assertFalse(isMenuShortcut(KeyEvent.KEYCODE_BACK))
        assertFalse(isMenuShortcut(KeyEvent.KEYCODE_SOFT_RIGHT))
        val menu = soft.copy(code = KeyEvent.KEYCODE_MENU)
        press.accept(menu, true, false, 0, false)
        assertTrue(press.accept(menu, false, true, 0, false))
    }
}
