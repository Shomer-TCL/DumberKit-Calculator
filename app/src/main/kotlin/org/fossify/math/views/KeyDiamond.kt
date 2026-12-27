package org.fossify.math.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.ColorUtils
import org.fossify.commons.extensions.getContrastColor
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.math.R
import org.fossify.math.theme.shomerLook

/**
 * The phone's D-pad as a small diamond, like on the Phone app's call screen: at each corner the operator its arrow key
 * types (up +, down −, left ÷, right ×), in the middle a ring with = for the centre key. A pressed key lights up for a
 * moment. A picture only: the activity handles the keys.
 */
class KeyDiamond @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    enum class Key(internal val x: Float, internal val y: Float) {
        UP(0.5f, 0.17f), DOWN(0.5f, 0.83f), LEFT(0.17f, 0.5f), RIGHT(0.83f, 0.5f), CENTER(0.5f, 0.5f)
    }

    private val density = resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val outline = Path()
    private var lit: Key? = null
    private val unlight = Runnable {
        lit = null
        invalidate()
    }

    init {
        contentDescription = context.getString(R.string.dpad_arrows_description)
    }

    fun light(key: Key) {
        removeCallbacks(unlight)
        lit = key
        invalidate()
        postDelayed(unlight, LIT_MILLIS)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(unlight)
        lit = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val left = (width - size) / 2
        val top = (height - size) / 2
        val textColor = context.getProperTextColor()
        val primary = context.getProperPrimaryColor()

        outline.apply {
            reset()
            moveTo(left + size / 2, top)
            lineTo(left + size, top + size / 2)
            lineTo(left + size / 2, top + size)
            lineTo(left, top + size / 2)
            close()
        }
        fill.pathEffect = CornerPathEffect(size * CORNER)
        fill.color = context.shomerLook().run { if (light) bar else ColorUtils.setAlphaComponent(textColor, FILL_ALPHA) }
        canvas.drawPath(outline, fill)
        fill.pathEffect = null

        Key.entries.forEach { key ->
            val x = left + size * key.x
            val y = top + size * key.y
            val isLit = key == lit
            if (isLit) {
                fill.color = primary
                canvas.drawCircle(x, y, size * SPOT, fill)
            } else if (key == Key.CENTER) {
                line.color = ColorUtils.setAlphaComponent(textColor, RING_ALPHA)
                line.strokeWidth = RING_DP * density
                canvas.drawCircle(x, y, size * RING, line)
            }
            line.color = if (isLit) primary.getContrastColor() else textColor
            line.strokeWidth = SIGN_DP * density
            drawSign(canvas, key, x, y, size * SIGN)
        }
    }

    /** Drawn rather than written, so every sign has the same weight and size in every font. */
    private fun drawSign(canvas: Canvas, key: Key, x: Float, y: Float, arm: Float) {
        when (key) {
            Key.UP -> {
                canvas.drawLine(x - arm, y, x + arm, y, line)
                canvas.drawLine(x, y - arm, x, y + arm, line)
            }

            Key.DOWN -> canvas.drawLine(x - arm, y, x + arm, y, line)
            Key.RIGHT -> {
                val slant = arm * SLANT
                canvas.drawLine(x - slant, y - slant, x + slant, y + slant, line)
                canvas.drawLine(x - slant, y + slant, x + slant, y - slant, line)
            }

            Key.LEFT -> {
                canvas.drawLine(x - arm, y, x + arm, y, line)
                canvas.drawPoint(x, y - arm * DOTS, line)
                canvas.drawPoint(x, y + arm * DOTS, line)
            }

            Key.CENTER -> {
                canvas.drawLine(x - arm, y - arm * EQUALS, x + arm, y - arm * EQUALS, line)
                canvas.drawLine(x - arm, y + arm * EQUALS, x + arm, y + arm * EQUALS, line)
            }
        }
    }

    companion object {
        private const val LIT_MILLIS = 180L
        private const val FILL_ALPHA = 0x1F
        private const val RING_ALPHA = 0x59
        private const val CORNER = 0.09f
        private const val SPOT = 0.14f
        private const val RING = 0.15f
        private const val SIGN = 0.075f
        private const val SLANT = 0.8f
        private const val DOTS = 0.95f
        private const val EQUALS = 0.4f
        private const val RING_DP = 1.5f
        private const val SIGN_DP = 2.25f
    }
}
