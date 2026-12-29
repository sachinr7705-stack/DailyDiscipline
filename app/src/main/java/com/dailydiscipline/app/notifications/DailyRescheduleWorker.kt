package com.dailydiscipline.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dailydiscipline.app.DailyDisciplineApp
import java.util.concurrent.TimeUnit

class DailyRescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as DailyDisciplineApp
        ReminderScheduler.rescheduleAll(applicationContext, app.repository)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_discipline_reschedule"

        fun enqueuePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyRescheduleWorker>(12, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
