package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DuaData

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DuaData.ensureLoaded(context)
        val duaId = intent.getIntExtra("dua_id", -1)
        
        // Fetch custom message if a specific favorite Dua is chosen
        val selectedDua = if (duaId != -1) DuaData.list.find { it.id == duaId } else null
        val notificationTitle = "Meeqaamka Adkaarta & Ducooyinka"
        val notificationText = if (selectedDua != null) {
            "Waa waqtigii aad akhrin lahayd ducada: ${selectedDua.title}"
        } else {
            "Waa waqtigii aad akhrin lahayd adkaartaada aad ugu jeceshahay!"
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "xisnul_muslim_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Xisnul Muslim Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders to recite your favorite Adkaar"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Deep link intent to MainActivity
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (duaId != -1) {
                putExtra("target_dua_id", duaId)
            } else {
                putExtra("show_favorites", true)
            }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            2002,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(notificationTitle)
            .setContentText(notificationText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(999, builder.build())

        // Reschedule the reminder for the next day to keep repeating daily
        val prefs = context.getSharedPreferences("xisnul_reminder_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(ReminderManager.KEY_ENABLED, false)
        if (enabled) {
            val hour = prefs.getInt(ReminderManager.KEY_HOUR, 8)
            val minute = prefs.getInt(ReminderManager.KEY_MINUTE, 30)
            ReminderManager.scheduleReminder(context, hour, minute, duaId)
        }
    }
}
