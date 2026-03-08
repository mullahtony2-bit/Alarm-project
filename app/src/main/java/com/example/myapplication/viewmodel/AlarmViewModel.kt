package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Alarm
import com.example.myapplication.data.AlarmDao
import com.example.myapplication.data.AppDatabase
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val alarmDao: AlarmDao = AppDatabase.getDatabase(application).alarmDao()
    val allAlarms: LiveData<List<Alarm>> = alarmDao.getAllAlarms()

    fun insert(alarm: Alarm) = viewModelScope.launch {
        alarmDao.insert(alarm)
    }

    fun update(alarm: Alarm) = viewModelScope.launch {
        alarmDao.update(alarm)
    }

    fun delete(alarm: Alarm) = viewModelScope.launch {
        alarmDao.delete(alarm)
    }
}
