package com.dailydiscipline.app.notifications

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.dailydiscipline.app.DailyDisciplineApp
import com.dailydiscipline.app.MainActivity
import com.dailydiscipline.app.R
import com.dailydiscipline.app.domain.model.HabitFrequency
import com.dailydiscipline.app.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as DailyDisciplineApp
        val repo = app.repository

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val type = intent.getStringExtra(ReminderScheduler.EXTRA_TYPE) ?: ReminderScheduler.TYPE_HABIT
                val itemId = intent.getLongExtra(ReminderScheduler.EXTRA_ITEM_ID, -1L)
                val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Daily Discipline"
                val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Time for your scheduled activity."
                val category = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY) ?: "DISCIPLINE"
                val isSnooze = intent.getBooleanExtra("extra_is_snooze", false)

                val settings = repo.settingsFlow.first()
                val logicalToday = DateUtils.getLogicalToday(
                    settings.dailyResetHour,
                    settings.dailyResetMinute
                )

                // Reschedule the next daily occurrence if this is not a snooze.
                if (!isSnooze && itemId > 0) {
                    if (type == ReminderScheduler.TYPE_HABIT) {
                        val habit = repo.getHabitById(itemId)
                        if (habit != null && habit.isActive && habit.reminderEnabled &&
                            settings.notificationsEnabled && settings.habitRemindersEnabled
                        ) {
                            ReminderScheduler.scheduleHabitReminder(context, habit)
                            // Only display if scheduled for today.
                            val scheduledToday = DateUtils.isScheduledForDate(
                                HabitFrequency.fromCode(habit.frequency),
                                habit.customDaysCsv,
                                habit.startDate,
                                logicalToday
                            )
                            if (!scheduledToday) return@launch
                        } else {
                            return@launch
                        }
                    } else {
                        val items = repo.getActiveRoutineItemsOnce()
                        val item = items.firstOrNull { it.id == itemId }
                        if (item != null && item.reminderEnabled &&
                            settings.notificationsEnabled && settings.routineRemindersEnabled
                        ) {
                            ReminderScheduler.scheduleRoutineReminder(context, item)
                        } else {
                            return@launch
                        }
                    }
                }

                if (!settings.notificationsEnabled || !ReminderScheduler.hasNotificationPermission(context)) {
                    return@launch
                }

                NotificationChannels.ensureChannels(context, settings.vibrationEnabled)
                val baseChannel = when {
                    category == "SLEEP" || category == "MINDFULNESS" ||
                        title.contains("wake", ignoreCase = true) ||
                        title.contains("sleep", ignoreCase = true) ||
                        title.contains("meditation", ignoreCase = true) -> NotificationChannels.CHANNEL_WELLNESS
                    type == ReminderScheduler.TYPE_ROUTINE -> NotificationChannels.CHANNEL_ROUTINE
                    else -> NotificationChannels.CHANNEL_HABITS
                }
                val channelId = NotificationChannels.channelIdFor(baseChannel, settings.notificationSound)
                val notifId = (itemId.toInt() and 0x1FFF) + if (type == ReminderScheduler.TYPE_ROUTINE) 20_000 else 10_000

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    notifId,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val doneIntent = PendingIntent.getBroadcast(
                    context,
                    notifId + 100_000,
                    Intent(context, NotificationActionReceiver::class.java).apply {
                        action = NotificationActionReceiver.ACTION_MARK_DONE
                        putExtra(ReminderScheduler.EXTRA_TYPE, type)
                        putExtra(ReminderScheduler.EXTRA_ITEM_ID, itemId)
                        putExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, notifId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snoozeIntent = PendingIntent.getBroadcast(
                    context,
                    notifId + 200_000,
                    Intent(context, NotificationActionReceiver::class.java).apply {
                        action = NotificationActionReceiver.ACTION_SNOOZE
                        putExtra(ReminderScheduler.EXTRA_TYPE, type)
                        putExtra(ReminderScheduler.EXTRA_ITEM_ID, itemId)
                        putExtra(ReminderScheduler.EXTRA_TITLE, title)
                        putExtra(ReminderScheduler.EXTRA_BODY, body)
                        putExtra(ReminderScheduler.EXTRA_CATEGORY, category)
                        putExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, notifId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setContentIntent(openAppIntent)
                    .addAction(0, "Mark Done", doneIntent)
                    .addAction(0, "Snooze 10m", snoozeIntent)
                    .build()

                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(notifId, notification)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
