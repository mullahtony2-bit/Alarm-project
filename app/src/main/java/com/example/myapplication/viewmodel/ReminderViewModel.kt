package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Reminder
import com.example.myapplication.data.ReminderDao
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val reminderDao: ReminderDao = AppDatabase.getDatabase(application).reminderDao()
    val allReminders: LiveData<List<Reminder>> = reminderDao.getAllReminders()

    fun insert(reminder: Reminder) = viewModelScope.launch {
        reminderDao.insert(reminder)
    }

    fun update(reminder: Reminder) = viewModelScope.launch {
        reminderDao.update(reminder)
    }

    fun delete(reminder: Reminder) = viewModelScope.launch {
        reminderDao.delete(reminder)
    }
}
