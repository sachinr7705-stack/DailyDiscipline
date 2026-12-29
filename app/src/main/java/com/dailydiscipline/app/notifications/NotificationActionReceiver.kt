package com.dailydiscipline.app.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dailydiscipline.app.DailyDisciplineApp
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_MARK_DONE = "com.dailydiscipline.app.ACTION_MARK_DONE"
        const val ACTION_SNOOZE = "com.dailydiscipline.app.ACTION_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as DailyDisciplineApp
        val repo = app.repository
        val notifId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, -1)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId >= 0) manager.cancel(notifId)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val type = intent.getStringExtra(ReminderScheduler.EXTRA_TYPE) ?: ReminderScheduler.TYPE_HABIT
                val itemId = intent.getLongExtra(ReminderScheduler.EXTRA_ITEM_ID, -1L)
                if (itemId <= 0) return@launch

                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        val settings = repo.settingsFlow.first()
                        val today = DateUtils.getLogicalToday(
                            settings.dailyResetHour,
                            settings.dailyResetMinute
                        )
                        if (type == ReminderScheduler.TYPE_HABIT) {
                            repo.setHabitStatus(itemId, today, HabitStatus.COMPLETED)
                        } else {
                            repo.toggleRoutineCompleted(itemId, today)
                        }
                    }
                    ACTION_SNOOZE -> {
                        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Reminder"
                        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Snoozed reminder."
                        val category = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY) ?: "DISCIPLINE"
                        ReminderScheduler.scheduleSnooze(
                            context = context,
                            type = type,
                            itemId = itemId,
                            title = title,
                            body = body,
                            category = category,
                            minutesFromNow = 10
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
