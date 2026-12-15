package com.example.studyplanner2.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.studyplanner2.R
import com.example.studyplanner2.data.model.StudySession
import com.example.studyplanner2.databinding.ItemStudySessionBinding

class SessionAdapter(
    private val onToggleComplete: (StudySession) -> Unit
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    private var items = listOf<StudySession>()

    fun submitList(list: List<StudySession>) {
        items = list
        notifyDataSetChanged()
    }

    inner class SessionViewHolder(val binding: ItemStudySessionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemStudySessionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context

        holder.binding.apply {
            tvSubject.text = item.subject.uppercase()
            tvTopic.text = item.topic
            tvDuration.text = "${item.durationMinutes} min"
            tvTimeRange.text = item.timeRange
            tvTypeBadge.text = item.type.uppercase()

            when (item.type.uppercase()) {
                "REVISION" -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(ctx, R.color.badge_rev_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(ctx, R.color.badge_rev_text))
                }
                "ASSIGNMENT" -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(ctx, R.color.badge_ass_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(ctx, R.color.badge_ass_text))
                }
                else -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(ctx, R.color.badge_new_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(ctx, R.color.badge_new_text))
                }
            }

            cbCompleted.setOnCheckedChangeListener(null)
            cbCompleted.isChecked = item.isCompleted
            tvTopic.paintFlags = if (item.isCompleted) {
                tvTopic.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTopic.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            root.alpha = if (item.isCompleted) 0.65f else 1.0f

            cbCompleted.setOnCheckedChangeListener { _, _ ->
                onToggleComplete(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}