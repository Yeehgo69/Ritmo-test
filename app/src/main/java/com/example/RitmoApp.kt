package com.example

import android.app.Application
import com.example.data.RitmoDatabase
import com.example.notifications.ReminderScheduler

class RitmoApp : Application() {
    val database: RitmoDatabase by lazy { RitmoDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureChannel(this)
    }
}
