package com.dailydiscipline.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dailydiscipline.app.DailyDisciplineApp
import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.local.entity.RoutineLogEntity
import com.dailydiscipline.app.data.preferences.AppSettings
import com.dailydiscipline.app.domain.analytics.AnalyticsReport
import com.dailydiscipline.app.domain.analytics.DailyProgressSummary
import com.dailydiscipline.app.domain.analytics.HabitStats
import com.dailydiscipline.app.domain.analytics.StatsCalculator
import com.dailydiscipline.app.domain.model.DayCalendarState
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.domain.model.NotificationSoundType
import com.dailydiscipline.app.domain.model.ThemeMode
import com.dailydiscipline.app.notifications.NotificationChannels
import com.dailydiscipline.app.notifications.ReminderScheduler
import com.dailydiscipline.app.util.DateUtils
import com.dailydiscipline.app.util.MotivationalQuote
import com.dailydiscipline.app.util.QuotesProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class HabitWithStatus(
    val habit: HabitEntity,
    val status: HabitStatus?,
    val currentStreak: Int
)

data class AppUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val today: LocalDate = LocalDate.now(),
    val allHabits: List<HabitEntity> = emptyList(),
    val allHabitLogs: List<HabitLogEntity> = emptyList(),
    val todayHabits: List<HabitWithStatus> = emptyList(),
    val todayProgress: DailyProgressSummary = DailyProgressSummary(LocalDate.now(), 0, 0, 0, 0, 0),
    val routineItems: List<RoutineItemEntity> = emptyList(),
    val todayCompletedRoutineIds: Set<Long> = emptySet(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val report: AnalyticsReport = AnalyticsReport(0, 0, 0, 0, 0, 0, 0, null, null, emptyList(), emptyList(), emptyList(), emptyList()),
    val quote: MotivationalQuote = QuotesProvider.quoteForDate(LocalDate.now())
)

private data class CoreDataBundle(
    val settings: AppSettings,
    val habits: List<HabitEntity>,
    val logs: List<HabitLogEntity>,
    val routines: List<RoutineItemEntity>,
    val routineLogs: List<RoutineLogEntity>
)

private data class ExtraDataBundle(
    val journalEntries: List<JournalEntryEntity>,
    val goals: List<GoalEntity>,
    val quoteOffset: Int,
    val refreshTick: Long
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DailyDisciplineApp
    private val repo = app.repository

    private val _quoteOffset = MutableStateFlow(0)
    private val _refreshTick = MutableStateFlow(System.currentTimeMillis())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val logicalTodayFlow = combine(repo.settingsFlow, _refreshTick) { settings, _ ->
        DateUtils.getLogicalToday(settings.dailyResetHour, settings.dailyResetMinute)
    }

    private val todayRoutineLogsFlow = logicalTodayFlow.flatMapLatest { today ->
        repo.observeRoutineLogsForDate(DateUtils.toIsoDate(today))
    }

    private val coreFlow = combine(
        repo.settingsFlow,
        repo.allHabitsFlow,
        repo.allHabitLogsFlow,
        repo.allRoutineItemsFlow,
        todayRoutineLogsFlow
    ) { settings, habits, logs, routines, routineLogs ->
        CoreDataBundle(settings, habits, logs, routines, routineLogs)
    }

    private val extraFlow = combine(
        repo.allJournalEntriesFlow,
        repo.allGoalsFlow,
        _quoteOffset,
        _refreshTick
    ) { entries, goals, quoteOffset, tick ->
        ExtraDataBundle(entries, goals, quoteOffset, tick)
    }

    val uiState: StateFlow<AppUiState> = combine(coreFlow, extraFlow) { core, extra ->
        val today = DateUtils.getLogicalToday(
            core.settings.dailyResetHour,
            core.settings.dailyResetMinute
        )
        val todayIso = DateUtils.toIsoDate(today)
        val todayLogsByHabit = core.logs
            .asSequence()
            .filter { it.date == todayIso }
            .associate { it.habitId to HabitStatus.fromCode(it.status) }

        val scheduledToday = StatsCalculator.scheduledHabitsForDate(core.habits, today)
        val todayProgress = StatsCalculator.computeDailyProgress(core.habits, core.logs, today)
        val report = StatsCalculator.computeFullReport(
            habits = core.habits,
            logs = core.logs,
            today = today,
            startOfWeek = core.settings.startOfWeek
        )
        val streakByHabitId = report.habitStatsList.associate { it.habit.id to it.currentStreak }

        val todayHabits = scheduledToday.map { habit ->
            HabitWithStatus(
                habit = habit,
                status = todayLogsByHabit[habit.id],
                currentStreak = streakByHabitId[habit.id] ?: 0
            )
        }

        val completedRoutineIds = core.routineLogs
            .asSequence()
            .filter { it.isCompleted }
            .map { it.routineItemId }
            .toSet()

        AppUiState(
            isLoading = false,
            settings = core.settings,
            today = today,
            allHabits = core.habits,
            allHabitLogs = core.logs,
            todayHabits = todayHabits,
            todayProgress = todayProgress,
            routineItems = core.routines,
            todayCompletedRoutineIds = completedRoutineIds,
            journalEntries = extra.journalEntries,
            goals = extra.goals,
            report = report,
            quote = QuotesProvider.quoteForDate(today, extra.quoteOffset)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState()
    )

    fun refreshToday() {
        _refreshTick.value = System.currentTimeMillis()
    }

    fun cycleQuote() {
        _quoteOffset.value += 1
    }

    fun calendarStatesFor(yearMonth: YearMonth): Map<LocalDate, DayCalendarState> {
        val state = uiState.value
        return StatsCalculator.computeCalendarStates(
            yearMonth = yearMonth,
            habits = state.allHabits,
            logs = state.allHabitLogs,
            today = state.today
        )
    }

    fun habitStatsFor(habit: HabitEntity): HabitStats {
        val state = uiState.value
        return StatsCalculator.computeHabitStats(habit, state.allHabitLogs, state.today)
    }

    // --- Habits ---
    fun toggleHabitCompleted(habitId: Long, date: LocalDate = uiState.value.today) {
        viewModelScope.launch {
            repo.toggleHabitCompleted(habitId, date)
        }
    }

    fun toggleHabitSkipped(habitId: Long, date: LocalDate = uiState.value.today) {
        viewModelScope.launch {
            repo.toggleHabitSkipped(habitId, date)
        }
    }

    fun setHabitStatus(habitId: Long, date: LocalDate, status: HabitStatus?) {
        viewModelScope.launch {
            repo.setHabitStatus(habitId, date, status)
        }
    }

    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val isNew = habit.id == 0L
            val savedId = repo.saveHabit(habit)
            val persisted = habit.copy(id = savedId)
            val settings = uiState.value.settings
            if (settings.notificationsEnabled && settings.habitRemindersEnabled && persisted.reminderEnabled && persisted.isActive) {
                ReminderScheduler.scheduleHabitReminder(app, persisted)
            } else {
                ReminderScheduler.cancelHabitReminder(app, persisted.id)
            }
            emitMessage(if (isNew) "Habit created" else "Habit updated")
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancelHabitReminder(app, habit.id)
            repo.deleteHabit(habit)
            emitMessage("Habit deleted")
        }
    }

    fun toggleHabitActive(habit: HabitEntity) {
        viewModelScope.launch {
            repo.toggleHabitActive(habit)
            val updated = habit.copy(isActive = !habit.isActive)
            val settings = uiState.value.settings
            if (updated.isActive && updated.reminderEnabled && settings.notificationsEnabled && settings.habitRemindersEnabled) {
                ReminderScheduler.scheduleHabitReminder(app, updated)
            } else {
                ReminderScheduler.cancelHabitReminder(app, updated.id)
            }
            emitMessage(if (updated.isActive) "Habit activated" else "Habit paused")
        }
    }

    // --- Routine ---
    fun saveRoutineItem(item: RoutineItemEntity) {
        viewModelScope.launch {
            val isNew = item.id == 0L
            val savedId = repo.saveRoutineItem(item)
            val persisted = item.copy(id = savedId)
            val settings = uiState.value.settings
            if (settings.notificationsEnabled && settings.routineRemindersEnabled && persisted.reminderEnabled && persisted.isActive) {
                ReminderScheduler.scheduleRoutineReminder(app, persisted)
            } else {
                ReminderScheduler.cancelRoutineReminder(app, persisted.id)
            }
            emitMessage(if (isNew) "Routine activity added" else "Routine activity updated")
        }
    }

    fun deleteRoutineItem(item: RoutineItemEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancelRoutineReminder(app, item.id)
            repo.deleteRoutineItem(item)
            emitMessage("Routine activity removed")
        }
    }

    fun toggleRoutineCompleted(itemId: Long, date: LocalDate = uiState.value.today) {
        viewModelScope.launch {
            repo.toggleRoutineCompleted(itemId, date)
        }
    }

    fun resetRoutineToDefault() {
        viewModelScope.launch {
            repo.resetRoutineToDefault()
            ReminderScheduler.rescheduleAll(app, repo)
            emitMessage("Routine reset to default schedule")
        }
    }

    // --- Journal ---
    fun saveJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repo.saveJournalEntry(entry)
            emitMessage("Reflection saved")
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repo.deleteJournalEntry(entry)
            emitMessage("Journal entry deleted")
        }
    }

    // --- Goals ---
    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            val isNew = goal.id == 0L
            repo.saveGoal(goal)
            emitMessage(if (isNew) "Goal created" else "Goal updated")
        }
    }

    fun incrementGoal(goal: GoalEntity, delta: Int) {
        viewModelScope.launch {
            repo.incrementGoal(goal, delta)
            if (delta > 0 && goal.currentValue + delta >= goal.targetValue && !goal.isCompleted) {
                emitMessage("Goal achieved! Outstanding discipline!")
            }
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repo.deleteGoal(goal)
            emitMessage("Goal deleted")
        }
    }

    // --- Settings ---
    fun updateProfile(name: String, motto: String) {
        viewModelScope.launch {
            repo.preferences.updateProfile(name, motto)
            emitMessage("Profile updated")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repo.preferences.setThemeMode(mode)
        }
    }

    fun setStartOfWeek(dayOfWeek: DayOfWeek) {
        viewModelScope.launch {
            repo.preferences.setStartOfWeek(dayOfWeek)
            emitMessage("Week starts on ${dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }}")
        }
    }

    fun setDailyResetTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.preferences.setDailyResetTime(hour, minute)
            emitMessage("Daily reset time set to ${DateUtils.formatTime12h(hour, minute)}")
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setNotificationsEnabled(enabled)
            ReminderScheduler.rescheduleAll(app, repo)
            emitMessage(if (enabled) "Notifications enabled" else "Notifications paused")
        }
    }

    fun setHabitRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setHabitRemindersEnabled(enabled)
            ReminderScheduler.rescheduleAll(app, repo)
        }
    }

    fun setRoutineRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setRoutineRemindersEnabled(enabled)
            ReminderScheduler.rescheduleAll(app, repo)
        }
    }

    fun setNotificationSound(sound: NotificationSoundType) {
        viewModelScope.launch {
            repo.preferences.setNotificationSound(sound)
            NotificationChannels.ensureChannels(app, uiState.value.settings.vibrationEnabled)
            emitMessage("Notification sound: ${sound.label}")
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setVibrationEnabled(enabled)
            NotificationChannels.ensureChannels(app, enabled)
        }
    }

    fun sendTestNotification() {
        val sent = ReminderScheduler.showTestNotification(app, uiState.value.settings)
        emitMessage(
            if (sent) "Test notification sent!"
            else "Enable notification permission first"
        )
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            runCatching {
                repo.restoreFromBackupJson(rawJson)
                ReminderScheduler.rescheduleAll(app, repo)
            }.onSuccess {
                emitMessage("Backup restored successfully")
            }.onFailure { err ->
                emitMessage("Restore failed: ${err.message ?: "Invalid file"}")
            }
        }
    }

    fun resetAllData(restoreDefaults: Boolean) {
        viewModelScope.launch {
            repo.resetAllData(restoreDefaults)
            ReminderScheduler.rescheduleAll(app, repo)
            emitMessage(if (restoreDefaults) "App reset with default plan" else "All app data cleared")
        }
    }

    fun notifyMessage(msg: String) {
        emitMessage(msg)
    }

    private fun emitMessage(message: String) {
        _messages.tryEmit(message)
    }
}
