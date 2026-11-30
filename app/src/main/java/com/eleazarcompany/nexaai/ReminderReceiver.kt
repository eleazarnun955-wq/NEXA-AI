package com.eleazarcompany.nexaai

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

/** Delivers a scheduled reminder as a local Android notification. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getIntExtra(EXTRA_ID, 0) ?: 0
        val message = intent?.getStringExtra(EXTRA_TEXT).orEmpty()
        if (id == 0 || message.isBlank()) return

        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Recordatorios de NEXA", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Recordatorio de NEXA")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching { manager.notify(id, notification) }

        val prefs = context.getSharedPreferences("nexa_profile", Context.MODE_PRIVATE)
        runCatching {
            val old = org.json.JSONArray(prefs.getString("scheduled_reminders", "[]"))
            val remaining = org.json.JSONArray()
            for (index in 0 until old.length()) {
                val item = old.getJSONObject(index)
                if (item.optInt("id") != id) remaining.put(item)
            }
            prefs.edit().putString("scheduled_reminders", remaining.toString()).apply()
        }
    }

    companion object {
        const val EXTRA_ID = "reminder_id"
        const val EXTRA_TEXT = "reminder_text"
        private const val CHANNEL_ID = "nexa_reminders"
    }
}
