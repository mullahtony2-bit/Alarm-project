package com.example.myapplication.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentAlarmListBinding
import com.example.myapplication.viewmodel.AlarmViewModel

class AlarmListFragment : Fragment() {

    private var _binding: FragmentAlarmListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlarmViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = AlarmAdapter { alarm ->
            val action = AlarmListFragmentDirections.actionNavigationAlarmsToNavigationAlarmEdit(alarm.id)
            findNavController().navigate(action)
        }

        binding.recyclerViewAlarmsList.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAlarmsList.adapter = adapter

        viewModel.allAlarms.observe(viewLifecycleOwner) { alarms ->
            adapter.submitList(alarms)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
