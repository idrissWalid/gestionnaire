package com.example.smslistener.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.smslistener.data.HistoryItem

@Dao
interface HistoryDao {
    @Insert
    suspend fun insert(historyItem: HistoryItem): Long

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getAllHistory(): LiveData<List<HistoryItem>>

    @Query("UPDATE history SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}
