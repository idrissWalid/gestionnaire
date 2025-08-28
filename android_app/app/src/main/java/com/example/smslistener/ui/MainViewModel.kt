package com.example.smslistener.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.smslistener.data.HistoryItem
import com.example.smslistener.db.AppDatabase
import com.example.smslistener.db.HistoryDao

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val historyDao: HistoryDao
    val allHistory: LiveData<List<HistoryItem>>

    init {
        val database = AppDatabase.getDatabase(application)
        historyDao = database.historyDao()
        allHistory = historyDao.getAllHistory()
    }
}
