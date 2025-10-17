package com.example.fit5046assignment.reminder

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.fit5046assignment.R

/**
 * Receives alarm broadcasts and presents the reminder notification or an in-app alert fallback.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra(EXTRA_TITLE)
            ?: context.getString(R.string.reminder_default_title)
        val message = intent?.getStringExtra(EXTRA_MESSAGE)
            ?: context.getString(R.string.reminder_default_message)

        ReminderScheduler.createNotificationChannel(context)

        val canPostNotifications = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (canPostNotifications) {
            val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } else {
            // Fallback to a visible in-app alert when notifications are not permitted.
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }

        val preferences = ReminderPreferences(context)
        if (preferences.isReminderEnabled()) {
            val (hour, minute) = preferences.getReminderTimeComponents()
            ReminderScheduler(context).scheduleReminder(hour, minute, title, message)
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        private const val NOTIFICATION_ID = 2001
    }
}
