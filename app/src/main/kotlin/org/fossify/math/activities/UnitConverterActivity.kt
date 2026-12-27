package org.fossify.math.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import org.fossify.math.theme.ShomerRecolored
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.performHapticFeedback
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.math.R
import org.fossify.math.databinding.ActivityUnitConverterBinding
import org.fossify.math.dpad.ConverterKeyPresses
import org.fossify.math.dpad.ConverterKeyPresses.BackAction
import org.fossify.math.dpad.MenuPress
import org.fossify.math.dpad.OkKey
import org.fossify.math.dpad.isConverterDecimal
import org.fossify.math.dpad.isOk
import org.fossify.math.dpad.isMenuShortcut
import org.fossify.math.extensions.config
import org.fossify.math.helpers.ScreenAwake
import org.fossify.math.helpers.setCalculatorKeepScreenOn
import org.fossify.math.helpers.CONVERTER_STATE
import org.fossify.math.helpers.CalculatorInput
import org.fossify.math.helpers.CalculatorKeyPress
import org.fossify.math.helpers.CalculatorKeyPress.Result
import org.fossify.math.helpers.applyDpadFocusHighlight
import org.fossify.math.helpers.converters.Converter
import org.fossify.math.helpers.converters.TemperatureConverter
import org.fossify.math.helpers.dpadCompactTopBar
import org.fossify.math.helpers.dpadPopupMenu
import org.fossify.math.helpers.setLabels
import org.fossify.math.helpers.updateColors
import org.fossify.math.views.ConverterView

/**
 * One kind of units. Digits and '*' (decimal point) type the value of the focused row, the other one is computed. ↑/↓
 * pick a unit row, ←/→ change its unit, OK lists all units, '#' swaps the units, hold '#' makes a temperature
 * negative, Back deletes (and closes when nothing is typed), hold Back or the right
 * soft key clears. The left soft key (or Menu) opens the
 * menu.
 */
class UnitConverterActivity : SimpleActivity(), ConverterView.OnUnitChangedListener, ShomerRecolored {
    companion object {
        const val EXTRA_CONVERTER_ID = "converter_id"
    }

    private val screenAwake = ScreenAwake { window.setCalculatorKeepScreenOn(it) }
    private val binding by viewBinding(ActivityUnitConverterBinding::inflate)
    private val converterView get() = binding.viewConverter.root
    private lateinit var converter: Converter

    private val poundPress = CalculatorKeyPress()
    private val menuPress = MenuPress()
    private val presses = ConverterKeyPresses<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupEdgeToEdge(padBottomSystem = listOf(binding.converterHolder))

        val converter = Converter.ALL.getOrNull(intent.getIntExtra(EXTRA_CONVERTER_ID, 0))
        if (converter == null) {
            finish()
            return
        }
        this.converter = converter

        converterView.setOnUnitChangedListener(this)
        converterView.setConverter(converter)
        binding.unitConverterToolbar.setTitle(converter.nameResId)

        if (savedInstanceState != null) {
            savedInstanceState.getBundle(CONVERTER_STATE)?.also {
                converterView.restoreFromSavedState(it)
            }
        } else {
            val storedState = config.getLastConverterUnits(converter)
            if (storedState != null) {
                converterView.updateUnits(
                    newTopUnit = storedState.topUnit,
                    newBottomUnit = storedState.bottomUnit
                )
            }
        }

        listOf(converterView.topUnitRow, converterView.bottomUnitRow).forEach { row ->
            row.isFocusable = true
            row.applyDpadFocusHighlight()
            // the unit list opens from the keys (on key up), copying by a long press is for touch only
            row.isLongClickable = false
            // both ways: the focused row is the one typed into
            row.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    converterView.setInputRow(row == converterView.topUnitRow)
                } else {
                    presses.cancel()
                }
            }
        }
        // the swap arrow between the rows is only a picture here ('#' swaps)
        binding.viewConverter.swapButton?.apply {
            isFocusable = false
            isClickable = false
        }
    }

    override fun onResume() {
        super.onResume()
        updateColors()
        binding.converterSoftKeys.setLabels(R.string.dpad_key_menu, R.string.dpad_key_units, R.string.dpad_key_clear)
        binding.converterKeyHints.beVisibleIf(config.dpadShowKeyHints)

        screenAwake.resume(config.preventPhoneFromSleeping)

        val focused = currentFocus
        if (focused != converterView.topUnitRow && focused != converterView.bottomUnitRow) {
            converterView.topUnitRow.requestFocusFromTouch()
        }
    }

    override fun onShomerLookChanged() = updateColors()

    private fun updateColors() {
        setupTopAppBar(binding.unitConverterAppbar, NavigationIcon.None)
        dpadCompactTopBar(binding.unitConverterAppbar, null)
        converterView.updateColors()
        binding.converterSoftKeys.updateColors()
        binding.converterKeyHints.setTextColor(getProperTextColor())
    }

    override fun onPause() {
        presses.cancel()
        poundPress.cancel()
        menuPress.cancel()
        super.onPause()
        screenAwake.pause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            poundPress.cancel()
            menuPress.cancel()
            presses.cancel()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBundle(CONVERTER_STATE, converterView.saveState())
    }

    override fun onUnitsChanged(topUnit: Converter.Unit?, bottomUnit: Converter.Unit?) {}

    /** Negative values only make sense for °C and °F (Kelvin and Rankine start at absolute zero). */
    private fun canBeNegative(): Boolean {
        return converter.key == TemperatureConverter.key && when (converterView.currentFocusedUnit?.key) {
            TemperatureConverter.Unit.Kelvin.key, TemperatureConverter.Unit.Rankine.key -> false
            else -> true
        }
    }

    // Back is handled as a key on purpose (it deletes), predictive back is off in the manifest
    @SuppressLint("GestureBackNavigation")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isFirstDown = isDown && event.repeatCount == 0
        val isRelease = event.action == KeyEvent.ACTION_UP
        val focused = currentFocus
        val isTopRowFocused = focused != converterView.bottomUnitRow
        val key = OkKey(event.keyCode, event.deviceId, event.downTime)
        if (isFirstDown) {
            presses.firstKeyDown(key.code)
            if (key.code != KeyEvent.KEYCODE_POUND) poundPress.cancel()
            if (!isMenuShortcut(key.code)) menuPress.cancel()
        }

        when {
            key.code in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                if (isFirstDown) typed { converterView.typeDigit(key.code - KeyEvent.KEYCODE_0) }
            }

            key.code in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> {
                if (isFirstDown) typed { converterView.typeDigit(key.code - KeyEvent.KEYCODE_NUMPAD_0) }
            }

            isConverterDecimal(key.code) -> {
                if (isFirstDown) typed { converterView.typeDecimalPoint() }
            }

            key.code == KeyEvent.KEYCODE_POUND -> when (poundPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                Result.HOLD -> if (canBeNegative()) typed { converterView.toggleNegative() } else Unit
                Result.TAP -> typed { converterView.switch() }
                Result.NONE -> Unit
            }

            key.code == KeyEvent.KEYCODE_MINUS || key.code == KeyEvent.KEYCODE_NUMPAD_SUBTRACT -> {
                if (isFirstDown && canBeNegative()) typed { converterView.toggleNegative() }
            }

            key.code == KeyEvent.KEYCODE_BACK -> when (presses.back(key, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                BackAction.HOLD -> typed { converterView.clear() }
                BackAction.TAP -> if (converterView.canExitWithBack) finish() else typed { converterView.deleteCharacter() }
                BackAction.NONE -> Unit
            }

            key.code == KeyEvent.KEYCODE_DEL -> if (isDown) typed { converterView.deleteCharacter() }

            key.code == KeyEvent.KEYCODE_DPAD_LEFT -> if (isDown) converterView.changeUnit(isTopRowFocused, -1)
            key.code == KeyEvent.KEYCODE_DPAD_RIGHT -> if (isDown) converterView.changeUnit(isTopRowFocused, 1)

            key.code == KeyEvent.KEYCODE_DPAD_UP -> if (isDown) converterView.topUnitRow.requestFocus()
            key.code == KeyEvent.KEYCODE_DPAD_DOWN -> if (isDown) converterView.bottomUnitRow.requestFocus()

            isOk(key.code) -> {
                val unitRow = focused?.takeIf { it === converterView.topUnitRow || it === converterView.bottomUnitRow }
                if (presses.choose(key, unitRow, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                    converterView.openUnitList(isTopRowFocused)
                }
            }

            // like in the calculator
            key.code == KeyEvent.KEYCODE_SOFT_RIGHT -> if (isFirstDown) typed { converterView.clear() }

            // the Flip 2 has no Menu key, the left soft key opens the menu instead
            isMenuShortcut(key.code) -> {
                if (menuPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) showMenu()
            }

            else -> return super.dispatchKeyEvent(event)
        }
        return true
    }

    private fun typed(change: () -> Unit) {
        change()
        if (config.vibrateOnButtonPress) {
            binding.root.performHapticFeedback()
        }
    }

    /** The converted (lower) value goes to the calculator tab, like a result to compute with. */
    private fun useInCalculator() {
        val value = converterView.computedValue() ?: return
        Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_VALUE, CalculatorInput.toExpressionText(value))
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(this)
        }
        finish()
    }

    private fun showMenu() {
        val items = buildList {
            add(R.string.swap_units to { converterView.switch() })
            if (canBeNegative()) {
                add(R.string.dpad_function_sign to { converterView.toggleNegative() })
            }
            add(R.string.dpad_use_in_calculator to ::useInCalculator)
            add(R.string.dpad_clear_value to { converterView.clear() })
        }

        dpadPopupMenu(binding.unitConverterToolbar).apply {
            items.forEachIndexed { index, (title, _) -> menu.add(0, index, index, title) }
            setOnMenuItemClickListener {
                items[it.itemId].second()
                true
            }
            show()
        }
    }
}
