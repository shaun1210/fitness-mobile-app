package com.fittrack.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fittrack.app.data.FitDatabase
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar
import java.util.Locale

class MorningAlertWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val calendar = Calendar.getInstance()
        val dayName = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH)?.uppercase() ?: ""

        val db = FitDatabase.getDatabase(applicationContext)
        val routineDao = db.routineDao()
        val exerciseDao = db.exerciseDao()

        val routines = routineDao.getRoutinesForDay(dayName).firstOrNull()

        if (!routines.isNullOrEmpty()) {
            val routine = routines.first()
            val exercises = exerciseDao.getExercisesForRoutineSync(routine.id)

            // Build a detailed exercise list for the notification
            val exerciseList = if (exercises.isNotEmpty()) {
                exercises.mapIndexed { index, ex ->
                    "${index + 1}. ${ex.name} — ${ex.sets} sets × ${ex.reps} reps"
                }.joinToString("\n")
            } else {
                "No exercises added yet"
            }

            val notificationContent = "Today's routine: ${routine.name}\n\n" +
                    "📋 ${exercises.size} exercises:\n$exerciseList\n\n" +
                    "💪 Let's get it done!"

            NotificationHelper.createNotificationChannel(applicationContext)
            NotificationHelper.showNotification(
                context = applicationContext,
                title = "🏋️ Time to work out!",
                content = notificationContent
            )
        } else {
            // Rest day notification
            NotificationHelper.createNotificationChannel(applicationContext)
            NotificationHelper.showNotification(
                context = applicationContext,
                title = "😌 Rest Day",
                content = "No workout scheduled for today. Enjoy your rest!"
            )
        }

        return Result.success()
    }
}
