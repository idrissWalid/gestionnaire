package com.example.smslistener

import android.app.Application
import com.example.smslistener.util.NotificationHelper

class SmsListenerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
