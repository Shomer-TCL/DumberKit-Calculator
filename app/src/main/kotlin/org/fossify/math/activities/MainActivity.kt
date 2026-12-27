package org.fossify.math.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.util.TypedValue
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.atomic.AtomicLong
import me.grantland.widget.AutofitHelper
import org.fossify.math.theme.shomerLook
import org.fossify.math.theme.ShomerRecolored
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.extensions.appLaunched
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.performHapticFeedback
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.math.BuildConfig
import org.fossify.math.R
import org.fossify.math.adapters.HistoryAdapter
import org.fossify.math.databases.CalculatorDatabase
import org.fossify.math.databinding.ActivityMainBinding
import org.fossify.math.views.KeyDiamond
import org.fossify.math.views.SymbolPalette
import org.fossify.math.extensions.calculatorDB
import org.fossify.math.extensions.config
import org.fossify.math.helpers.dpadCancelRed
import org.fossify.math.helpers.ScreenAwake
import org.fossify.math.helpers.setCalculatorKeepScreenOn
import org.fossify.math.helpers.CalculatorHistoryBrowse
import org.fossify.math.helpers.CalculatorInput
import org.fossify.math.helpers.CalculatorErrorState
import org.fossify.math.helpers.conversionHandoff
import org.fossify.math.helpers.CalculatorKeyPress
import org.fossify.math.helpers.CalculatorKeyPress.Result
import org.fossify.math.helpers.historyTarget
import org.fossify.math.helpers.ExpressionDisplay
import org.fossify.math.helpers.ExpressionEvaluator
import org.fossify.math.helpers.ExpressionEvaluator.EvaluationException
import org.fossify.math.helpers.ExpressionEvaluator.Reason
import org.fossify.math.helpers.dpadCompactTopBar
import org.fossify.math.helpers.getDecimalSeparator
import org.fossify.math.helpers.dpadPopupMenu
import org.fossify.math.helpers.setLabels
import org.fossify.math.helpers.updateColors
import org.fossify.math.models.History
import org.fossify.math.dpad.EqualsPress
import org.fossify.math.dpad.MenuPress
import org.fossify.math.dpad.OkHold
import org.fossify.math.dpad.OkKey
import org.fossify.math.dpad.enclosingPage
import org.fossify.math.dpad.isEqualsShortcut
import org.fossify.math.dpad.isMenuShortcut
import org.fossify.math.dpad.pageStep
import org.fossify.math.pages.SettingsPage
import org.fossify.math.pages.UnitTypesPage

/**
 * The calculator, with the unit converter and the settings one step away in its menu.
 *
 * Everything is typed on the phone's keys, laid out as on other keypad phones: digits directly, the arrows are the
 * operators (↑ + ↓ − → × ← ÷), OK the result, '*' the decimal point, '#' plus or minus, Back deletes. Hold '#' for %, ^,
 * √ and parentheses. The left soft key (or Menu) opens the menu, the right one clears. The history opens from the menu,
 * or with ↑ while nothing is typed; ↑/↓ then go through it, OK takes the entry and Back returns to what was typed.
 * In the converter and the settings Back returns to the calculator.
 */
class MainActivity : SimpleActivity(), ShomerRecolored {
    private val screenAwake = ScreenAwake { window.setCalculatorKeepScreenOn(it) }
    private val binding by viewBinding(ActivityMainBinding::inflate)
    private val historyAdapter = HistoryAdapter()
    private var input = CalculatorInput()
    private lateinit var expressionAutofit: AutofitHelper
    private lateinit var unitTypesPage: UnitTypesPage
    private lateinit var settingsPage: SettingsPage
    private var currentTab = TAB_CALCULATOR
    private val okHold = OkHold()
    private val equalsPress = EqualsPress()
    private val menuPress = MenuPress()

    /** Error shown in place of the preview after OK, until the next key. */
    private var errorState: CalculatorErrorState? = null

    /** What was typed before ↑ started going through the history, back on ↓ past the newest entry. */
    private val historyBrowse = CalculatorHistoryBrowse()
    private val historyLoads = AtomicLong()
    private var historyOwner = 0L

    // Track each physical press so a held or canceled key never also performs the tap.
    private val poundPress = CalculatorKeyPress()
    private val backPress = CalculatorKeyPress()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        historyOwner = CalculatorDatabase.claimHistoryOwner()
        setContentView(binding.root)
        appLaunched(BuildConfig.APPLICATION_ID)
        // a margin, not padding: the bar has a fixed height, padding squeezed it under the navigation bar
        setupEdgeToEdge(moveBottomSystem = listOf(binding.mainSoftKeys.root))
        unitTypesPage = UnitTypesPage(this, binding.unitTypesPage)
        settingsPage = SettingsPage(this, binding.settingsPage, screenAwake::changed)
        binding.symbolPalette.onHidden = ::updateKeyLabels
        showTab((savedInstanceState?.getInt(CURRENT_TAB) ?: TAB_CALCULATOR).coerceIn(TAB_TITLES.indices))

        if (savedInstanceState == null) {
            // a fresh start: the history and the calculation of the last time are gone (also when Android closed
            // the app in the background, nothing else tells that it was closed)
            config.dpadExpression = ""
            config.dpadExpressionIsResult = false
        }
        input = CalculatorInput(config.dpadExpression, config.dpadExpressionIsResult)
        errorState = savedInstanceState?.getBundle(EDITOR_ERROR)?.let { saved ->
            CalculatorErrorState.restore(
                saved.getString(ERROR_REASON), saved.getString(ERROR_EXPRESSION),
                saved.getBoolean(ERROR_WAS_RESULT).takeIf { saved.containsKey(ERROR_WAS_RESULT) },
                input
            )
        }
        savedInstanceState?.getBundle(HISTORY_BROWSE)?.let { saved ->
            val draft = saved.getString(HISTORY_DRAFT) ?: return@let
            if (saved.containsKey(HISTORY_ENTRY)) {
                historyBrowse.restore(CalculatorHistoryBrowse.Snapshot(
                    saved.getLong(HISTORY_ENTRY), draft, saved.getBoolean(HISTORY_DRAFT_RESULT)
                ))
            }
        }
        binding.historyList.apply {
            adapter = historyAdapter
            // like a paper tape: a short history sits right above the expression
            layoutManager = LinearLayoutManager(this@MainActivity).apply { stackFromEnd = true }
            // the keys belong to the calculator, the list only shows the entry picked with ↑/↓
            isFocusable = false
            isFocusableInTouchMode = false
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        }
        expressionAutofit = AutofitHelper.create(binding.expression).apply {
            setMinTextSize(TypedValue.COMPLEX_UNIT_SP, MIN_EXPRESSION_TEXT_SIZE)
        }
        if (savedInstanceState == null) {
            clearStoredHistory()
        } else {
            loadHistory()
        }
        conversionHandoff(restoring = savedInstanceState != null) {
            intent.getStringExtra(EXTRA_VALUE)
        }?.let(::useInCalculator)
    }

    override fun onResume() {
        super.onResume()
        if (!CalculatorDatabase.ownsHistory(historyOwner)) historyOwner = CalculatorDatabase.claimHistoryOwner()
        updateColors()
        focusCurrentTab(resetConverter = false)

        screenAwake.resume(config.preventPhoneFromSleeping)
        render()
    }

    /** The phone went from light to dark or back: what is typed, the history and the place in a list stay as they are. */
    override fun onShomerLookChanged() {
        updateColors()
        binding.symbolPalette.updateColors()
        render()
    }

    private fun updateColors() {
        setupTopAppBar(binding.mainAppbar, NavigationIcon.None)
        dpadCompactTopBar(binding.mainAppbar, null)
        updateTextColors(binding.mainHolder)
        val textColor = getProperTextColor()
        binding.expression.setTextColor(textColor)
        binding.preview.setTextColor(textColor)
        binding.mainDivider.setBackgroundColor(textColor)
        historyAdapter.notifyItemRangeChanged(0, historyAdapter.itemCount)
        unitTypesPage.refresh()
        settingsPage.refresh()
        binding.mainSoftKeys.updateColors()
        updateKeyLegend()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            okHold.cancel()
            equalsPress.cancel()
            menuPress.cancel()
            cancelClockFreePresses()
            binding.symbolPalette.cancelKeyPress()
        }
    }

    override fun onPause() {
        okHold.cancel()
        equalsPress.cancel()
        menuPress.cancel()
        cancelClockFreePresses()
        binding.symbolPalette.cancelKeyPress()
        super.onPause()
        screenAwake.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing && CalculatorDatabase.ownsHistory(historyOwner)) {
            // Only the current calculator may clear the tape or expression at exit.
            clearStoredHistory()
            config.dpadExpression = ""
            config.dpadExpressionIsResult = false
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(CURRENT_TAB, currentTab)
        errorState?.takeIf { it.matches(input) }?.let { problem ->
            outState.putBundle(EDITOR_ERROR, Bundle().apply {
                putString(ERROR_REASON, problem.reason.name)
                putString(ERROR_EXPRESSION, problem.expression)
                putBoolean(ERROR_WAS_RESULT, problem.wasResult)
            })
        }
        historyBrowse.snapshot?.let { browse ->
            outState.putBundle(HISTORY_BROWSE, Bundle().apply {
                putLong(HISTORY_ENTRY, browse.id)
                putString(HISTORY_DRAFT, browse.draft)
                putBoolean(HISTORY_DRAFT_RESULT, browse.draftIsResult)
            })
        }
    }

    /** What '*' and '#' type, on both sides of the arrow keys; can be turned off in the settings (Show key hints). */
    private fun updateKeyLegend() {
        binding.keyLegend.beVisibleIf(config.dpadShowKeyHints)
        val color = getProperTextColor()
        binding.starLegend.setTextColor(color)
        binding.poundLegend.setTextColor(color)
        binding.starLegend.text = keyLegend("*", getDecimalSeparator(), getString(R.string.dpad_star_decimal))
        binding.poundLegend.text = keyLegend("#", "±", "+/−")
        binding.keyDiamond.invalidate()
    }

    /** "* ." with the key in the accent color, and under it in words. */
    private fun keyLegend(key: String, types: String, words: String) = SpannableStringBuilder().apply {
        append(key, StyleSpan(Typeface.BOLD), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(ForegroundColorSpan(getProperPrimaryColor()), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        append("  ")
        append(types, StyleSpan(Typeface.BOLD), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(RelativeSizeSpan(LEGEND_KEY_SIZE), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        append("\n")
        append(words)
    }

    /** The bar at the bottom always says what the soft keys and the centre key do right now. */
    private fun updateKeyLabels() {
        val keys = binding.mainSoftKeys
        when {
            binding.symbolPalette.isShowing -> keys.setLabels(0, R.string.dpad_key_insert, R.string.dpad_key_close)
            currentTab == TAB_CONVERTER -> keys.setLabels(R.string.dpad_key_menu, R.string.dpad_key_open, R.string.dpad_key_back)
            currentTab == TAB_SETTINGS -> keys.setLabels(R.string.dpad_key_menu, R.string.dpad_key_select, R.string.dpad_key_back)
            isBrowsingHistory -> keys.setLabels(R.string.dpad_key_menu, R.string.dpad_key_use, R.string.dpad_key_back)
            else -> keys.setLabels(R.string.dpad_key_menu, R.string.dpad_key_equals, R.string.dpad_key_clear)
        }
    }

    private fun showTab(tab: Int) {
        okHold.cancel()
        equalsPress.cancel()
        menuPress.cancel()
        cancelClockFreePresses()
        currentTab = tab
        binding.mainHolder.beVisibleIf(tab == TAB_CALCULATOR)
        binding.unitTypesPage.root.beVisibleIf(tab == TAB_CONVERTER)
        binding.settingsPage.root.beVisibleIf(tab == TAB_SETTINGS)
        binding.mainToolbar.setTitle(TAB_TITLES[tab])
        updateKeyLegend()
        updateKeyLabels()
        // Viewing another tab does not commit a recalled formula or discard the original draft.
        focusCurrentTab()
    }

    private fun focusCurrentTab(resetConverter: Boolean = true) {
        binding.root.post {
            when (currentTab) {
                TAB_CONVERTER -> unitTypesPage.focus(resetConverter)
                TAB_SETTINGS -> settingsPage.focus()
                // the calculator takes all keys itself, nothing on it is focused
                else -> currentFocus?.clearFocus()
            }
        }
    }

    /**
     * Keys of the converter and settings tabs: OK opens a row on release (held: the row's long-click, none so far, and
     * the release does nothing), ↑/↓ go one row at a time and scroll the page where no row is near.
     */
    private fun dispatchOtherTabKey(event: KeyEvent): Boolean {
        val focused = currentFocus
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 && !isMenuShortcut(event.keyCode)) menuPress.cancel()
        if (okHold.handle(event, focused) || focused?.enclosingPage()?.pageStep(event) == true) {
            return true
        }
        val isUp = event.action == KeyEvent.ACTION_UP && !event.isCanceled
        return when (event.keyCode) {
            // the right soft key does the same as Back here
            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_SOFT_RIGHT -> {
                if (isUp) showTab(TAB_CALCULATOR)
                true
            }

            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SOFT_LEFT -> {
                val key = OkKey(event.keyCode, event.deviceId, event.downTime)
                val isDown = event.action == KeyEvent.ACTION_DOWN
                if (menuPress.accept(key, isDown, event.action == KeyEvent.ACTION_UP, event.repeatCount, event.isCanceled)) showMenu()
                true
            }

            // nothing beside the rows
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> true
            else -> super.dispatchKeyEvent(event)
        }
    }

    private fun saveInput() {
        config.dpadExpression = input.expression
        config.dpadExpressionIsResult = input.isResult
    }

    // Back is handled as a key on purpose (it deletes), predictive back is off in the manifest
    @SuppressLint("GestureBackNavigation")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isFirstDown = isDown && event.repeatCount == 0
        // popups and dialogs open on key up: one opened on key down would get the key up and stop reacting to keys
        val isRelease = event.action == KeyEvent.ACTION_UP

        if (binding.symbolPalette.isShowing) {
            equalsPress.cancel()
            menuPress.cancel()
            cancelClockFreePresses()
            return binding.symbolPalette.onKey(event)
        }

        if (currentTab != TAB_CALCULATOR) {
            return dispatchOtherTabKey(event)
        }

        val key = OkKey(event.keyCode, event.deviceId, event.downTime)
        if (isFirstDown) {
            if (key.code != KeyEvent.KEYCODE_POUND) poundPress.cancel()
            if (key.code != KeyEvent.KEYCODE_BACK) backPress.cancel()
            if (!isMenuShortcut(key.code)) menuPress.cancel()
        }

        // The green Call key is near the digits; it remains an equals shortcut.
        if (isEqualsShortcut(event.keyCode)) {
            if (equalsPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                binding.keyDiamond.light(KeyDiamond.Key.CENTER)
                if (isBrowsingHistory) useHistoryEntry() else calculate()
            }
            return true
        }
        if (isFirstDown) equalsPress.cancel()

        when (val keyCode = event.keyCode) {
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                if (isFirstDown) edit { input.digit(keyCode - KeyEvent.KEYCODE_0) }
            }

            in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> {
                if (isFirstDown) edit { input.digit(keyCode - KeyEvent.KEYCODE_NUMPAD_0) }
            }

            KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_PERIOD, KeyEvent.KEYCODE_COMMA, KeyEvent.KEYCODE_NUMPAD_DOT,
            KeyEvent.KEYCODE_NUMPAD_COMMA -> {
                if (isFirstDown) edit { input.decimalPoint() }
            }

            KeyEvent.KEYCODE_POUND -> when (poundPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                // The palette appears while '#' is held and ignores the corresponding release.
                Result.HOLD -> showMoreFunctions()
                Result.TAP -> edit { input.toggleSign() }
                Result.NONE -> Unit
            }

            KeyEvent.KEYCODE_BACK -> when (backPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) {
                Result.HOLD -> edit { input.clear() }
                Result.TAP -> when {
                    isBrowsingHistory -> leaveHistory()
                    input.isEmpty -> finish()
                    else -> edit { input.backspace() }
                }
                Result.NONE -> Unit
            }

            KeyEvent.KEYCODE_DEL -> {
                if (isDown) edit { input.backspace() }
            }

            // the right soft key clears the input (AC), like holding Back; in the history it goes back to the input
            KeyEvent.KEYCODE_SOFT_RIGHT -> {
                if (isFirstDown) if (isBrowsingHistory) leaveHistory() else edit { input.clear() }
            }

            KeyEvent.KEYCODE_DPAD_UP -> when {
                isBrowsingHistory -> if (isDown) moveInHistory(-1)
                // a calculation can't start with +: the paper tape above opens instead
                input.isEmpty && historyAdapter.itemCount > 0 -> if (isFirstDown) moveInHistory(-1)
                else -> if (isFirstDown) arrow(KeyDiamond.Key.UP, ExpressionEvaluator.PLUS)
            }

            KeyEvent.KEYCODE_DPAD_DOWN -> when {
                isBrowsingHistory -> if (isDown) moveInHistory(1)
                else -> if (isFirstDown) arrow(KeyDiamond.Key.DOWN, ExpressionEvaluator.MINUS)
            }

            KeyEvent.KEYCODE_DPAD_LEFT -> if (isFirstDown) arrow(KeyDiamond.Key.LEFT, ExpressionEvaluator.DIVIDE)
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (isFirstDown) arrow(KeyDiamond.Key.RIGHT, ExpressionEvaluator.TIMES)

            // the Flip 2 has no Menu key, the left soft key opens the menu instead
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SOFT_LEFT -> {
                if (menuPress.accept(key, isDown, isRelease, event.repeatCount, event.isCanceled)) showMenu()
            }

            // a hardware keyboard (emulator)
            KeyEvent.KEYCODE_PLUS, KeyEvent.KEYCODE_NUMPAD_ADD -> if (isFirstDown) edit { input.typeOperator(ExpressionEvaluator.PLUS) }
            KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_NUMPAD_SUBTRACT -> if (isFirstDown) edit { input.typeOperator(ExpressionEvaluator.MINUS) }
            KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> if (isFirstDown) edit { input.typeOperator(ExpressionEvaluator.TIMES) }
            KeyEvent.KEYCODE_SLASH, KeyEvent.KEYCODE_NUMPAD_DIVIDE -> if (isFirstDown) edit { input.typeOperator(ExpressionEvaluator.DIVIDE) }

            else -> return super.dispatchKeyEvent(event)
        }
        return true
    }

    /** An arrow key types its operator; in the history → and ← go on calculating with the entry shown. */
    private fun arrow(key: KeyDiamond.Key, operator: Char) {
        binding.keyDiamond.light(key)
        edit { input.arrowOperator(operator) }
    }

    private val isBrowsingHistory get() = historyBrowse.snapshot != null

    /** OK on an entry: its calculation is in the input now, to be changed or computed again. */
    private fun useHistoryEntry() {
        stopBrowsingHistory()
        render()
    }

    /** Back in the history: what was typed before is there again. */
    private fun leaveHistory() {
        input = historyBrowse.leave() ?: return
        historyAdapter.selectedPosition = RecyclerView.NO_POSITION
        errorState = null
        render()
    }

    private fun cancelClockFreePresses() {
        poundPress.cancel()
        backPress.cancel()
    }

    /** A real edit leaves the history. Rejected input can still clear an error and redraw. */
    private fun edit(change: () -> Unit) {
        if (historyBrowse.applyEdit(input, change)) historyAdapter.selectedPosition = RecyclerView.NO_POSITION
        errorState = null
        if (config.vibrateOnButtonPress) {
            binding.root.performHapticFeedback()
        }
        render()
    }

    private fun render() {
        val primary = getProperPrimaryColor()
        updateKeyLabels()
        // kept right away: the app can be closed without a pause (killed, updated) and opens with it again
        saveInput()
        // a single number (a result) gets smaller rather than broken in two, a long calculation may take two lines
        expressionAutofit.setMaxLines(if (input.hasOperation()) 2 else 1)
        if (input.isEmpty) {
            binding.expression.text = "0"
            binding.expression.alpha = if (shomerLook().light) EMPTY_ALPHA_ON_LIGHT else EMPTY_ALPHA
        } else {
            binding.expression.text = ExpressionDisplay.format(input.expression, primary)
            binding.expression.alpha = 1f
        }

        // below the expression only an error after OK, the result itself replaces the expression
        errorState = errorState?.takeIf { it.matches(input) }
        val error = when (errorState?.reason) {
            Reason.DIVISION_BY_ZERO -> R.string.formula_divide_by_zero_error
            Reason.TOO_BIG -> R.string.dpad_error_too_big
            Reason.INVALID -> R.string.dpad_error_invalid
            null -> null
        }
        binding.preview.beVisibleIf(error != null)
        binding.preview.text = error?.let { getString(it) }.orEmpty()
        binding.preview.setTextColor(dpadCancelRed())
    }

    private fun calculate() {
        stopBrowsingHistory()
        try {
            val entry = input.evaluate() ?: return
            errorState = null
            if (config.vibrateOnButtonPress) {
                binding.root.performHapticFeedback()
            }
            addToHistory(entry.first, entry.second)
        } catch (e: EvaluationException) {
            errorState = CalculatorErrorState.record(e.reason, input)
        }
        render()
    }

    /** ↑ older, ↓ newer: the entry's calculation shows in the input, OK keeps it there. */
    private fun moveInHistory(step: Int) {
        val target = historyTarget(historyAdapter.itemCount, historyAdapter.selectedPosition, step) ?: return

        when {
            target == RecyclerView.NO_POSITION -> {
                // past the newest one: back to what was typed before
                input = historyBrowse.leave() ?: return
                historyAdapter.selectedPosition = RecyclerView.NO_POSITION
            }

            else -> {
                val entry = historyAdapter.getItem(target) ?: return
                val id = entry.id ?: return
                historyBrowse.select(id, input)
                historyAdapter.selectedPosition = target
                binding.historyList.smoothScrollToPosition(target)
                input.load(entry.formula)
            }
        }
        errorState = null
        render()
    }

    private fun stopBrowsingHistory() {
        historyBrowse.discard()
        historyAdapter.selectedPosition = RecyclerView.NO_POSITION
    }

    private fun loadHistory(scrollToEnd: Boolean = true) {
        val generation = historyLoads.incrementAndGet()
        CalculatorDatabase.enqueueHistory {
            // the newest come first from the database, the screen shows them like a paper tape: newest at the bottom
            val items = calculatorDB.getHistory().reversed()
            Handler(Looper.getMainLooper()).post {
                if (isDestroyed || generation != historyLoads.get()) {
                    return@post
                }
                val selected = historyBrowse.positionIn(items.map { it.id })
                historyAdapter.setItems(items, selected ?: RecyclerView.NO_POSITION)
                binding.historyList.beVisibleIf(items.isNotEmpty())
                binding.historyPlaceholder.beVisibleIf(items.isEmpty())
                when {
                    selected == RecyclerView.NO_POSITION -> historyBrowse.leave()?.let { draft ->
                        input = draft
                        render()
                    }
                    selected != null -> {
                        val formula = items[selected].formula
                        if (input.expression != formula || input.isResult) {
                            input.load(formula)
                            render()
                        }
                        binding.historyList.scrollToPosition(selected)
                    }
                    scrollToEnd && items.isNotEmpty() -> binding.historyList.scrollToPosition(items.size - 1)
                }
            }
        }
    }

    private fun addToHistory(formula: String, result: String) {
        // the same calculation again (an entry picked from the history) isn't listed twice in a row
        val newest = historyAdapter.getItem(historyAdapter.itemCount - 1)
        if (newest?.formula == formula && newest.result == result) {
            return
        }

        if (!CalculatorDatabase.ownsHistory(historyOwner)) return
        CalculatorDatabase.enqueueHistory {
            calculatorDB.insertOrUpdate(History(id = null, formula = formula, result = result, timestamp = System.currentTimeMillis()))
            loadHistory()
        }
    }

    /** The history is kept only while the app is open. */
    private fun clearStoredHistory() {
        val context = applicationContext
        CalculatorDatabase.enqueueHistory {
            context.calculatorDB.deleteHistory()
            if (!isDestroyed) {
                loadHistory()
            }
        }
    }

    private fun clearHistory() {
        val owner = historyOwner
        ConfirmationDialog(this, getString(R.string.dpad_clear_history_question)) {
            if (!CalculatorDatabase.ownsHistory(owner) || isFinishing || isDestroyed) return@ConfirmationDialog
            CalculatorDatabase.enqueueHistory {
                calculatorDB.deleteHistory()
                loadHistory()
                runOnUiThread { toast(R.string.history_cleared) }
            }
        }
    }

    /** Hold '#': all operators and functions as square tiles laid out like the keypad, picked by digit or OK. */
    private fun showMoreFunctions() {
        cancelClockFreePresses()
        val symbols = listOf(
            SymbolPalette.Symbol("+", 1) { input.typeOperator(ExpressionEvaluator.PLUS) },
            SymbolPalette.Symbol("−", 2) { input.typeOperator(ExpressionEvaluator.MINUS) },
            SymbolPalette.Symbol("×", 3) { input.typeOperator(ExpressionEvaluator.TIMES) },
            SymbolPalette.Symbol("÷", 4) { input.typeOperator(ExpressionEvaluator.DIVIDE) },
            SymbolPalette.Symbol("^", 5) { input.power() },
            SymbolPalette.Symbol("√", 6) { input.root() },
            SymbolPalette.Symbol("(", 7) { input.openParenthesis() },
            SymbolPalette.Symbol(")", 8) { input.closeParenthesis() },
            SymbolPalette.Symbol("%", 9) { input.percent() },
            SymbolPalette.Symbol("±", 0) { input.toggleSign() }
        )
        if (currentTab != TAB_CALCULATOR) {
            showTab(TAB_CALCULATOR)
        }
        // the bar with the soft keys stays in sight under the palette
        binding.symbolPalette.layoutParams = (binding.symbolPalette.layoutParams as ViewGroup.MarginLayoutParams).apply {
            bottomMargin = binding.mainPageHolder.bottom - binding.mainSoftKeys.root.top - binding.mainPageHolder.top
        }
        binding.symbolPalette.show(symbols) { edit { it.action() } }
        updateKeyLabels()
    }

    /** The result shown after OK, or what the calculation typed so far gives. */
    private fun currentValue(): String? {
        val value = input.valueForCopy() ?: return null
        // as it's pasted elsewhere (an SMS…): the phone's decimal separator, no grouping spaces, a plain minus
        return value.removeSuffix(".").replace(ExpressionEvaluator.MINUS, '-').replace(".", getDecimalSeparator())
    }

    private fun copyResult() {
        currentValue()?.let { copyToClipboard(it) }
    }

    /** "Použiť v kalkulačke" in a converter: the converted value comes here like a result, ready to compute with. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        conversionHandoff(restoring = false) { intent.getStringExtra(EXTRA_VALUE) }?.let(::useInCalculator)
    }

    /** A converted value (expression text) as a result on the calculator tab, ready to compute with. */
    private fun useInCalculator(result: CalculatorInput) {
        stopBrowsingHistory()
        errorState = null
        input = result
        showTab(TAB_CALCULATOR)
        render()
    }

    private fun showMenu() {
        val hasHistory = historyAdapter.itemCount > 0
        val items = buildList<Pair<Int, () -> Unit>> {
            if (currentTab == TAB_CALCULATOR) {
                if (hasHistory && !isBrowsingHistory) add(R.string.dpad_history to { moveInHistory(-1) })
                add(R.string.dpad_more_functions to ::showMoreFunctions)
                if (currentValue() != null) add(R.string.dpad_copy_result to ::copyResult)
            }
            TAB_TITLES.forEachIndexed { tab, title ->
                if (tab != currentTab) add(title to { showTab(tab) })
            }
            if (currentTab == TAB_CALCULATOR && hasHistory) add(R.string.dpad_clear_history to ::clearHistory)
        }

        dpadPopupMenu(binding.mainToolbar).apply {
            items.forEachIndexed { index, (title, _) -> menu.add(0, index, index, title) }
            setOnMenuItemClickListener {
                items[it.itemId].second()
                true
            }
            show()
        }
    }

    companion object {
        const val EXTRA_VALUE = "dpad_value"
        private const val TAB_CALCULATOR = 0
        private const val TAB_CONVERTER = 1
        private const val TAB_SETTINGS = 2
        private const val CURRENT_TAB = "current_tab"
        private const val HISTORY_BROWSE = "history_browse"
        private const val HISTORY_ENTRY = "entry"
        private const val EDITOR_ERROR = "editor_error"
        private const val ERROR_REASON = "reason"
        private const val ERROR_EXPRESSION = "expression"
        private const val ERROR_WAS_RESULT = "was_result"
        private const val HISTORY_DRAFT = "draft"
        private const val HISTORY_DRAFT_RESULT = "draft_is_result"
        private val TAB_TITLES = listOf(
            R.string.app_launcher_name,
            R.string.unit_converter,
            org.fossify.commons.R.string.settings
        )

        private const val MIN_EXPRESSION_TEXT_SIZE = 20f
        private const val LEGEND_KEY_SIZE = 1.35f
        private const val EMPTY_ALPHA = 0.4f
        private const val EMPTY_ALPHA_ON_LIGHT = 0.65f
    }
}
