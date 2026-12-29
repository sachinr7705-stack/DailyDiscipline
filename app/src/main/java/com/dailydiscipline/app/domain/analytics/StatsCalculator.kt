package com.dailydiscipline.app.domain.analytics

import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.domain.model.DayCalendarState
import com.dailydiscipline.app.domain.model.HabitCategory
import com.dailydiscipline.app.domain.model.HabitFrequency
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

data class DailyProgressSummary(
    val date: LocalDate,
    val totalScheduled: Int,
    val completed: Int,
    val skipped: Int,
    val remaining: Int,
    val percentage: Int
)

data class HabitStats(
    val habit: HabitEntity,
    val totalScheduledDays: Int,
    val completedCount: Int,
    val skippedCount: Int,
    val missedCount: Int,
    val successRate: Int,
    val currentStreak: Int,
    val longestStreak: Int
)

data class CategoryStat(
    val category: HabitCategory,
    val completedCount: Int,
    val totalScheduled: Int,
    val percentage: Int
)

data class DayBarMetric(
    val date: LocalDate,
    val label: String,
    val completed: Int,
    val total: Int,
    val percentage: Int
)

data class AnalyticsReport(
    val totalCompletedAllTime: Int,
    val currentOverallStreak: Int,
    val longestOverallStreak: Int,
    val weeklyPerformance: Int,
    val previousWeekPerformance: Int,
    val monthlyPerformance: Int,
    val consistencyScore: Int,
    val bestHabit: HabitStats?,
    val mostMissedHabit: HabitStats?,
    val habitStatsList: List<HabitStats>,
    val categoryStats: List<CategoryStat>,
    val weeklyBars: List<DayBarMetric>,
    val monthlyBars: List<DayBarMetric>
)

object StatsCalculator {

    private fun buildLogLookup(logs: List<HabitLogEntity>): Map<Pair<Long, String>, HabitStatus> {
        val map = HashMap<Pair<Long, String>, HabitStatus>(logs.size)
        for (log in logs) {
            val status = HabitStatus.fromCode(log.status) ?: continue
            map[log.habitId to log.date] = status
        }
        return map
    }

    fun scheduledHabitsForDate(habits: List<HabitEntity>, date: LocalDate): List<HabitEntity> {
        return habits.filter { habit ->
            habit.isActive && DateUtils.isScheduledForDate(
                frequency = HabitFrequency.fromCode(habit.frequency),
                customDaysCsv = habit.customDaysCsv,
                startDateIso = habit.startDate,
                date = date
            )
        }
    }

    fun computeDailyProgress(
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>,
        date: LocalDate,
        lookup: Map<Pair<Long, String>, HabitStatus> = buildLogLookup(logs)
    ): DailyProgressSummary {
        val scheduled = scheduledHabitsForDate(habits, date)
        val dateIso = DateUtils.toIsoDate(date)
        var completed = 0
        var skipped = 0
        for (habit in scheduled) {
            when (lookup[habit.id to dateIso]) {
                HabitStatus.COMPLETED -> completed++
                HabitStatus.SKIPPED -> skipped++
                null -> Unit
            }
        }
        val effectiveTotal = (scheduled.size - skipped).coerceAtLeast(0)
        val remaining = (scheduled.size - completed - skipped).coerceAtLeast(0)
        val percentage = when {
            scheduled.isEmpty() -> 0
            effectiveTotal == 0 -> if (skipped > 0) 100 else 0
            else -> ((completed.toFloat() / effectiveTotal.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }
        return DailyProgressSummary(
            date = date,
            totalScheduled = scheduled.size,
            completed = completed,
            skipped = skipped,
            remaining = remaining,
            percentage = percentage
        )
    }

    /**
     * Computes a habit's individual current streak and longest streak up to [today].
     * Skipped days preserve a streak without inflating it.
     */
    fun computeHabitStats(
        habit: HabitEntity,
        logs: List<HabitLogEntity>,
        today: LocalDate,
        lookup: Map<Pair<Long, String>, HabitStatus> = buildLogLookup(logs)
    ): HabitStats {
        val startDate = DateUtils.parseIsoDate(habit.startDate)
        val effectiveStart = if (startDate.isAfter(today)) today else startDate
        val frequency = HabitFrequency.fromCode(habit.frequency)

        var totalScheduled = 0
        var completed = 0
        var skipped = 0
        var runningStreak = 0
        var longestStreak = 0

        var cursor = effectiveStart
        while (!cursor.isAfter(today)) {
            if (DateUtils.isScheduledForDate(frequency, habit.customDaysCsv, habit.startDate, cursor)) {
                totalScheduled++
                when (lookup[habit.id to DateUtils.toIsoDate(cursor)]) {
                    HabitStatus.COMPLETED -> {
                        completed++
                        runningStreak++
                        if (runningStreak > longestStreak) longestStreak = runningStreak
                    }
                    HabitStatus.SKIPPED -> {
                        skipped++
                        // Skipped days neither add to nor break streak.
                    }
                    null -> {
                        // Today still in progress does not break an active streak.
                        if (cursor != today) {
                            runningStreak = 0
                        }
                    }
                }
            }
            cursor = cursor.plusDays(1)
        }

        val effectiveScheduledPast = run {
            var count = 0
            var c = effectiveStart
            while (!c.isAfter(today)) {
                if (DateUtils.isScheduledForDate(frequency, habit.customDaysCsv, habit.startDate, c)) {
                    val status = lookup[habit.id to DateUtils.toIsoDate(c)]
                    if (c != today || status != null) {
                        count++
                    }
                }
                c = c.plusDays(1)
            }
            count
        }
        val missed = (effectiveScheduledPast - completed - skipped).coerceAtLeast(0)
        val denominator = (totalScheduled - skipped).coerceAtLeast(0)
        val successRate = if (denominator == 0) {
            if (completed > 0) 100 else 0
        } else {
            ((completed.toFloat() / denominator.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }

        // Compute current streak backwards from today so pending today preserves yesterday's streak.
        var currentStreak = 0
        var backCursor = today
        var guard = 0
        while (!backCursor.isBefore(effectiveStart) && guard < 1825) {
            guard++
            if (DateUtils.isScheduledForDate(frequency, habit.customDaysCsv, habit.startDate, backCursor)) {
                val status = lookup[habit.id to DateUtils.toIsoDate(backCursor)]
                when (status) {
                    HabitStatus.COMPLETED -> currentStreak++
                    HabitStatus.SKIPPED -> Unit // Neutral
                    null -> {
                        if (backCursor != today) break
                    }
                }
            }
            backCursor = backCursor.minusDays(1)
        }

        return HabitStats(
            habit = habit,
            totalScheduledDays = totalScheduled,
            completedCount = completed,
            skippedCount = skipped,
            missedCount = missed,
            successRate = successRate,
            currentStreak = currentStreak,
            longestStreak = maxOf(longestStreak, currentStreak)
        )
    }

    /**
     * A day counts toward the overall discipline streak when at least 1 habit is completed
     * and completion percentage >= 50% (or all scheduled habits are done).
     */
    fun isDaySuccessfulForStreak(summary: DailyProgressSummary): Boolean {
        if (summary.totalScheduled == 0) return false
        return summary.completed > 0 && summary.percentage >= 50
    }

    fun computeOverallStreaks(
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>,
        today: LocalDate,
        lookup: Map<Pair<Long, String>, HabitStatus> = buildLogLookup(logs)
    ): Pair<Int, Int> {
        val activeHabits = habits.filter { it.isActive }
        if (activeHabits.isEmpty()) return 0 to 0

        val earliestStart = activeHabits
            .map { DateUtils.parseIsoDate(it.startDate) }
            .minOrNull() ?: today
        val earliestLog = logs.map { DateUtils.parseIsoDate(it.date) }.minOrNull()
        val scanStart = listOfNotNull(earliestStart, earliestLog).minOrNull()?.let {
            if (it.isBefore(today.minusDays(365))) today.minusDays(365) else it
        } ?: today

        var longest = 0
        var running = 0
        var cursor = scanStart
        while (!cursor.isAfter(today)) {
            val summary = computeDailyProgress(activeHabits, logs, cursor, lookup)
            when {
                isDaySuccessfulForStreak(summary) -> {
                    running++
                    if (running > longest) longest = running
                }
                summary.totalScheduled == 0 -> Unit
                cursor == today -> Unit
                else -> running = 0
            }
            cursor = cursor.plusDays(1)
        }

        var current = 0
        var back = today
        var guard = 0
        while (!back.isBefore(scanStart) && guard < 366) {
            guard++
            val summary = computeDailyProgress(activeHabits, logs, back, lookup)
            when {
                isDaySuccessfulForStreak(summary) -> current++
                summary.totalScheduled == 0 -> Unit
                back == today -> Unit
                else -> break
            }
            back = back.minusDays(1)
        }
        return current to maxOf(longest, current)
    }

    fun computeCalendarStates(
        yearMonth: YearMonth,
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>,
        today: LocalDate
    ): Map<LocalDate, DayCalendarState> {
        val lookup = buildLogLookup(logs)
        val result = HashMap<LocalDate, DayCalendarState>(yearMonth.lengthOfMonth())
        for (day in 1..yearMonth.lengthOfMonth()) {
            val date = yearMonth.atDay(day)
            if (date.isAfter(today)) {
                result[date] = DayCalendarState.FUTURE
                continue
            }
            val summary = computeDailyProgress(habits, logs, date, lookup)
            result[date] = when {
                summary.totalScheduled == 0 -> DayCalendarState.EMPTY
                summary.completed > 0 && summary.percentage == 100 -> DayCalendarState.COMPLETED
                summary.completed > 0 || summary.skipped > 0 -> DayCalendarState.PARTIAL
                else -> DayCalendarState.MISSED
            }
        }
        return result
    }

    fun computeFullReport(
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>,
        today: LocalDate,
        startOfWeek: DayOfWeek
    ): AnalyticsReport {
        val lookup = buildLogLookup(logs)
        val totalCompletedAllTime = logs.count { it.status == HabitStatus.COMPLETED.code }
        val (currentStreak, longestStreak) = computeOverallStreaks(habits, logs, today, lookup)

        val currentWeekDates = DateUtils.getWeekDates(today, startOfWeek)
        val weeklyBars = currentWeekDates.map { date ->
            val summary = computeDailyProgress(habits, logs, date, lookup)
            val shortLabel = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            DayBarMetric(
                date = date,
                label = shortLabel,
                completed = summary.completed,
                total = summary.totalScheduled,
                percentage = if (date.isAfter(today)) 0 else summary.percentage
            )
        }

        val elapsedWeekDays = currentWeekDates.filter { !it.isAfter(today) }
        val weeklyPerformance = elapsedWeekDays
            .map { computeDailyProgress(habits, logs, it, lookup) }
            .filter { it.totalScheduled > 0 }
            .let { list ->
                if (list.isEmpty()) 0 else list.map { it.percentage }.average().roundToInt()
            }

        val prevWeekDates = DateUtils.getWeekDates(today.minusDays(7), startOfWeek)
        val previousWeekPerformance = prevWeekDates
            .map { computeDailyProgress(habits, logs, it, lookup) }
            .filter { it.totalScheduled > 0 }
            .let { list ->
                if (list.isEmpty()) 0 else list.map { it.percentage }.average().roundToInt()
            }

        val last30Days = (29 downTo 0).map { today.minusDays(it.toLong()) }
        val monthlyBars = last30Days.map { date ->
            val summary = computeDailyProgress(habits, logs, date, lookup)
            DayBarMetric(
                date = date,
                label = date.dayOfMonth.toString(),
                completed = summary.completed,
                total = summary.totalScheduled,
                percentage = summary.percentage
            )
        }

        val monthlyPerformance = monthlyBars
            .filter { it.total > 0 }
            .let { list ->
                if (list.isEmpty()) 0 else list.map { it.percentage }.average().roundToInt()
            }

        val activeHabits = habits.filter { it.isActive }
        val habitStatsList = activeHabits
            .map { computeHabitStats(it, logs, today, lookup) }
            .sortedByDescending { it.successRate }

        val bestHabit = habitStatsList
            .filter { it.completedCount > 0 }
            .maxWithOrNull(compareBy<HabitStats> { it.successRate }.thenBy { it.completedCount })

        val mostMissedHabit = habitStatsList
            .filter { it.missedCount > 0 }
            .maxWithOrNull(compareBy<HabitStats> { it.missedCount }.thenBy { -it.successRate })

        val categoryStats = habitStatsList
            .groupBy { HabitCategory.fromCode(it.habit.category) }
            .map { (cat, list) ->
                val completed = list.sumOf { it.completedCount }
                val total = list.sumOf { (it.totalScheduledDays - it.skippedCount).coerceAtLeast(0) }
                val pct = if (total == 0) 0 else ((completed.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
                CategoryStat(cat, completed, total, pct)
            }
            .sortedByDescending { it.percentage }

        // Consistency score blends monthly performance (65%), weekly performance (25%), and streak bonus (10%)
        val streakBonus = (currentStreak.coerceAtMost(30) / 30f) * 100f
        val consistencyScore = ((monthlyPerformance * 0.65f) + (weeklyPerformance * 0.25f) + (streakBonus * 0.10f))
            .roundToInt()
            .coerceIn(0, 100)

        return AnalyticsReport(
            totalCompletedAllTime = totalCompletedAllTime,
            currentOverallStreak = currentStreak,
            longestOverallStreak = longestStreak,
            weeklyPerformance = weeklyPerformance,
            previousWeekPerformance = previousWeekPerformance,
            monthlyPerformance = monthlyPerformance,
            consistencyScore = consistencyScore,
            bestHabit = bestHabit,
            mostMissedHabit = mostMissedHabit,
            habitStatsList = habitStatsList,
            categoryStats = categoryStats,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars
        )
    }
}
