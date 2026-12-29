package com.dailydiscipline.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dailydiscipline.app.domain.model.NotificationSoundType
import com.dailydiscipline.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "daily_discipline_prefs"
)

data class AppSettings(
    val userName: String = "Champion",
    val userMotto: String = "Consistency beats intensity every single day.",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val startOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val dailyResetHour: Int = 0,
    val dailyResetMinute: Int = 0,
    val notificationsEnabled: Boolean = true,
    val habitRemindersEnabled: Boolean = true,
    val routineRemindersEnabled: Boolean = true,
    val notificationSound: NotificationSoundType = NotificationSoundType.DEFAULT,
    val vibrationEnabled: Boolean = true,
    val seededInitialData: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_MOTTO = stringPreferencesKey("user_motto")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val START_OF_WEEK = intPreferencesKey("start_of_week")
        val DAILY_RESET_HOUR = intPreferencesKey("daily_reset_hour")
        val DAILY_RESET_MINUTE = intPreferencesKey("daily_reset_minute")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val HABIT_REMINDERS_ENABLED = booleanPreferencesKey("habit_reminders_enabled")
        val ROUTINE_REMINDERS_ENABLED = booleanPreferencesKey("routine_reminders_enabled")
        val NOTIFICATION_SOUND = stringPreferencesKey("notification_sound")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SEEDED_INITIAL_DATA = booleanPreferencesKey("seeded_initial_data")
    }

    val settingsFlow: Flow<AppSettings> = context.userPrefsDataStore.data.map { prefs ->
        AppSettings(
            userName = prefs[Keys.USER_NAME] ?: "Champion",
            userMotto = prefs[Keys.USER_MOTTO] ?: "Consistency beats intensity every single day.",
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            startOfWeek = if (prefs[Keys.START_OF_WEEK] == DayOfWeek.SUNDAY.value) {
                DayOfWeek.SUNDAY
            } else {
                DayOfWeek.MONDAY
            },
            dailyResetHour = (prefs[Keys.DAILY_RESET_HOUR] ?: 0).coerceIn(0, 23),
            dailyResetMinute = (prefs[Keys.DAILY_RESET_MINUTE] ?: 0).coerceIn(0, 59),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            habitRemindersEnabled = prefs[Keys.HABIT_REMINDERS_ENABLED] ?: true,
            routineRemindersEnabled = prefs[Keys.ROUTINE_REMINDERS_ENABLED] ?: true,
            notificationSound = NotificationSoundType.fromCode(prefs[Keys.NOTIFICATION_SOUND]),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            seededInitialData = prefs[Keys.SEEDED_INITIAL_DATA] ?: false
        )
    }

    suspend fun updateProfile(name: String, motto: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifEmpty { "Champion" }
            prefs[Keys.USER_MOTTO] = motto.trim().ifEmpty { "Consistency beats intensity every single day." }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setStartOfWeek(dayOfWeek: DayOfWeek) {
        context.userPrefsDataStore.edit {
            it[Keys.START_OF_WEEK] = if (dayOfWeek == DayOfWeek.SUNDAY) DayOfWeek.SUNDAY.value else DayOfWeek.MONDAY.value
        }
    }

    suspend fun setDailyResetTime(hour: Int, minute: Int) {
        context.userPrefsDataStore.edit {
            it[Keys.DAILY_RESET_HOUR] = hour.coerceIn(0, 23)
            it[Keys.DAILY_RESET_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setHabitRemindersEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.HABIT_REMINDERS_ENABLED] = enabled }
    }

    suspend fun setRoutineRemindersEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.ROUTINE_REMINDERS_ENABLED] = enabled }
    }

    suspend fun setNotificationSound(sound: NotificationSoundType) {
        context.userPrefsDataStore.edit { it[Keys.NOTIFICATION_SOUND] = sound.code }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun markSeeded() {
        context.userPrefsDataStore.edit { it[Keys.SEEDED_INITIAL_DATA] = true }
    }

    suspend fun replaceAllSettings(settings: AppSettings) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = settings.userName
            prefs[Keys.USER_MOTTO] = settings.userMotto
            prefs[Keys.THEME_MODE] = settings.themeMode.code
            prefs[Keys.START_OF_WEEK] = settings.startOfWeek.value
            prefs[Keys.DAILY_RESET_HOUR] = settings.dailyResetHour
            prefs[Keys.DAILY_RESET_MINUTE] = settings.dailyResetMinute
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.HABIT_REMINDERS_ENABLED] = settings.habitRemindersEnabled
            prefs[Keys.ROUTINE_REMINDERS_ENABLED] = settings.routineRemindersEnabled
            prefs[Keys.NOTIFICATION_SOUND] = settings.notificationSound.code
            prefs[Keys.VIBRATION_ENABLED] = settings.vibrationEnabled
            prefs[Keys.SEEDED_INITIAL_DATA] = true
        }
    }

    suspend fun resetSettings(keepSeededFlag: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.SEEDED_INITIAL_DATA] = keepSeededFlag
        }
    }
}
