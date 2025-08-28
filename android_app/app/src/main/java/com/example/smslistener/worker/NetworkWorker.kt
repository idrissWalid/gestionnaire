package com.example.smslistener.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smslistener.data.PaymentRequest
import com.example.smslistener.db.AppDatabase
import com.example.smslistener.network.RetrofitInstance
import com.example.smslistener.util.NotificationHelper

class NetworkWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val phoneNumber = inputData.getString("phone_number")
            ?: return Result.failure()
        val historyId = inputData.getLong("history_id", 0L)
        if (historyId == 0L) return Result.failure()

        val historyDao = AppDatabase.getDatabase(applicationContext).historyDao()

        return try {
            val response = RetrofitInstance.api.sendPayment(PaymentRequest(phone = phoneNumber))
            if (response.isSuccessful) {
                Log.d("NetworkWorker", "Successfully sent payment for $phoneNumber")
                historyDao.updateStatus(historyId, "Succès ✅")
                Result.success()
            } else {
                Log.e("NetworkWorker", "Failed to send payment for $phoneNumber. Retrying...")
                historyDao.updateStatus(historyId, "Échec ❌")
                NotificationHelper.showFailureNotification(applicationContext, phoneNumber)
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e("NetworkWorker", "Error sending payment for $phoneNumber", e)
            historyDao.updateStatus(historyId, "Échec ❌")
            NotificationHelper.showFailureNotification(applicationContext, phoneNumber)
            Result.retry()
        }
    }
}
