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
import androidx.navigation.fragment.navArgs
import com.example.myapplication.data.Alarm
import com.example.myapplication.databinding.FragmentAlarmEditBinding
import com.example.myapplication.receiver.AlarmReceiver
import com.example.myapplication.viewmodel.AlarmViewModel
import java.util.Calendar

class AlarmEditFragment : Fragment() {

    private var _binding: FragmentAlarmEditBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlarmViewModel by viewModels()
    private val args: AlarmEditFragmentArgs by navArgs()
    private var currentAlarm: Alarm? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val alarmId = args.alarmId
        if (alarmId != -1) {
            binding.buttonDelete.visibility = View.VISIBLE
            viewModel.allAlarms.observe(viewLifecycleOwner) { alarms ->
                currentAlarm = alarms.find { it.id == alarmId }
                currentAlarm?.let { alarm ->
                    binding.timePicker.hour = alarm.hour
                    binding.timePicker.minute = alarm.minute
                    binding.editTextTitle.setText(alarm.title)
                }
            }
        }

        binding.buttonSave.setOnClickListener {
            saveAlarm()
        }

        binding.buttonDelete.setOnClickListener {
            deleteAlarm()
        }
    }

    private fun saveAlarm() {
        val hour = binding.timePicker.hour
        val minute = binding.timePicker.minute
        val title = binding.editTextTitle.text.toString()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        if (currentAlarm == null) {
            val newAlarm = Alarm(hour = hour, minute = minute, title = title)
            viewModel.insert(newAlarm).invokeOnCompletion {
                // In a real app, we'd get the ID from the database insert
                // For simplicity, we schedule it here if we had the ID.
                scheduleAlarm(calendar.timeInMillis, title)
            }
        } else {
            val updatedAlarm = currentAlarm!!.copy(hour = hour, minute = minute, title = title)
            viewModel.update(updatedAlarm)
            scheduleAlarm(calendar.timeInMillis, title)
        }
        findNavController().navigateUp()
    }

    private fun scheduleAlarm(timeInMillis: Long, title: String) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("ALARM_TITLE", title)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            timeInMillis,
            pendingIntent
        )
        Toast.makeText(context, "Alarm set for " + title, Toast.LENGTH_SHORT).show()
    }

    private fun deleteAlarm() {
        currentAlarm?.let {
            viewModel.delete(it)
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
