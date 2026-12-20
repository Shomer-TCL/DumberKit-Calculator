package org.fossify.math.helpers

import org.fossify.math.dpad.OkKey
import org.fossify.math.dpad.OkPress

/** Emits one hold on first repeat, or one tap at a valid release, never both. */
internal class CalculatorKeyPress {
    enum class Result { NONE, TAP, HOLD }

    private val press = OkPress<Unit>()

    fun cancel() = press.cancel()

    fun accept(owner: OkKey, down: Boolean, up: Boolean, repeatCount: Int, canceled: Boolean): Result {
        if (up) return if (press.release(owner, Unit, canceled)) Result.TAP else Result.NONE
        if (!down) return Result.NONE
        if (repeatCount == 0) {
            press.start(owner, if (canceled) null else Unit)
        } else if (!canceled && press.repeat(owner, Unit)) {
            return Result.HOLD
        }
        return Result.NONE
    }
}

/** null means stay put, -1 means restore the draft past the newest history entry. */
internal fun historyTarget(count: Int, selected: Int, step: Int): Int? {
    if (count <= 0 || (step != -1 && step != 1)) return null
    if (selected == -1) return if (step < 0) count - 1 else null
    if (selected !in 0 until count) return null
    val next = selected + step
    return when {
        next < 0 -> null
        next >= count -> -1
        else -> next
    }
}
