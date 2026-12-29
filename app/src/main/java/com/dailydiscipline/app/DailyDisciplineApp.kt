package com.dailydiscipline.app

import android.app.Application
import com.dailydiscipline.app.data.local.DailyDisciplineDatabase
import com.dailydiscipline.app.data.preferences.UserPreferencesRepository
import com.dailydiscipline.app.data.repository.DisciplineRepository
import com.dailydiscipline.app.notifications.DailyRescheduleWorker
import com.dailydiscipline.app.notifications.NotificationChannels
import com.dailydiscipline.app.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DailyDisciplineApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: DailyDisciplineDatabase by lazy {
        DailyDisciplineDatabase.getInstance(this)
    }

    val preferences: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }

    val repository: DisciplineRepository by lazy {
        DisciplineRepository(database, preferences)
    }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureChannels(this)
        DailyRescheduleWorker.enqueuePeriodic(this)
        applicationScope.launch {
            repository.ensureSeeded()
            ReminderScheduler.rescheduleAll(this@DailyDisciplineApp, repository)
        }
    }
}
