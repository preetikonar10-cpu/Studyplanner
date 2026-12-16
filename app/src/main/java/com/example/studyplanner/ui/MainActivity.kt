package com.example.studyplanner.ui

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.studyplanner.R
import com.example.studyplanner.data.model.StudySession
import com.example.studyplanner.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: StudyViewModel by viewModels()

    private val dayNumViews = mutableListOf<TextView>()
    private val dateKeys = mutableListOf<String>()
    private var selectedDayIndex = 0
    private var examDateKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHeaderAndWeekStrip()
        observeData()

        binding.btnAddSession.setOnClickListener {
            startActivity(Intent(this, AddSessionActivity::class.java))
        }
    }

    private fun setupHeaderAndWeekStrip() {
        val today = Calendar.getInstance()
        val headerFmt = SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH)
        binding.tvCurrentDate.text = headerFmt.format(today.time).uppercase()

        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val dayNameFmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val dayNumFmt = SimpleDateFormat("d", Locale.ENGLISH)
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val todayKey = keyFmt.format(today.time)

        binding.llWeekDays.removeAllViews()
        dayNumViews.clear()
        dateKeys.clear()

        for (i in 0 until 7) {
            val key = keyFmt.format(cal.time)
            if (key == todayKey) selectedDayIndex = i
            dateKeys.add(key)

            val itemView = layoutInflater.inflate(R.layout.item_day, binding.llWeekDays, false)
            itemView.layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )

            val tvName = itemView.findViewById<TextView>(R.id.tvDayName)
            val tvNum = itemView.findViewById<TextView>(R.id.tvDayNumber)
            tvName.text = dayNameFmt.format(cal.time)
            tvNum.text = dayNumFmt.format(cal.time)

            dayNumViews.add(tvNum)
            binding.llWeekDays.addView(itemView)

            itemView.setOnClickListener {
                selectedDayIndex = i
                refreshWeekCircles()
                viewModel.selectDate(dateKeys[i])
            }

            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        refreshWeekCircles()
        viewModel.selectDate(dateKeys[selectedDayIndex])
    }

    private fun refreshWeekCircles() {
        for (idx in 0 until 7) {
            val tvNum = dayNumViews[idx]
            val isSelected = idx == selectedDayIndex
            val isExamDay = dateKeys[idx] == examDateKey

            tvNum.isSelected = isSelected
            tvNum.isActivated = !isSelected && isExamDay

            if (isSelected) {
                tvNum.setTextColor(Color.WHITE)
            } else {
                tvNum.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            }
        }
    }

    private fun observeData() {
        viewModel.sessionsForSelectedDate.observe(this) { sessions ->
            showSessionsList(sessions)

            val totalMins = sessions.sumOf { it.durationMinutes }
            val completedMins = sessions.filter { it.isCompleted }.sumOf { it.durationMinutes }

            val totalHours = formatHours(totalMins)
            val completedHours = formatHours(completedMins)
            binding.tvGoalProgress.text = "$completedHours of $totalHours hours completed"

            val percent = if (totalMins > 0) (completedMins * 100) / totalMins else 0
            binding.pbGoal.progress = percent
        }

        viewModel.examCountdown.observe(this) { countdown ->
            if (countdown != null) {
                binding.cardCountdown.visibility = View.VISIBLE
                val diffMillis = countdown.examDateMillis - System.currentTimeMillis()
                val daysLeft = maxOf(0, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1)
                binding.tvDaysLeft.text = daysLeft.toString()
                binding.tvExamTitle.text = "days until your ${countdown.subject} exam"
                binding.tvExamDate.text = countdown.formattedDate

                val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                examDateKey = keyFmt.format(Date(countdown.examDateMillis))
                refreshWeekCircles()
            } else {
                binding.cardCountdown.visibility = View.GONE
                examDateKey = null
                refreshWeekCircles()
            }
        }
    }

    private fun showSessionsList(sessions: List<StudySession>) {
        binding.llSessions.removeAllViews()

        for (session in sessions) {
            val card = layoutInflater.inflate(R.layout.item_study_session, binding.llSessions, false)

            val tvSubject = card.findViewById<TextView>(R.id.tvSubject)
            val tvTypeBadge = card.findViewById<TextView>(R.id.tvTypeBadge)
            val tvTopic = card.findViewById<TextView>(R.id.tvTopic)
            val tvDuration = card.findViewById<TextView>(R.id.tvDuration)
            val tvTimeRange = card.findViewById<TextView>(R.id.tvTimeRange)
            val cbCompleted = card.findViewById<CheckBox>(R.id.cbCompleted)

            tvSubject.text = session.subject.uppercase()
            tvTopic.text = session.topic
            tvDuration.text = "${session.durationMinutes} min"
            tvTimeRange.text = session.timeRange
            tvTypeBadge.text = session.type.uppercase()

            when (session.type.uppercase()) {
                "REVISION" -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(this, R.color.badge_rev_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.badge_rev_text))
                }
                "ASSIGNMENT" -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(this, R.color.badge_ass_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.badge_ass_text))
                }
                else -> {
                    tvTypeBadge.backgroundTintList = ContextCompat.getColorStateList(this, R.color.badge_new_bg)
                    tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.badge_new_text))
                }
            }

            cbCompleted.isChecked = session.isCompleted
            if (session.isCompleted) {
                tvTopic.paintFlags = tvTopic.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                card.alpha = 0.65f
            }

            cbCompleted.setOnCheckedChangeListener { _, _ ->
                viewModel.toggleSessionComplete(session)
            }

            binding.llSessions.addView(card)
        }
    }

    private fun formatHours(mins: Int): String {
        return if (mins % 60 == 0) "${mins / 60}"
        else String.format(Locale.ENGLISH, "%.1f", mins / 60.0)
    }
}