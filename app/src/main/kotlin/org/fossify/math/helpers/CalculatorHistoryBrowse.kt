package org.fossify.math.helpers

/** Keep the original input separate from the recalled paper-tape entry. */
internal class CalculatorHistoryBrowse {
    data class Snapshot(val id: Long, val draft: String, val draftIsResult: Boolean)

    var snapshot: Snapshot? = null
        private set

    fun restore(saved: Snapshot?) {
        snapshot = saved
    }

    fun select(id: Long, input: CalculatorInput) {
        val draft = snapshot ?: Snapshot(id, input.expression, input.isResult)
        snapshot = draft.copy(id = id)
    }

    /** Null: not browsing; -1: selected entry disappeared. */
    fun positionIn(ids: List<Long?>): Int? = snapshot?.let { ids.indexOf(it.id) }

    fun leave(): CalculatorInput? {
        val saved = snapshot ?: return null
        snapshot = null
        return CalculatorInput(saved.draft, saved.draftIsResult)
    }

    /** A rejected edit leaves both the recalled entry and the draft intact. */
    fun applyEdit(input: CalculatorInput, change: () -> Unit): Boolean {
        val oldText = input.expression
        val oldResult = input.isResult
        change()
        if (input.expression == oldText && input.isResult == oldResult) return false
        discard()
        return true
    }

    fun discard() {
        snapshot = null
    }
}
