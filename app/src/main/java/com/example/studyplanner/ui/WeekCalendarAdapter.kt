package com.example.studyplanner2.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.studyplanner2.R
import com.example.studyplanner2.databinding.ItemDayBinding

data class DayItem(
    val dayName: String,
    val dayNumber: String,
    val dateKey: String
)

class WeekCalendarAdapter(
    private val days: List<DayItem>,
    private var selectedIndex: Int = 0,
    private val onDaySelected: (DayItem) -> Unit
) : RecyclerView.Adapter<WeekCalendarAdapter.DayViewHolder>() {

    inner class DayViewHolder(val binding: ItemDayBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemDayBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        val totalSpacingPx = (6 * 6 * parent.context.resources.displayMetrics.density).toInt()
        val itemWidth = (parent.measuredWidth - totalSpacingPx) / 7
        if (itemWidth > 0) {
            binding.root.layoutParams = RecyclerView.LayoutParams(
                itemWidth,
                binding.root.layoutParams.height
            ).apply {
                marginEnd = (6 * parent.context.resources.displayMetrics.density).toInt()
            }
        }
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val day = days[position]
        val isSelected = position == selectedIndex
        val ctx = holder.itemView.context

        holder.binding.apply {
            tvDayName.text = day.dayName
            tvDayNumber.text = day.dayNumber
            dayContainer.isSelected = isSelected

            val textColor = if (isSelected) R.color.primary_blue else R.color.text_primary
            tvDayNumber.setTextColor(ContextCompat.getColor(ctx, textColor))

            root.setOnClickListener {
                val old = selectedIndex
                selectedIndex = holder.adapterPosition
                notifyItemChanged(old)
                notifyItemChanged(selectedIndex)
                onDaySelected(day)
            }
        }
    }

    override fun getItemCount(): Int = days.size
}