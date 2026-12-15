package org.fossify.math.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversionHandoffTest {
    @Test fun aFreshHandoffIsAnEvaluatedCalculatorResult() {
        val result = checkNotNull(conversionHandoff(restoring = false) { "−12.75" })
        assertEquals("−12.75", result.expression)
        assertTrue(result.isResult)
    }

    @Test fun recreationDoesNotReadOrReplayTheOriginalHandoff() {
        var read = false
        val result = conversionHandoff(restoring = true) {
            read = true
            "42"
        }
        assertNull(result)
        assertFalse(read)
    }

    @Test fun aNormalLaunchWithoutAConvertedValueKeepsItsRegularInput() {
        assertNull(conversionHandoff(restoring = false) { null })
        assertNull(conversionHandoff(restoring = false) { "" })
    }
}
