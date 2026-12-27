package org.fossify.math.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import org.fossify.math.theme.shomerLook
import org.fossify.math.databinding.ItemHistoryBinding
import org.fossify.math.helpers.ExpressionDisplay
import org.fossify.math.helpers.dpadSelected
import org.fossify.math.models.History

/** The calculations, oldest first; the one picked with ↑/↓ is framed (the list itself never takes the focus). */
class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {
    private var items: List<History> = emptyList()

    private var selection = RecyclerView.NO_POSITION
    var selectedPosition: Int
        get() = selection
        set(value) {
            val old = selection
            selection = value.takeIf { it in items.indices } ?: RecyclerView.NO_POSITION
            if (old == selection) return
            if (old in items.indices) notifyItemChanged(old)
            if (selection in items.indices) notifyItemChanged(selection)
        }

    @SuppressLint("NotifyDataSetChanged")
    fun setItems(newItems: List<History>, selected: Int = RecyclerView.NO_POSITION) {
        items = newItems
        selection = selected.takeIf { it in items.indices } ?: RecyclerView.NO_POSITION
        notifyDataSetChanged()
    }

    fun getItem(position: Int) = items.getOrNull(position)

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            val context = root.context
            val look = context.shomerLook()
            val isSelected = position == selectedPosition
            val textColor = if (isSelected) look.focusText else look.text
            val primary = if (isSelected) look.focusText else if (look.light) look.match else look.accent
            historyFormula.setTextColor(textColor)
            historyResult.setTextColor(textColor)
            historyFormula.alpha = if (isSelected) 1f else if (look.light) 0.85f else 0.7f
            historyFormula.text = ExpressionDisplay.format(item.formula, primary)
            historyResult.text = "= ${ExpressionDisplay.format(item.result)}"
            root.background = if (isSelected) context.dpadSelected() else null
        }
    }

    class ViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)
}
