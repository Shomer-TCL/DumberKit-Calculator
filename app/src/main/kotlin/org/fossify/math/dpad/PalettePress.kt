package org.fossify.math.dpad

/** Accept only actions whose physical press began in this palette instance. */
internal class PalettePress<T : Any> {
    private val press = OkPress<Any>()
    private object Close

    fun cancel() = press.cancel()

    fun pick(key: OkKey, tile: T?, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean =
        accept(key, tile, down, up, repeat, canceled)

    fun close(key: OkKey, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean =
        accept(key, Close, down, up, repeat, canceled)

    private fun accept(key: OkKey, target: Any?, down: Boolean, up: Boolean, repeat: Int, canceled: Boolean): Boolean {
        if (down && repeat == 0) press.start(key, if (canceled) null else target)
        return up && press.release(key, target, canceled)
    }
}
