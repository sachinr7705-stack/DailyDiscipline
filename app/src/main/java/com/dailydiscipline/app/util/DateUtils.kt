package com.dailydiscipline.app.util

import com.dailydiscipline.app.domain.model.HabitFrequency
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateUtils {
    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val monthYearFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

    fun toIsoDate(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseIsoDate(value: String): LocalDate =
        runCatching { LocalDate.parse(value, isoDateFormatter) }.getOrElse { LocalDate.now() }

    /**
     * Returns the logical "today" respecting the user's configured daily reset time and timezone.
     * Example: if resetHour=4, resetMinute=0, then 2:30 AM counts as the previous day.
     */
    fun getLogicalToday(
        resetHour: Int = 0,
        resetMinute: Int = 0,
        now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ): LocalDate {
        val safeHour = resetHour.coerceIn(0, 23)
        val safeMinute = resetMinute.coerceIn(0, 59)
        val resetTime = LocalTime.of(safeHour, safeMinute)
        return if (now.toLocalTime().isBefore(resetTime)) {
            now.toLocalDate().minusDays(1)
        } else {
            now.toLocalDate()
        }
    }

    fun formatDisplayDate(date: LocalDate): String = date.format(displayDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatMonthYear(yearMonth: YearMonth): String = yearMonth.format(monthYearFormatter)

    fun formatTime12h(hour: Int, minute: Int): String {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val amPm = if (safeHour < 12) "AM" else "PM"
        val displayHour = when {
            safeHour == 0 -> 12
            safeHour > 12 -> safeHour - 12
            else -> safeHour
        }
        return String.format(Locale.US, "%02d:%02d %s", displayHour, safeMinute, amPm)
    }

    fun formatTimeShort(minutesOfDay: Int): String {
        val clamped = ((minutesOfDay % 1440) + 1440) % 1440
        return formatTime12h(clamped / 60, clamped % 60)
    }

    fun minutesOfDay(hour: Int, minute: Int): Int = hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)

    fun greetingForHour(hour: Int): Pair<String, String> = when (hour) {
        in 4..11 -> "Good Morning!" to "Today is your opportunity to become better."
        in 12..16 -> "Good Afternoon!" to "Stay focused and protect your momentum."
        in 17..20 -> "Good Evening!" to "Finish strong. Small wins compound daily."
        else -> "Good Night!" to "Reflect with gratitude and rest well for tomorrow."
    }

    fun isScheduledForDate(
        frequency: HabitFrequency,
        customDaysCsv: String,
        startDateIso: String,
        date: LocalDate
    ): Boolean {
        val startDate = parseIsoDate(startDateIso)
        if (date.isBefore(startDate)) return false
        return when (frequency) {
            HabitFrequency.DAILY -> true
            HabitFrequency.WEEKDAYS -> date.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
            HabitFrequency.WEEKENDS -> date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
            HabitFrequency.CUSTOM -> {
                val days = parseCustomDays(customDaysCsv)
                if (days.isEmpty()) true else date.dayOfWeek.value in days
            }
        }
    }

    fun parseCustomDays(csv: String): Set<Int> {
        if (csv.isBlank()) return emptySet()
        return csv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
    }

    fun formatCustomDays(days: Set<Int>): String =
        days.filter { it in 1..7 }.sorted().joinToString(",")

    fun frequencySummary(frequency: HabitFrequency, customDaysCsv: String): String = when (frequency) {
        HabitFrequency.DAILY -> "Daily"
        HabitFrequency.WEEKDAYS -> "Mon–Fri"
        HabitFrequency.WEEKENDS -> "Sat–Sun"
        HabitFrequency.CUSTOM -> {
            val days = parseCustomDays(customDaysCsv).sorted()
            if (days.isEmpty() || days.size == 7) "Daily"
            else days.joinToString(", ") {
                DayOfWeek.of(it).getDisplayName(TextStyle.SHORT, Locale.getDefault())
            }
        }
    }

    /**
     * Returns the 7 dates belonging to the week containing [referenceDate], starting on [startOfWeekDay].
     */
    fun getWeekDates(referenceDate: LocalDate, startOfWeekDay: DayOfWeek): List<LocalDate> {
        var weekStart = referenceDate
        while (weekStart.dayOfWeek != startOfWeekDay) {
            weekStart = weekStart.minusDays(1)
        }
        return (0..6).map { weekStart.plusDays(it.toLong()) }
    }

    /**
     * Returns weekday header order starting from [startOfWeekDay] (MONDAY or SUNDAY).
     */
    fun orderedWeekDays(startOfWeekDay: DayOfWeek): List<DayOfWeek> =
        (0..6).map { startOfWeekDay.plus(it.toLong()) }

    /**
     * Returns a padded list of nullable LocalDate cells representing a monthly calendar grid.
     */
    fun getMonthGridDates(yearMonth: YearMonth, startOfWeekDay: DayOfWeek): List<LocalDate?> {
        val firstDay = yearMonth.atDay(1)
        val leadingEmpty = ((firstDay.dayOfWeek.value - startOfWeekDay.value) + 7) % 7
        val totalDays = yearMonth.lengthOfMonth()
        val cells = mutableListOf<LocalDate?>()
        repeat(leadingEmpty) { cells.add(null) }
        for (day in 1..totalDays) {
            cells.add(yearMonth.atDay(day))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun nextAlarmEpochMillis(
        hour: Int,
        minute: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
        now: ZonedDateTime = ZonedDateTime.now(zoneId)
    ): Long {
        var candidate = ZonedDateTime.of(
            LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))),
            zoneId
        )
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }
        return candidate.toInstant().toEpochMilli()
    }
}
