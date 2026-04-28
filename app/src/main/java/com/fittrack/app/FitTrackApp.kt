package com.fittrack.app

import android.app.Application
import com.fittrack.app.worker.AlarmScheduler
import com.fittrack.app.worker.NotificationHelper

class FitTrackApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        AlarmScheduler.scheduleMorningAlert(this)
    }
}
