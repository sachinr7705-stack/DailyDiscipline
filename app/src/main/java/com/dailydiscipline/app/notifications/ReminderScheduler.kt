package com.dailydiscipline.app.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.dailydiscipline.app.MainActivity
import com.dailydiscipline.app.R
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.preferences.AppSettings
import com.dailydiscipline.app.data.repository.DisciplineRepository
import com.dailydiscipline.app.util.DateUtils
import kotlinx.coroutines.flow.first

object ReminderScheduler {
    const val EXTRA_TYPE = "extra_type"
    const val EXTRA_ITEM_ID = "extra_item_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val EXTRA_CATEGORY = "extra_category"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    const val TYPE_HABIT = "habit"
    const val TYPE_ROUTINE = "routine"

    private const val HABIT_REQ_BASE = 10_000
    private const val ROUTINE_REQ_BASE = 20_000
    private const val SNOOZE_REQ_BASE = 30_000
    private const val TEST_NOTIF_ID = 99_999

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleHabitReminder(context: Context, habit: HabitEntity) {
        if (!habit.isActive || !habit.reminderEnabled) {
            cancelHabitReminder(context, habit.id)
            return
        }
        val triggerAt = DateUtils.nextAlarmEpochMillis(habit.reminderHour, habit.reminderMinute)
        val reqCode = HABIT_REQ_BASE + (habit.id.toInt() and 0x1FFF)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_HABIT)
            putExtra(EXTRA_ITEM_ID, habit.id)
            putExtra(EXTRA_TITLE, habit.name)
            putExtra(
                EXTRA_BODY,
                habit.description.ifBlank { "Time to complete your habit and grow your streak." }
            )
            putExtra(EXTRA_HOUR, habit.reminderHour)
            putExtra(EXTRA_MINUTE, habit.reminderMinute)
            putExtra(EXTRA_CATEGORY, habit.category)
        }
        scheduleAlarm(context, reqCode, triggerAt, intent)
    }

    fun cancelHabitReminder(context: Context, habitId: Long) {
        val reqCode = HABIT_REQ_BASE + (habitId.toInt() and 0x1FFF)
        cancelAlarm(context, reqCode)
    }

    fun scheduleRoutineReminder(context: Context, item: RoutineItemEntity) {
        if (!item.isActive || !item.reminderEnabled) {
            cancelRoutineReminder(context, item.id)
            return
        }
        val triggerAt = DateUtils.nextAlarmEpochMillis(item.startHour, item.startMinute)
        val reqCode = ROUTINE_REQ_BASE + (item.id.toInt() and 0x1FFF)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_ROUTINE)
            putExtra(EXTRA_ITEM_ID, item.id)
            putExtra(EXTRA_TITLE, item.title)
            putExtra(
                EXTRA_BODY,
                item.description.ifBlank {
                    "Scheduled at ${DateUtils.formatTime12h(item.startHour, item.startMinute)}."
                }
            )
            putExtra(EXTRA_HOUR, item.startHour)
            putExtra(EXTRA_MINUTE, item.startMinute)
            putExtra(EXTRA_CATEGORY, item.category)
        }
        scheduleAlarm(context, reqCode, triggerAt, intent)
    }

    fun cancelRoutineReminder(context: Context, itemId: Long) {
        val reqCode = ROUTINE_REQ_BASE + (itemId.toInt() and 0x1FFF)
        cancelAlarm(context, reqCode)
    }

    fun scheduleSnooze(
        context: Context,
        type: String,
        itemId: Long,
        title: String,
        body: String,
        category: String,
        minutesFromNow: Int = 10
    ) {
        val triggerAt = System.currentTimeMillis() + minutesFromNow * 60_000L
        val reqCode = SNOOZE_REQ_BASE + (itemId.toInt() and 0x0FFF) + (if (type == TYPE_ROUTINE) 4096 else 0)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_ITEM_ID, itemId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CATEGORY, category)
            putExtra("extra_is_snooze", true)
        }
        scheduleAlarm(context, reqCode, triggerAt, intent)
    }

    suspend fun rescheduleAll(context: Context, repository: DisciplineRepository) {
        val settings: AppSettings = repository.settingsFlow.first()
        NotificationChannels.ensureChannels(context, settings.vibrationEnabled)

        val habits = repository.getActiveHabitsOnce()
        val routineItems = repository.getActiveRoutineItemsOnce()

        if (!settings.notificationsEnabled) {
            habits.forEach { cancelHabitReminder(context, it.id) }
            routineItems.forEach { cancelRoutineReminder(context, it.id) }
            return
        }

        habits.forEach { habit ->
            if (settings.habitRemindersEnabled && habit.reminderEnabled) {
                scheduleHabitReminder(context, habit)
            } else {
                cancelHabitReminder(context, habit.id)
            }
        }

        routineItems.forEach { item ->
            if (settings.routineRemindersEnabled && item.reminderEnabled) {
                scheduleRoutineReminder(context, item)
            } else {
                cancelRoutineReminder(context, item.id)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun showTestNotification(context: Context, settings: AppSettings): Boolean {
        if (!hasNotificationPermission(context)) return false
        NotificationChannels.ensureChannels(context, settings.vibrationEnabled)
        val channelId = NotificationChannels.channelIdFor(
            NotificationChannels.CHANNEL_HABITS,
            settings.notificationSound
        )
        val openIntent = PendingIntent.getActivity(
            context,
            TEST_NOTIF_ID,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Daily Discipline is ready")
            .setContentText("Reminders are active. Stay consistent and keep your streak alive!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Reminders are active. You will receive habit, meditation, workout, and bedtime alerts on schedule.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(TEST_NOTIF_ID, notification)
        return true
    }

    private fun scheduleAlarm(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAlarm(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
