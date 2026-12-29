package com.dailydiscipline.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.dailydiscipline.app.R
import com.dailydiscipline.app.domain.model.NotificationSoundType

object NotificationChannels {
    const val CHANNEL_HABITS = "channel_habits"
    const val CHANNEL_ROUTINE = "channel_routine"
    const val CHANNEL_WELLNESS = "channel_wellness"
    const val CHANNEL_SILENT_SUFFIX = "_silent"
    const val CHANNEL_ALARM_SUFFIX = "_alarm"

    fun channelIdFor(base: String, soundType: NotificationSoundType): String = when (soundType) {
        NotificationSoundType.DEFAULT -> base
        NotificationSoundType.ALARM -> "${base}${CHANNEL_ALARM_SUFFIX}"
        NotificationSoundType.SILENT -> "${base}${CHANNEL_SILENT_SUFFIX}"
    }

    fun ensureChannels(context: Context, vibrationEnabled: Boolean = true) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val baseDefs = listOf(
            Triple(CHANNEL_HABITS, R.string.channel_habits_name, R.string.channel_habits_desc),
            Triple(CHANNEL_ROUTINE, R.string.channel_routine_name, R.string.channel_routine_desc),
            Triple(CHANNEL_WELLNESS, R.string.channel_wellness_name, R.string.channel_wellness_desc)
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: defaultSoundUri

        val notificationAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val alarmAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for ((id, nameRes, descRes) in baseDefs) {
            val name = context.getString(nameRes)
            val desc = context.getString(descRes)

            // Default sound channel
            manager.createNotificationChannel(
                NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
                    description = desc
                    enableVibration(vibrationEnabled)
                    setSound(defaultSoundUri, notificationAudioAttrs)
                }
            )
            // Gentle alarm sound channel
            manager.createNotificationChannel(
                NotificationChannel("${id}${CHANNEL_ALARM_SUFFIX}", "$name (Alarm)", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = desc
                    enableVibration(vibrationEnabled)
                    setSound(alarmSoundUri, alarmAudioAttrs)
                }
            )
            // Silent channel
            manager.createNotificationChannel(
                NotificationChannel("${id}${CHANNEL_SILENT_SUFFIX}", "$name (Silent)", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = desc
                    enableVibration(false)
                    setSound(null, null)
                }
            )
        }
    }
}
