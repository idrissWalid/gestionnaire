package com.example.smslistener

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.smslistener.data.HistoryItem
import com.example.smslistener.db.AppDatabase
import com.example.smslistener.worker.NetworkWorker
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val msgBody = sms.messageBody
                // This regex is now more robust and doesn't require the message to end immediately after the phone number.
                val regex = Regex("^Vous avez recu 100\\.00 FCFA du (\\d{8})")
                val matchResult = regex.find(msgBody)

                if (matchResult != null) {
                    val phoneNumber = matchResult.groupValues[1]
                    Log.d("SmsReceiver", "Phone number found: $phoneNumber")

                    // Using GlobalScope is not ideal, but for a BroadcastReceiver
                    // that needs to do a quick database operation, it's a simple solution.
                    GlobalScope.launch {
                        val database = AppDatabase.getDatabase(context)
                        val historyDao = database.historyDao()

                        val historyItem = HistoryItem(
                            phoneNumber = phoneNumber,
                            status = "En attente d'envoi ⏳",
                            timestamp = System.currentTimeMillis()
                        )
                        val historyId = historyDao.insert(historyItem)

                        val workRequest = OneTimeWorkRequestBuilder<NetworkWorker>()
                            .setInputData(workDataOf(
                                "phone_number" to phoneNumber,
                                "history_id" to historyId
                            ))
                            .setBackoffCriteria(
                                BackoffPolicy.EXPONENTIAL,
                                5,
                                TimeUnit.MINUTES
                            )
                            .build()

                        WorkManager.getInstance(context).enqueue(workRequest)
                    }
                }
            }
        }
    }
}
