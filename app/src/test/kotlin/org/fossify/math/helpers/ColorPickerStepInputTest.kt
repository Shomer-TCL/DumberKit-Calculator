package org.fossify.math.helpers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPickerStepInputTest {
    @Test fun releaseIsTheOnlyEventThatMovesAStep() {
        assertFalse(commitColorPickerStep(released = false, canceled = false))
        assertTrue(commitColorPickerStep(released = true, canceled = false))
    }

    @Test fun canceledReleaseKeepsTheCurrentStep() {
        assertFalse(commitColorPickerStep(released = true, canceled = true))
    }
}
