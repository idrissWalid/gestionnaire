package com.example.smslistener.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.smslistener.R

object NotificationHelper {

    private const val CHANNEL_ID = "sms_listener_channel"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "SMS Listener Channel"
            val descriptionText = "Notifications for SMS Listener"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showFailureNotification(context: Context, phoneNumber: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Échec de l'envoi")
            .setContentText("Échec de l'envoi pour le numéro $phoneNumber. Prochain essai programmé.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        notificationManager.notify(phoneNumber.hashCode(), builder.build())
    }
}
