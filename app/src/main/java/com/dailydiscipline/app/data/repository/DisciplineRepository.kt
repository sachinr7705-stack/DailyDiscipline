package com.dailydiscipline.app.data.repository

import androidx.room.withTransaction
import com.dailydiscipline.app.data.backup.AppBackupPayload
import com.dailydiscipline.app.data.backup.BackupSerializer
import com.dailydiscipline.app.data.local.DailyDisciplineDatabase
import com.dailydiscipline.app.data.local.DefaultDataProvider
import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.local.entity.RoutineLogEntity
import com.dailydiscipline.app.data.preferences.AppSettings
import com.dailydiscipline.app.data.preferences.UserPreferencesRepository
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DisciplineRepository(
    private val db: DailyDisciplineDatabase,
    val preferences: UserPreferencesRepository
) {
    private val habitDao = db.habitDao()
    private val habitLogDao = db.habitLogDao()
    private val routineDao = db.routineDao()
    private val journalDao = db.journalDao()
    private val goalDao = db.goalDao()

    val settingsFlow: Flow<AppSettings> = preferences.settingsFlow
    val allHabitsFlow: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    val allHabitLogsFlow: Flow<List<HabitLogEntity>> = habitLogDao.observeAllLogs()
    val allRoutineItemsFlow: Flow<List<RoutineItemEntity>> = routineDao.observeAllRoutineItems()
    val allJournalEntriesFlow: Flow<List<JournalEntryEntity>> = journalDao.observeAllEntries()
    val allGoalsFlow: Flow<List<GoalEntity>> = goalDao.observeAllGoals()

    fun observeRoutineLogsForDate(dateIso: String): Flow<List<RoutineLogEntity>> =
        routineDao.observeRoutineLogsForDate(dateIso)

    fun observeLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>> =
        habitLogDao.observeLogsForHabit(habitId)

    suspend fun ensureSeeded() {
        val currentSettings = preferences.settingsFlow.first()
        if (!currentSettings.seededInitialData) {
            val today = DateUtils.getLogicalToday(
                currentSettings.dailyResetHour,
                currentSettings.dailyResetMinute
            )
            db.withTransaction {
                if (habitDao.getAllHabitsOnce().isEmpty()) {
                    habitDao.insertHabits(DefaultDataProvider.defaultHabits(today))
                }
                if (routineDao.getAllRoutineItemsOnce().isEmpty()) {
                    routineDao.insertRoutineItems(DefaultDataProvider.defaultRoutineItems())
                }
                if (goalDao.getAllGoalsOnce().isEmpty()) {
                    goalDao.insertGoals(DefaultDataProvider.defaultGoals(today))
                }
            }
            preferences.markSeeded()
        }
    }

    // --- Habits ---
    suspend fun saveHabit(habit: HabitEntity): Long {
        return if (habit.id == 0L) {
            habitDao.insertHabit(habit)
        } else {
            habitDao.updateHabit(habit)
            habit.id
        }
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        habitDao.deleteHabit(habit)
    }

    suspend fun toggleHabitActive(habit: HabitEntity) {
        habitDao.updateHabit(habit.copy(isActive = !habit.isActive))
    }

    suspend fun getActiveHabitsOnce(): List<HabitEntity> = habitDao.getActiveHabitsOnce()
    suspend fun getHabitById(id: Long): HabitEntity? = habitDao.getHabitById(id)

    suspend fun setHabitStatus(habitId: Long, date: LocalDate, status: HabitStatus?) {
        val iso = DateUtils.toIsoDate(date)
        if (status == null) {
            habitLogDao.deleteLog(habitId, iso)
        } else {
            val existing = habitLogDao.getLogForHabitOnDate(habitId, iso)
            habitLogDao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    date = iso,
                    status = status.code,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleHabitCompleted(habitId: Long, date: LocalDate) {
        val iso = DateUtils.toIsoDate(date)
        val existing = habitLogDao.getLogForHabitOnDate(habitId, iso)
        if (existing?.status == HabitStatus.COMPLETED.code) {
            habitLogDao.deleteLog(habitId, iso)
        } else {
            habitLogDao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    date = iso,
                    status = HabitStatus.COMPLETED.code,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleHabitSkipped(habitId: Long, date: LocalDate) {
        val iso = DateUtils.toIsoDate(date)
        val existing = habitLogDao.getLogForHabitOnDate(habitId, iso)
        if (existing?.status == HabitStatus.SKIPPED.code) {
            habitLogDao.deleteLog(habitId, iso)
        } else {
            habitLogDao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    date = iso,
                    status = HabitStatus.SKIPPED.code,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Routine ---
    suspend fun saveRoutineItem(item: RoutineItemEntity): Long {
        return if (item.id == 0L) {
            routineDao.insertRoutineItem(item)
        } else {
            routineDao.updateRoutineItem(item)
            item.id
        }
    }

    suspend fun deleteRoutineItem(item: RoutineItemEntity) {
        routineDao.deleteRoutineItem(item)
    }

    suspend fun getActiveRoutineItemsOnce(): List<RoutineItemEntity> =
        routineDao.getActiveRoutineItemsOnce()

    suspend fun toggleRoutineCompleted(itemId: Long, date: LocalDate) {
        val iso = DateUtils.toIsoDate(date)
        val existing = routineDao.getRoutineLog(itemId, iso)
        if (existing?.isCompleted == true) {
            routineDao.deleteRoutineLog(itemId, iso)
        } else {
            routineDao.upsertRoutineLog(
                RoutineLogEntity(
                    id = existing?.id ?: 0,
                    routineItemId = itemId,
                    date = iso,
                    isCompleted = true,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun resetRoutineToDefault() {
        db.withTransaction {
            routineDao.clearAllRoutineLogs()
            routineDao.clearAllRoutineItems()
            routineDao.insertRoutineItems(DefaultDataProvider.defaultRoutineItems())
        }
    }

    // --- Journal ---
    suspend fun saveJournalEntry(entry: JournalEntryEntity) {
        val existing = journalDao.getEntryForDate(entry.date)
        journalDao.upsertEntry(
            entry.copy(
                id = existing?.id ?: entry.id,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteJournalEntry(entry: JournalEntryEntity) {
        journalDao.deleteEntry(entry)
    }

    // --- Goals ---
    suspend fun saveGoal(goal: GoalEntity): Long {
        val normalized = goal.copy(
            currentValue = goal.currentValue.coerceIn(0, goal.targetValue.coerceAtLeast(1)),
            isCompleted = goal.currentValue >= goal.targetValue
        )
        return if (normalized.id == 0L) {
            goalDao.insertGoal(normalized)
        } else {
            goalDao.updateGoal(normalized)
            normalized.id
        }
    }

    suspend fun incrementGoal(goal: GoalEntity, delta: Int) {
        val next = (goal.currentValue + delta).coerceIn(0, goal.targetValue.coerceAtLeast(1))
        goalDao.updateGoal(
            goal.copy(
                currentValue = next,
                isCompleted = next >= goal.targetValue
            )
        )
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        goalDao.deleteGoal(goal)
    }

    // --- Backup / Restore / Reset ---
    suspend fun exportBackupJson(): String {
        val payload = AppBackupPayload(
            settings = preferences.settingsFlow.first(),
            habits = habitDao.getAllHabitsOnce(),
            habitLogs = habitLogDao.getAllLogsOnce(),
            routineItems = routineDao.getAllRoutineItemsOnce(),
            routineLogs = routineDao.getAllRoutineLogsOnce(),
            journalEntries = journalDao.getAllEntriesOnce(),
            goals = goalDao.getAllGoalsOnce()
        )
        return BackupSerializer.toJson(payload)
    }

    suspend fun restoreFromBackupJson(rawJson: String) {
        val payload = BackupSerializer.fromJson(rawJson)
        val validHabitIds = payload.habits.map { it.id }.toSet()
        val validRoutineIds = payload.routineItems.map { it.id }.toSet()

        db.withTransaction {
            habitLogDao.clearAllLogs()
            habitDao.clearAllHabits()
            routineDao.clearAllRoutineLogs()
            routineDao.clearAllRoutineItems()
            journalDao.clearAllEntries()
            goalDao.clearAllGoals()

            habitDao.insertHabits(payload.habits)
            habitLogDao.insertLogs(payload.habitLogs.filter { it.habitId in validHabitIds })
            routineDao.insertRoutineItems(payload.routineItems)
            routineDao.insertRoutineLogs(payload.routineLogs.filter { it.routineItemId in validRoutineIds })
            journalDao.insertEntries(payload.journalEntries)
            goalDao.insertGoals(payload.goals)
        }
        preferences.replaceAllSettings(payload.settings)
    }

    suspend fun resetAllData(restoreDefaults: Boolean) {
        val today = LocalDate.now()
        db.withTransaction {
            habitLogDao.clearAllLogs()
            habitDao.clearAllHabits()
            routineDao.clearAllRoutineLogs()
            routineDao.clearAllRoutineItems()
            journalDao.clearAllEntries()
            goalDao.clearAllGoals()

            if (restoreDefaults) {
                habitDao.insertHabits(DefaultDataProvider.defaultHabits(today))
                routineDao.insertRoutineItems(DefaultDataProvider.defaultRoutineItems())
                goalDao.insertGoals(DefaultDataProvider.defaultGoals(today))
            }
        }
        preferences.resetSettings(keepSeededFlag = true)
    }
}
