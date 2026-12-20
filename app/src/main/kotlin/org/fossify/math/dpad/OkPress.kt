package org.fossify.math.dpad

internal data class OkKey(val code: Int, val deviceId: Int, val downTime: Long)

/** Keeps the raw press and the exact original target together. */
internal class OkPress<T : Any> {
    private data class Active<T>(val key: OkKey, val target: T, var held: Boolean = false)
    private var active: Active<T>? = null

    fun start(key: OkKey, target: T?) {
        active = target?.let { Active(key, it) }
    }

    fun cancel() {
        active = null
    }

    fun repeat(key: OkKey, target: T?): Boolean {
        val p = active?.takeIf { it.key == key } ?: return false
        if (p.target !== target) {
            cancel()
            return false
        }
        if (p.held) return false
        p.held = true
        return true
    }

    fun release(key: OkKey, target: T?, canceled: Boolean): Boolean {
        val p = active?.takeIf { it.key == key } ?: return false
        cancel()
        return p.target === target && !p.held && !canceled
    }

    fun owns(key: OkKey): Boolean = active?.key == key
}
