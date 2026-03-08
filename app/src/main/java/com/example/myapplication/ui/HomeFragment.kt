package com.example.myapplication.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MediatorLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.viewmodel.AlarmViewModel
import com.example.myapplication.viewmodel.ReminderViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val alarmViewModel: AlarmViewModel by viewModels()
    private val reminderViewModel: ReminderViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = DashboardAdapter { item ->
            when (item) {
                is DashboardItem.AlarmItem -> {
                    val action = HomeFragmentDirections.actionNavigationHomeToNavigationAlarmEdit(item.id)
                    findNavController().navigate(action)
                }
                is DashboardItem.ReminderItem -> {
                    findNavController().navigate(R.id.navigation_reminders)
                }
            }
        }

        binding.recyclerViewAlarms.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAlarms.adapter = adapter

        val combinedItems = MediatorLiveData<List<DashboardItem>>()
        combinedItems.addSource(alarmViewModel.allAlarms) { alarms ->
            val reminders = reminderViewModel.allReminders.value ?: emptyList()
            combinedItems.value = combineData(alarms, reminders)
        }
        combinedItems.addSource(reminderViewModel.allReminders) { reminders ->
            val alarms = alarmViewModel.allAlarms.value ?: emptyList()
            combinedItems.value = combineData(alarms, reminders)
        }

        combinedItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
        }

        binding.fabAddAlarm.setOnClickListener {
            findNavController().navigate(R.id.navigation_alarm_edit)
        }

        // Add Reminder button
        binding.fabAddReminder.setOnClickListener {
            findNavController().navigate(R.id.navigation_create_reminder)
        }
    }

    private fun combineData(alarms: List<com.example.myapplication.data.Alarm>, reminders: List<com.example.myapplication.data.Reminder>): List<DashboardItem> {
        val alarmItems = alarms.map { DashboardItem.AlarmItem(it.id, it.title, String.format("%02d:%02d", it.hour, it.minute)) }
        val reminderItems = reminders.map { DashboardItem.ReminderItem(it.id, it.title, it.timestamp) }
        return alarmItems + reminderItems
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
