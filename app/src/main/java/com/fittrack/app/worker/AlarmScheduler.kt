package com.fittrack.app.worker

import android.content.Context
import android.content.SharedPreferences
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlarmScheduler {

    private const val PREFS_NAME = "fittrack_prefs"
    private const val KEY_NOTIFICATION_HOUR = "notification_hour"
    private const val KEY_NOTIFICATION_MINUTE = "notification_minute"
    private const val DEFAULT_HOUR = 7
    private const val DEFAULT_MINUTE = 0

    fun getNotificationHour(context: Context): Int {
        return getPrefs(context).getInt(KEY_NOTIFICATION_HOUR, DEFAULT_HOUR)
    }

    fun getNotificationMinute(context: Context): Int {
        return getPrefs(context).getInt(KEY_NOTIFICATION_MINUTE, DEFAULT_MINUTE)
    }

    fun setNotificationTime(context: Context, hour: Int, minute: Int) {
        getPrefs(context).edit()
            .putInt(KEY_NOTIFICATION_HOUR, hour)
            .putInt(KEY_NOTIFICATION_MINUTE, minute)
            .apply()

        // Reschedule with the new time
        scheduleMorningAlert(context)
    }

    fun scheduleMorningAlert(context: Context) {
        val hour = getNotificationHour(context)
        val minute = getNotificationMinute(context)

        val currentDate = Calendar.getInstance()
        val dueDate = Calendar.getInstance()

        // Set to user's chosen time
        dueDate.set(Calendar.HOUR_OF_DAY, hour)
        dueDate.set(Calendar.MINUTE, minute)
        dueDate.set(Calendar.SECOND, 0)

        if (dueDate.before(currentDate)) {
            dueDate.add(Calendar.HOUR_OF_DAY, 24)
        }

        val timeDiff = dueDate.timeInMillis - currentDate.timeInMillis

        val dailyWorkRequest = PeriodicWorkRequestBuilder<MorningAlertWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(timeDiff, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "MorningAlertWork",
            ExistingPeriodicWorkPolicy.UPDATE, // UPDATE replaces existing schedule
            dailyWorkRequest
        )
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
