package com.dailydiscipline.app

import com.dailydiscipline.app.data.backup.AppBackupPayload
import com.dailydiscipline.app.data.backup.BackupSerializer
import com.dailydiscipline.app.data.local.DefaultDataProvider
import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.local.entity.RoutineLogEntity
import com.dailydiscipline.app.data.preferences.AppSettings
import com.dailydiscipline.app.domain.analytics.StatsCalculator
import com.dailydiscipline.app.domain.model.DayCalendarState
import com.dailydiscipline.app.domain.model.HabitFrequency
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.domain.model.NotificationSoundType
import com.dailydiscipline.app.domain.model.ThemeMode
import com.dailydiscipline.app.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

class DailyDisciplineUnitTest {

    @Test
    fun logicalToday_respectsCustomResetTimeAndTimezone() {
        val zone = ZoneId.of("Asia/Kolkata")
        val beforeReset = ZonedDateTime.of(2026, 12, 29, 2, 30, 0, 0, zone)
        val afterReset = ZonedDateTime.of(2026, 12, 29, 4, 0, 0, 0, zone)

        assertEquals(
            LocalDate.of(2026, 12, 28),
            DateUtils.getLogicalToday(resetHour = 4, resetMinute = 0, now = beforeReset)
        )
        assertEquals(
            LocalDate.of(2026, 12, 29),
            DateUtils.getLogicalToday(resetHour = 4, resetMinute = 0, now = afterReset)
        )
    }

    @Test
    fun formatTime12h_formatsBoundariesCorrectly() {
        assertEquals("12:00 AM", DateUtils.formatTime12h(0, 0))
        assertEquals("04:30 AM", DateUtils.formatTime12h(4, 30))
        assertEquals("12:15 PM", DateUtils.formatTime12h(12, 15))
        assertEquals("09:30 PM", DateUtils.formatTime12h(21, 30))
    }

    @Test
    fun frequencyScheduling_handlesDailyWeekdaysWeekendsAndCustom() {
        val start = "2026-12-01"
        val monday = LocalDate.of(2026, 12, 7)
        val saturday = LocalDate.of(2026, 12, 12)
        val beforeStart = LocalDate.of(2026, 11, 30)

        assertFalse(DateUtils.isScheduledForDate(HabitFrequency.DAILY, "", start, beforeStart))
        assertTrue(DateUtils.isScheduledForDate(HabitFrequency.DAILY, "", start, monday))
        assertTrue(DateUtils.isScheduledForDate(HabitFrequency.WEEKDAYS, "", start, monday))
        assertFalse(DateUtils.isScheduledForDate(HabitFrequency.WEEKDAYS, "", start, saturday))
        assertTrue(DateUtils.isScheduledForDate(HabitFrequency.WEEKENDS, "", start, saturday))
        assertFalse(DateUtils.isScheduledForDate(HabitFrequency.WEEKENDS, "", start, monday))
        assertTrue(DateUtils.isScheduledForDate(HabitFrequency.CUSTOM, "1,3,5", start, monday))
        assertFalse(DateUtils.isScheduledForDate(HabitFrequency.CUSTOM, "1,3,5", start, saturday))
    }

    @Test
    fun habitStats_skippedDaysPreserveStreakAndMissedBreaksStreak() {
        val start = LocalDate.of(2026, 12, 1)
        val today = LocalDate.of(2026, 12, 7)
        val habit = HabitEntity(
            id = 1L,
            name = "Morning Meditation",
            startDate = DateUtils.toIsoDate(start)
        )
        // Dec 1: completed, Dec 2: missed (breaks), Dec 3: completed, Dec 4: skipped (neutral),
        // Dec 5: completed, Dec 6: completed, Dec 7 (today): pending (preserves streak)
        val logs = listOf(
            HabitLogEntity(habitId = 1L, date = "2026-12-01", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1L, date = "2026-12-03", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1L, date = "2026-12-04", status = HabitStatus.SKIPPED.code),
            HabitLogEntity(habitId = 1L, date = "2026-12-05", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1L, date = "2026-12-06", status = HabitStatus.COMPLETED.code)
        )

        val stats = StatsCalculator.computeHabitStats(habit, logs, today)
        assertEquals(4, stats.completedCount)
        assertEquals(1, stats.skippedCount)
        assertEquals(1, stats.missedCount)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.longestStreak)
        // 4 completed out of (7 scheduled - 1 skipped) = 67%
        assertEquals(67, stats.successRate)
    }

    @Test
    fun dailyProgress_computesCountsAndPercentageExcludingSkipped() {
        val today = LocalDate.of(2026, 12, 10)
        val iso = DateUtils.toIsoDate(today)
        val habits = listOf(
            HabitEntity(id = 1, name = "Wake Up", startDate = iso),
            HabitEntity(id = 2, name = "Exercise", startDate = iso),
            HabitEntity(id = 3, name = "Read", startDate = iso),
            HabitEntity(id = 4, name = "Water", startDate = iso)
        )
        val logs = listOf(
            HabitLogEntity(habitId = 1, date = iso, status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 2, date = iso, status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 3, date = iso, status = HabitStatus.SKIPPED.code)
        )

        val summary = StatsCalculator.computeDailyProgress(habits, logs, today)
        assertEquals(4, summary.totalScheduled)
        assertEquals(2, summary.completed)
        assertEquals(1, summary.skipped)
        assertEquals(1, summary.remaining)
        // 2 / (4 - 1) = 67%
        assertEquals(67, summary.percentage)
    }

    @Test
    fun calendarStates_classifiesCompletedPartialMissedAndFuture() {
        val start = LocalDate.of(2026, 12, 1)
        val today = LocalDate.of(2026, 12, 3)
        val habits = listOf(
            HabitEntity(id = 1, name = "H1", startDate = DateUtils.toIsoDate(start)),
            HabitEntity(id = 2, name = "H2", startDate = DateUtils.toIsoDate(start))
        )
        val logs = listOf(
            HabitLogEntity(habitId = 1, date = "2026-12-01", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 2, date = "2026-12-01", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1, date = "2026-12-02", status = HabitStatus.COMPLETED.code)
        )

        val states = StatsCalculator.computeCalendarStates(YearMonth.of(2026, 12), habits, logs, today)
        assertEquals(DayCalendarState.COMPLETED, states[LocalDate.of(2026, 12, 1)])
        assertEquals(DayCalendarState.PARTIAL, states[LocalDate.of(2026, 12, 2)])
        assertEquals(DayCalendarState.MISSED, states[LocalDate.of(2026, 12, 3)])
        assertEquals(DayCalendarState.FUTURE, states[LocalDate.of(2026, 12, 4)])
    }

    @Test
    fun defaultData_matchesExpectedCounts() {
        assertEquals(10, DefaultDataProvider.defaultHabits().size)
        assertEquals(15, DefaultDataProvider.defaultRoutineItems().size)
        assertEquals(5, DefaultDataProvider.defaultGoals().size)
    }

    @Test
    fun fullReport_identifiesBestAndMostMissedHabits() {
        val start = LocalDate.of(2026, 12, 1)
        val today = LocalDate.of(2026, 12, 5)
        val h1 = HabitEntity(id = 1, name = "Meditation", category = "MINDFULNESS", startDate = DateUtils.toIsoDate(start))
        val h2 = HabitEntity(id = 2, name = "No Social Media", category = "DISCIPLINE", startDate = DateUtils.toIsoDate(start))
        val logs = listOf(
            HabitLogEntity(habitId = 1, date = "2026-12-01", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1, date = "2026-12-02", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1, date = "2026-12-03", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 1, date = "2026-12-04", status = HabitStatus.COMPLETED.code),
            HabitLogEntity(habitId = 2, date = "2026-12-01", status = HabitStatus.COMPLETED.code)
        )
        val report = StatsCalculator.computeFullReport(listOf(h1, h2), logs, today, DayOfWeek.MONDAY)
        assertEquals(5, report.totalCompletedAllTime)
        assertNotNull(report.bestHabit)
        assertEquals("Meditation", report.bestHabit?.habit?.name)
        assertNotNull(report.mostMissedHabit)
        assertEquals("No Social Media", report.mostMissedHabit?.habit?.name)
        assertTrue(report.consistencyScore in 0..100)
    }

    @Test
    fun backupSerializer_roundTripsAllEntitiesAndSettings() {
        val original = AppBackupPayload(
            settings = AppSettings(
                userName = "Aarav",
                userMotto = "Rise early, stay focused.",
                themeMode = ThemeMode.LIGHT,
                startOfWeek = DayOfWeek.SUNDAY,
                dailyResetHour = 3,
                dailyResetMinute = 30,
                notificationsEnabled = true,
                habitRemindersEnabled = true,
                routineRemindersEnabled = false,
                notificationSound = NotificationSoundType.ALARM,
                vibrationEnabled = true,
                seededInitialData = true
            ),
            habits = listOf(
                HabitEntity(id = 10, name = "Naam Jap", startDate = "2026-12-01", category = "MINDFULNESS")
            ),
            habitLogs = listOf(
                HabitLogEntity(id = 1, habitId = 10, date = "2026-12-01", status = HabitStatus.COMPLETED.code)
            ),
            routineItems = listOf(
                RoutineItemEntity(id = 20, title = "Wake Up", startHour = 4, startMinute = 30, durationMinutes = 15)
            ),
            routineLogs = listOf(
                RoutineLogEntity(id = 2, routineItemId = 20, date = "2026-12-01", isCompleted = true)
            ),
            journalEntries = listOf(
                JournalEntryEntity(id = 3, date = "2026-12-01", accomplished = "Stayed disciplined", mood = "GREAT")
            ),
            goals = listOf(
                GoalEntity(id = 4, title = "100 Days Meditation", targetValue = 100, currentValue = 12, startDate = "2026-12-01", targetDate = "2027-03-11")
            )
        )

        val json = BackupSerializer.toJson(original)
        val restored = BackupSerializer.fromJson(json)

        assertEquals("Aarav", restored.settings.userName)
        assertEquals(ThemeMode.LIGHT, restored.settings.themeMode)
        assertEquals(DayOfWeek.SUNDAY, restored.settings.startOfWeek)
        assertEquals(3, restored.settings.dailyResetHour)
        assertEquals(NotificationSoundType.ALARM, restored.settings.notificationSound)
        assertEquals(1, restored.habits.size)
        assertEquals("Naam Jap", restored.habits.first().name)
        assertEquals(1, restored.habitLogs.size)
        assertEquals(1, restored.routineItems.size)
        assertEquals(1, restored.routineLogs.size)
        assertEquals(1, restored.journalEntries.size)
        assertEquals("GREAT", restored.journalEntries.first().mood)
        assertEquals(1, restored.goals.size)
        assertEquals(12, restored.goals.first().currentValue)
    }

    @Test
    fun monthGridDates_alwaysAlignedToSevenColumns() {
        val grid = DateUtils.getMonthGridDates(YearMonth.of(2026, 12), DayOfWeek.MONDAY)
        assertEquals(0, grid.size % 7)
        assertEquals(31, grid.filterNotNull().size)
    }
}
