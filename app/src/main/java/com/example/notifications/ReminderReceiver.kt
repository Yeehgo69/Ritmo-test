package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.data.DateUtils
import com.example.data.GamificationCatalog
import com.example.data.JournalEntry
import com.example.data.RitmoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = RitmoDatabase.getInstance(context).dao()
                val profile = dao.getProfileSync()
                when (intent.action) {
                    ReminderScheduler.ACTION_MARK_REST -> {
                        val today = DateUtils.todayIso()
                        val entries = dao.getAllEntriesSync()
                        if (entries.none { it.dateIso == today }) {
                            dao.insertEntry(
                                JournalEntry(
                                    dateIso = today,
                                    isRestDay = true,
                                    notes = "Registrado desde notificación",
                                    xpEarned = 15
                                )
                            )
                            val updatedEntries = dao.getAllEntriesSync()
                            val (cur, best, freezes) = GamificationCatalog.calculateStreaks(
                                updatedEntries,
                                profile?.streakFreezes ?: 1
                            )
                            if (profile != null) {
                                dao.upsertProfile(
                                    profile.copy(
                                        totalXp = profile.totalXp + 15,
                                        weatherCoins = profile.weatherCoins + 5,
                                        currentStreak = cur,
                                        longestStreak = best,
                                        streakFreezes = freezes,
                                        lastLoggedDateIso = today
                                    )
                                )
                            }
                        }
                        NotificationManagerCompat.from(context).cancel(ReminderScheduler.NOTIFICATION_ID)
                    }
                    ReminderScheduler.ACTION_SNOOZE -> {
                        ReminderScheduler.scheduleSnooze(context)
                        NotificationManagerCompat.from(context).cancel(ReminderScheduler.NOTIFICATION_ID)
                    }
                    else -> {
                        val today = DateUtils.todayIso()
                        val hasLoggedToday = dao.getAllEntriesSync().any { it.dateIso == today }
                        if (!hasLoggedToday) {
                            ReminderScheduler.showNotification(
                                context,
                                profile?.notificationMode ?: "DISCREET",
                                profile?.currentStreak ?: 0
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
