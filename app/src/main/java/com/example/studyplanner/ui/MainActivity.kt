package com.example.studyplanner.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyplanner.R
import com.example.studyplanner.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: StudyViewModel by viewModels()
    private lateinit var sessionAdapter: SessionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHeaderAndWeekStrip()
        setupSessionList()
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
        val density = resources.displayMetrics.density
        val gapPx = (4 * density).toInt()
        val heightPx = (68 * density).toInt()

        val pillViews = mutableListOf<View>()
        val dayNumViews = mutableListOf<TextView>()
        val dateKeys = mutableListOf<String>()
        var todayIndex = 0

        for (i in 0 until 7) {
            val key = keyFmt.format(cal.time)
            if (key == todayKey) todayIndex = i
            dateKeys.add(key)

            val itemView = layoutInflater.inflate(R.layout.item_day, binding.llWeekDays, false)
            val params = LinearLayout.LayoutParams(0, heightPx, 1f).apply {
                if (i < 6) marginEnd = gapPx
            }
            itemView.layoutParams = params

            val tvName = itemView.findViewById<TextView>(R.id.tvDayName)
            val tvNum = itemView.findViewById<TextView>(R.id.tvDayNumber)
            tvName.text = dayNameFmt.format(cal.time)
            tvNum.text = dayNumFmt.format(cal.time)

            pillViews.add(itemView)
            dayNumViews.add(tvNum)
            binding.llWeekDays.addView(itemView)

            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        fun highlightDay(selectedIdx: Int) {
            for (idx in 0 until 7) {
                val selected = idx == selectedIdx
                pillViews[idx].isSelected = selected
                val colorRes = if (selected) R.color.primary_blue else R.color.text_primary
                dayNumViews[idx].setTextColor(ContextCompat.getColor(this, colorRes))
            }
            viewModel.selectDate(dateKeys[selectedIdx])
        }

        for (i in 0 until 7) {
            pillViews[i].setOnClickListener { highlightDay(i) }
        }

        highlightDay(todayIndex)
    }

    private fun setupSessionList() {
        sessionAdapter = SessionAdapter { session ->
            viewModel.toggleSessionComplete(session)
        }
        binding.rvSessions.layoutManager = LinearLayoutManager(this)
        binding.rvSessions.adapter = sessionAdapter
    }

    private fun observeData() {
        viewModel.sessionsForSelectedDate.observe(this) { sessions ->
            sessionAdapter.submitList(sessions)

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
                val diffMillis = countdown.examDateMillis - System.currentTimeMillis()
                val daysLeft = maxOf(0, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1)
                binding.tvDaysLeft.text = daysLeft.toString()
                binding.tvExamTitle.text = "days until your ${countdown.subject} exam"
                binding.tvExamDate.text = countdown.formattedDate
            }
        }
    }

    private fun formatHours(mins: Int): String {
        return if (mins % 60 == 0) "${mins / 60}"
        else String.format(Locale.ENGLISH, "%.1f", mins / 60.0)
    }
}