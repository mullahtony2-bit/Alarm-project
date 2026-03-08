package com.example.myapplication.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.ItemReminderBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class DashboardItem {
    data class AlarmItem(val id: Int, val title: String, val time: String) : DashboardItem()
    data class ReminderItem(val id: Int, val title: String, val timestamp: Long) : DashboardItem()
}

class DashboardAdapter(private val onClick: (DashboardItem) -> Unit) :
    ListAdapter<DashboardItem, RecyclerView.ViewHolder>(DashboardDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DashboardViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as DashboardViewHolder).bind(getItem(position))
    }

    class DashboardViewHolder(
        private val binding: ItemReminderBinding,
        private val onClick: (DashboardItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: DashboardItem) {
            when (item) {
                is DashboardItem.AlarmItem -> {
                    binding.textViewReminderTitle.text = "Alarm: ${item.title}"
                    binding.textViewReminderTime.text = item.time
                    binding.textViewReminderDesc.text = "Daily Alarm"
                }
                is DashboardItem.ReminderItem -> {
                    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                    binding.textViewReminderTitle.text = "Reminder: ${item.title}"
                    binding.textViewReminderTime.text = sdf.format(Date(item.timestamp))
                    binding.textViewReminderDesc.text = ""
                }
            }
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    class DashboardDiffCallback : DiffUtil.ItemCallback<DashboardItem>() {
        override fun areItemsTheSame(oldItem: DashboardItem, newItem: DashboardItem): Boolean {
            return when {
                oldItem is DashboardItem.AlarmItem && newItem is DashboardItem.AlarmItem -> oldItem.id == newItem.id
                oldItem is DashboardItem.ReminderItem && newItem is DashboardItem.ReminderItem -> oldItem.id == newItem.id
                else -> false
            }
        }
        override fun areContentsTheSame(oldItem: DashboardItem, newItem: DashboardItem): Boolean = oldItem == newItem
    }
}
