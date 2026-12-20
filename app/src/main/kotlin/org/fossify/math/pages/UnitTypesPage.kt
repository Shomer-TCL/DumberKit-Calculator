package org.fossify.math.pages

import android.content.Intent
import android.view.LayoutInflater
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.updateTextColors
import org.fossify.math.activities.SimpleActivity
import org.fossify.math.activities.UnitConverterActivity
import org.fossify.math.databinding.ItemUnitTypeBinding
import org.fossify.math.databinding.PageUnitTypesBinding
import org.fossify.math.helpers.applyDpadFocusHighlight
import org.fossify.math.helpers.converters.Converter

/** The "Prevodník" tab: length, area, volume… as a list, ↑/↓ and OK. */
class UnitTypesPage(private val activity: SimpleActivity, private val binding: PageUnitTypesBinding) {
    private val rows = ArrayList<ItemUnitTypeBinding>()
    private var lastFocusedIndex = 0

    init {
        Converter.ALL.forEachIndexed { index, converter ->
            val row = ItemUnitTypeBinding.inflate(LayoutInflater.from(activity), binding.unitTypesHolder, false)
            row.unitTypeIcon.setImageResource(converter.imageResId)
            row.unitTypeLabel.setText(converter.nameResId)
            row.root.applyDpadFocusHighlight()
            row.root.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) lastFocusedIndex = index
            }
            row.root.setOnClickListener { openConverter(index) }
            binding.unitTypesHolder.addView(row.root)
            rows.add(row)
        }
    }

    fun refresh() {
        activity.updateTextColors(binding.unitTypesHolder)
        rows.forEach { it.unitTypeIcon.applyColorFilter(activity.getProperPrimaryColor()) }
    }

    /** Start at the top on tab entry, but return to the selected category after opening its converter. */
    fun focus(reset: Boolean) {
        if (reset) {
            lastFocusedIndex = 0
            binding.unitTypesScrollview.scrollTo(0, 0)
        }
        rows.getOrNull(lastFocusedIndex)?.root?.requestFocusFromTouch()
    }

    private fun openConverter(index: Int) {
        Intent(activity, UnitConverterActivity::class.java).apply {
            putExtra(UnitConverterActivity.EXTRA_CONVERTER_ID, index)
            activity.startActivity(this)
        }
    }
}
