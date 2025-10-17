package com.example.fit5046assignment.reminder

import android.content.Context

/**
 * Lightweight wrapper around [SharedPreferences] for persisting reminder settings.
 */
class ReminderPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveReminder(time: String, enabled: Boolean) {
        prefs.edit()
            .putString(KEY_TIME, time)
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun getReminderTime(): String = prefs.getString(KEY_TIME, DEFAULT_TIME) ?: DEFAULT_TIME

    fun isReminderEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, false)

    fun getReminderTimeComponents(): Pair<Int, Int> {
        val parts = getReminderTime().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return hour to minute
    }

    companion object {
        const val DEFAULT_TIME = "09:00"
        private const val PREFS_NAME = "reminder_prefs"
        private const val KEY_TIME = "reminder_time"
        private const val KEY_ENABLED = "reminder_enabled"
    }
}
