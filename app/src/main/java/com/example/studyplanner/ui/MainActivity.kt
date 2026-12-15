package com.example.studyplanner2.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyplanner2.databinding.ActivityMainBinding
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

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val pad = (20 * resources.displayMetrics.density).toInt()
            v.setPadding(pad, bars.top + pad / 2, pad, bars.bottom + pad / 2)
            insets
        }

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

        val weekDays = mutableListOf<DayItem>()
        var todayIndex = 0
        for (i in 0 until 7) {
            val key = keyFmt.format(cal.time)
            if (key == todayKey) todayIndex = i
            weekDays.add(
                DayItem(
                    dayName = dayNameFmt.format(cal.time),
                    dayNumber = dayNumFmt.format(cal.time),
                    dateKey = key
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        binding.rvWeekDays.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvWeekDays.adapter = WeekCalendarAdapter(weekDays, todayIndex) { selectedDay ->
            viewModel.selectDate(selectedDay.dateKey)
        }

        viewModel.selectDate(weekDays[todayIndex].dateKey)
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