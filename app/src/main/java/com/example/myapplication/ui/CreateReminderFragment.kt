package com.example.myapplication.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplication.data.Reminder
import com.example.myapplication.databinding.FragmentCreateReminderBinding
import com.example.myapplication.receiver.ReminderReceiver
import com.example.myapplication.viewmodel.ReminderViewModel
import java.util.Calendar

class CreateReminderFragment : Fragment() {

    private var _binding: FragmentCreateReminderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReminderViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonSaveReminder.setOnClickListener {
            saveReminder()
        }
    }

    private fun saveReminder() {
        val title = binding.editTextReminderTitle.text.toString()
        val description = binding.editTextReminderDesc.text.toString()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, binding.datePicker.year)
        calendar.set(Calendar.MONTH, binding.datePicker.month)
        calendar.set(Calendar.DAY_OF_MONTH, binding.datePicker.dayOfMonth)
        calendar.set(Calendar.HOUR_OF_DAY, binding.timePickerReminder.hour)
        calendar.set(Calendar.MINUTE, binding.timePickerReminder.minute)
        calendar.set(Calendar.SECOND, 0)

        // Ensure we don't schedule a reminder in the past
        if (calendar.before(Calendar.getInstance())) {
            Toast.makeText(context, "Cannot set reminder in the past", Toast.LENGTH_SHORT).show()
            return
        }

        val reminder = Reminder(
            title = title,
            description = description,
            timestamp = calendar.timeInMillis
        )

        viewModel.insert(reminder).invokeOnCompletion {
            scheduleReminder(calendar.timeInMillis, title, description)
        }
        findNavController().navigateUp()
    }

    private fun scheduleReminder(timeInMillis: Long, title: String, description: String) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), ReminderReceiver::class.java).apply {
            putExtra("REMINDER_TITLE", title)
            putExtra("REMINDER_DESC", description)
        }
        
        // Using a unique request code (e.g., based on timestamp) to allow multiple reminders
        val requestCode = (timeInMillis / 1000).toInt()
        
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
            // The Toast will be shown from the main thread before navigateUp() finishes
        } catch (e: SecurityException) {
            // Handle cases where SCHEDULE_EXACT_ALARM permission is not granted
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
