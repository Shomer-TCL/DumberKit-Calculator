package org.fossify.math.views

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import org.fossify.math.theme.shomerLook
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.math.R
import org.fossify.math.dpad.OkKey
import org.fossify.math.dpad.PalettePress
import org.fossify.math.helpers.dpadSelected
import org.fossify.math.helpers.symbolPaletteDigit

/**
 * Hold '#': the operators and functions as square tiles laid out like the keypad (1 2 3 / 4 5 6 / 7 8 9 / 0). A symbol
 * is picked with the digit at its place, or with the arrows and OK; a new press of '#', Back or the
 * right soft key closes it.
 *
 * It's a layer over the calculator, not a dialog: it can open while '#' is still held, and a dialog window opened
 * during a key press gets no keys on some Android versions. The activity hands it all keys while it's shown.
 */
class SymbolPalette @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    /** [key] is the digit of its place on the keypad, 0 is the middle of the row under 7 8 9. */
    class Symbol(val label: String, val key: Int, val action: () -> Unit)

    private var symbols: List<Symbol> = emptyList()
    private var tiles: List<View> = emptyList()
    private var selected = 0
    private var onPick: ((Symbol) -> Unit)? = null

    private val presses = PalettePress<Symbol>()

    /** After the palette has gone, picked from or not. */
    var onHidden: (() -> Unit)? = null

    val isShowing get() = visibility == View.VISIBLE

    init {
        visibility = View.GONE
        isClickable = true
    }

    fun show(symbols: List<Symbol>, onPick: (Symbol) -> Unit) {
        this.symbols = symbols
        this.onPick = onPick
        selected = 0
        cancelKeyPress()
        build()
        beVisible()
    }

    fun hide() {
        cancelKeyPress()
        beGone()
        removeAllViews()
        onHidden?.invoke()
    }

    fun cancelKeyPress() = presses.cancel()

    /** All keys while the palette is shown; nothing reaches the calculator beneath it. */
    fun onKey(event: KeyEvent): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isUp = event.action == KeyEvent.ACTION_UP
        val key = OkKey(event.keyCode, event.deviceId, event.downTime)
        val repeat = event.repeatCount
        val canceled = event.isCanceled
        if (isDown && repeat == 0) cancelKeyPress()

        when (key.code) {
            KeyEvent.KEYCODE_POUND, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_SOFT_RIGHT -> {
                if (presses.close(key, isDown, isUp, repeat, canceled)) hide()
            }

            KeyEvent.KEYCODE_DPAD_UP -> if (isDown) move(-1, 0)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (isDown) move(1, 0)
            KeyEvent.KEYCODE_DPAD_LEFT -> if (isDown) move(0, -1)
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (isDown) move(0, 1)
            else -> {
                val tile = when (key.code) {
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER ->
                        symbols.getOrNull(selected)
                    else -> symbolPaletteDigit(key.code)?.let { digit -> symbols.firstOrNull { it.key == digit } }
                }
                if (tile != null && presses.pick(key, tile, isDown, isUp, repeat, canceled)) pick(tile)
            }
        }
        return true
    }

    private fun pick(symbol: Symbol) {
        hide()
        onPick?.invoke(symbol)
    }

    private fun place(symbol: Symbol) = if (symbol.key == 0) LAST_ROW to 1 else (symbol.key - 1) / COLUMNS to (symbol.key - 1) % COLUMNS

    /** The next tile in that direction; down from 7 or 9 also reaches 0 under 8. */
    private fun move(rowStep: Int, columnStep: Int) {
        cancelKeyPress()
        val (row, column) = place(symbols.getOrNull(selected) ?: return)
        val target = if (columnStep != 0) {
            symbols.indexOfFirst { place(it) == row to column + columnStep }
        } else {
            val nextRow = row + rowStep
            symbols.withIndex().filter { place(it.value).first == nextRow }
                .minByOrNull { kotlin.math.abs(place(it.value).second - column) }?.index ?: -1
        }
        if (target >= 0) {
            select(target)
        }
    }

    private fun select(index: Int) {
        tiles.getOrNull(selected)?.let { paint(it, false) }
        selected = index
        tiles.getOrNull(selected)?.let { paint(it, true) }
    }

    /** The app's colors changed while the palette is open: the same symbols in the new ones. */
    fun updateColors() {
        if (isShowing) {
            val index = selected
            build()
            select(index)
        }
    }

    private fun paint(tile: View, isSelected: Boolean) {
        val look = context.shomerLook()
        val density = resources.displayMetrics.density
        tile.background = if (isSelected) context.dpadSelected() else GradientDrawable().apply {
            cornerRadius = TILE_CORNER_DP * density
            setColor(if (look.light) look.chip else ColorUtils.setAlphaComponent(look.text, TILE_FILL_ALPHA))
            setStroke(density.toInt().coerceAtLeast(1), if (look.light) TILE_STROKE_ON_LIGHT else ColorUtils.setAlphaComponent(look.text, TILE_STROKE_ALPHA))
        }
        val texts = (tile as ViewGroup)
        (texts.getChildAt(0) as TextView).setTextColor(if (isSelected) look.focusText else look.accent)
        (texts.getChildAt(1) as TextView).setTextColor(if (isSelected) look.focusText else look.text)
    }

    private fun build() {
        removeAllViews()
        val res = context.resources
        val density = res.displayMetrics.density
        setBackgroundColor(ColorUtils.setAlphaComponent(Color.BLACK, SCRIM_ALPHA))

        val grid = GridLayout(context).apply {
            columnCount = COLUMNS
            useDefaultMargins = false
            val padding = res.getDimensionPixelSize(org.fossify.commons.R.dimen.activity_margin)
            setPadding(padding, padding, padding, padding)
            background = GradientDrawable().apply {
                cornerRadius = CARD_CORNER_DP * density
                // a bit lighter than the screen, so the card stands out on a black background too
                setColor(context.shomerLook().run { if (light) card else ColorUtils.blendARGB(page, text, CARD_TINT) })
            }
        }

        tiles = symbols.map { createTile(it) }
        symbols.forEachIndexed { index, symbol ->
            val (row, column) = place(symbol)
            grid.addView(tiles[index], GridLayout.LayoutParams(GridLayout.spec(row), GridLayout.spec(column)).apply {
                val margin = res.getDimensionPixelSize(R.dimen.dpad_palette_tile_margin)
                setMargins(margin, margin, margin, margin)
            })
        }
        addView(grid, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        select(0)
    }

    private fun createTile(symbol: Symbol): View {
        val size = resources.getDimensionPixelSize(R.dimen.dpad_palette_tile_size)
        val density = resources.displayMetrics.density

        return FrameLayout(context).apply {
            minimumWidth = size
            minimumHeight = size
            addView(TextView(context).apply {
                text = symbol.label
                textSize = SYMBOL_TEXT_SP
                gravity = Gravity.CENTER
            }, LayoutParams(size, size))

            addView(TextView(context).apply {
                text = symbol.key.toString()
                textSize = DIGIT_TEXT_SP
                setTypeface(typeface, Typeface.BOLD)
                alpha = DIGIT_ALPHA
                val padding = (DIGIT_PADDING_DP * density).toInt()
                setPadding(padding, padding / 2, padding, padding)
            }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START))
            paint(this, false)
        }
    }

    companion object {
        private const val COLUMNS = 3
        private const val LAST_ROW = 3
        private const val SCRIM_ALPHA = 0x99
        private const val CARD_CORNER_DP = 16f
        private const val CARD_TINT = 0.1f
        private const val TILE_CORNER_DP = 10f
        private const val TILE_FILL_ALPHA = 0x14
        private const val TILE_STROKE_ALPHA = 0x40
        private const val TILE_STROKE_ON_LIGHT = 0xFF9DB6D3.toInt()
        private const val SYMBOL_TEXT_SP = 30f
        private const val DIGIT_TEXT_SP = 11f
        private const val DIGIT_ALPHA = 0.7f
        private const val DIGIT_PADDING_DP = 6f
    }
}
