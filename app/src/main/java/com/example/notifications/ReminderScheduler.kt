package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "ritmo_reminders_channel"
    const val NOTIFICATION_ID = 4201
    const val ACTION_SHOW_REMINDER = "com.aistudio.ritmo.ACTION_SHOW_REMINDER"
    const val ACTION_MARK_REST = "com.aistudio.ritmo.ACTION_MARK_REST"
    const val ACTION_SNOOZE = "com.aistudio.ritmo.ACTION_SNOOZE"

    private val discreetMessages = listOf(
        "Tu racha te espera" to "¿Día tranquilo o movido? Registra en 5 segundos.",
        "Un momento para ti" to "No dejes enfriar tu constancia. ¡Marca hoy!",
        "Check-in rápido" to "Añade tu registro o un Día 0 para salvar tu racha.",
        "Tu pueblo te saluda" to "El clima cambió y tu diario diario sigue listo."
    )

    private val humorMessages = listOf(
        "Oye, no me dejes en visto" to "Tu racha está sudando frío. Entra 5 segundos o mete Día 0.",
        "Alerta de racha dramática" to "Si no registras hoy, la geometría de tu avatar se va a poner triste.",
        "¿Sin novedades o demasiado ocupado?" to "No juzgo, solo cuento. Marca tu día antes de dormir.",
        "¡Nivel 4 meses en la mira!" to "Un registro rápido ahora te acerca al logro legendario."
    )

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_reminders_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_reminders_desc)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleDaily(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_SHOW_REMINDER
        }
        val pending = PendingIntent.getBroadcast(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            am.cancel(pending)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        am.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    fun scheduleSnooze(context: Context, delayMillis: Long = 2L * 60L * 60L * 1000L) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_SHOW_REMINDER
        }
        val pending = PendingIntent.getBroadcast(
            context,
            101,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + delayMillis, pending)
    }

    fun showNotification(context: Context, mode: String, currentStreak: Int) {
        ensureChannel(context)
        val pool = if (mode == "HUMOR") humorMessages else discreetMessages
        val (title, bodyBase) = pool.random()
        val body = if (currentStreak > 0) "$bodyBase (Racha actual: $currentStreak d)" else bodyBase

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, 200, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val restIntent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_MARK_REST }
        val restPending = PendingIntent.getBroadcast(
            context, 201, restIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_SNOOZE }
        val snoozePending = PendingIntent.getBroadcast(
            context, 202, snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, context.getString(R.string.notif_action_rest_day), restPending)
            .addAction(0, context.getString(R.string.notif_action_snooze), snoozePending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }
}
