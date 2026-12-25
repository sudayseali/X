package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("xisnul_reminder_prefs", Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(ReminderManager.KEY_ENABLED, false)
            if (enabled) {
                val hour = prefs.getInt(ReminderManager.KEY_HOUR, 8)
                val minute = prefs.getInt(ReminderManager.KEY_MINUTE, 30)
                val duaId = prefs.getInt(ReminderManager.KEY_DUA_ID, -1)
                ReminderManager.scheduleReminder(context, hour, minute, duaId)
            }
        }
    }
}
