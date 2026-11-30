package com.eleazarcompany.nexaai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.AlarmManager
import android.app.PendingIntent
import org.json.JSONArray

/**
 * Rebuilds locally stored reminder alarms after Android restarts.
 * This does not restart microphone listening: Android requires the user
 * to start a microphone foreground service from a visible app interaction.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED &&
            intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val prefs = context.getSharedPreferences("nexa_profile", Context.MODE_PRIVATE)
        val reminders = runCatching {
            JSONArray(prefs.getString("scheduled_reminders", "[]"))
        }.getOrDefault(JSONArray())
        val alarm = context.getSystemService(AlarmManager::class.java)
        val now = System.currentTimeMillis()

        for (index in 0 until reminders.length()) {
            runCatching {
                val item = reminders.getJSONObject(index)
                val id = item.optInt("id", 0)
                val at = item.optLong("at", 0L)
                val text = item.optString("text").take(240)
                if (id == 0 || at <= now || text.isBlank()) return@runCatching

                val reminderIntent = Intent(context, ReminderReceiver::class.java)
                    .putExtra(ReminderReceiver.EXTRA_ID, id)
                    .putExtra(ReminderReceiver.EXTRA_TEXT, text)
                val pending = PendingIntent.getBroadcast(
                    context, id, reminderIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        }
    }
}
