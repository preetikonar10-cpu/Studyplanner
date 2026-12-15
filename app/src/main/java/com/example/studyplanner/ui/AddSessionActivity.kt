package com.example.studyplanner2.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studyplanner2.R
import com.example.studyplanner2.data.model.ExamCountdown
import com.example.studyplanner2.data.model.StudySession
import com.example.studyplanner2.databinding.ActivityAddSessionBinding
import java.text.SimpleDateFormat
import java.util.*

class AddSessionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddSessionBinding
    private val viewModel: StudyViewModel by viewModels()

    private val sessionCal = Calendar.getInstance()
    private var examCal: Calendar? = null
    private var selectedDuration = 60
    private var selectedType = "NEW TOPIC"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val pad = (20 * resources.displayMetrics.density).toInt()
            v.setPadding(pad, bars.top + pad / 2, pad, bars.bottom + pad / 2)
            insets
        }

        setupDropdown()
        setupDateAndTimePickers()
        setupChips()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSavePlan.setOnClickListener { saveStudySession() }
    }

    private fun setupDropdown() {
        val subjects = listOf("Maths", "Physics", "Programming", "Chemistry", "Biology", "English")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, subjects)
        binding.actvSubject.setAdapter(adapter)
    }

    private fun setupDateAndTimePickers() {
        val shortDateFmt = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH)

        binding.tvPickDate.text = shortDateFmt.format(sessionCal.time)
        binding.tvPickTime.text = timeFmt.format(sessionCal.time)

        binding.tvPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    sessionCal.set(year, month, day)
                    binding.tvPickDate.text = shortDateFmt.format(sessionCal.time)
                },
                sessionCal.get(Calendar.YEAR),
                sessionCal.get(Calendar.MONTH),
                sessionCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.tvPickTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    sessionCal.set(Calendar.HOUR_OF_DAY, hour)
                    sessionCal.set(Calendar.MINUTE, minute)
                    binding.tvPickTime.text = timeFmt.format(sessionCal.time)
                },
                sessionCal.get(Calendar.HOUR_OF_DAY),
                sessionCal.get(Calendar.MINUTE),
                false
            ).show()
        }

        binding.tvPickExamDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    cal.set(year, month, day, 23, 59)
                    examCal = cal
                    binding.tvPickExamDate.text = shortDateFmt.format(cal.time)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupChips() {
        val durationChips = listOf(binding.chip30, binding.chip45, binding.chip60)
        selectPill(binding.chip60, durationChips)

        binding.chip30.setOnClickListener {
            selectedDuration = 30
            selectPill(binding.chip30, durationChips)
        }
        binding.chip45.setOnClickListener {
            selectedDuration = 45
            selectPill(binding.chip45, durationChips)
        }
        binding.chip60.setOnClickListener {
            selectedDuration = 60
            selectPill(binding.chip60, durationChips)
        }

        val typeChips = listOf(binding.chipNewTopic, binding.chipRevision, binding.chipAssignment)
        selectPill(binding.chipNewTopic, typeChips)

        binding.chipNewTopic.setOnClickListener {
            selectedType = "NEW TOPIC"
            selectPill(binding.chipNewTopic, typeChips)
        }
        binding.chipRevision.setOnClickListener {
            selectedType = "REVISION"
            selectPill(binding.chipRevision, typeChips)
        }
        binding.chipAssignment.setOnClickListener {
            selectedType = "ASSIGNMENT"
            selectPill(binding.chipAssignment, typeChips)
        }
    }

    private fun selectPill(selected: TextView, all: List<TextView>) {
        all.forEach { pill ->
            val active = pill == selected
            pill.isSelected = active
            val color = if (active) R.color.primary_blue else R.color.text_primary
            pill.setTextColor(ContextCompat.getColor(this, color))
        }
    }

    private fun saveStudySession() {
        val subject = binding.actvSubject.text.toString().trim()
        val topic = binding.etTopic.text.toString().trim()

        if (subject.isEmpty() || topic.isEmpty()) {
            Toast.makeText(this, "Please enter subject and topic", Toast.LENGTH_SHORT).show()
            return
        }

        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val startFmt = SimpleDateFormat("h:mm", Locale.ENGLISH)
        val endFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH)

        val endCal = (sessionCal.clone() as Calendar).apply {
            add(Calendar.MINUTE, selectedDuration)
        }
        val timeRange = "${startFmt.format(sessionCal.time)} - ${endFmt.format(endCal.time)}"

        val session = StudySession(
            subject = subject,
            topic = topic,
            dateKey = keyFmt.format(sessionCal.time),
            timeRange = timeRange,
            durationMinutes = selectedDuration,
            type = selectedType
        )
        viewModel.insertSession(session)

        examCal?.let { exam ->
            val fullDateFmt = SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH)
            viewModel.updateCountdown(
                ExamCountdown(
                    subject = subject,
                    examDateMillis = exam.timeInMillis,
                    formattedDate = fullDateFmt.format(exam.time)
                )
            )
        }

        finish()
    }
}