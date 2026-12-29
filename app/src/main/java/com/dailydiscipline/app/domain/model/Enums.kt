package com.dailydiscipline.app.domain.model

enum class HabitStatus(val code: String, val label: String) {
    COMPLETED("COMPLETED", "Completed"),
    SKIPPED("SKIPPED", "Skipped");

    companion object {
        fun fromCode(code: String?): HabitStatus? =
            entries.firstOrNull { it.code == code }
    }
}

enum class HabitFrequency(val code: String, val label: String) {
    DAILY("DAILY", "Every Day"),
    WEEKDAYS("WEEKDAYS", "Weekdays"),
    WEEKENDS("WEEKENDS", "Weekends"),
    CUSTOM("CUSTOM", "Custom Days");

    companion object {
        fun fromCode(code: String?): HabitFrequency =
            entries.firstOrNull { it.code == code } ?: DAILY
    }
}

enum class HabitCategory(val code: String, val label: String, val colorHex: Long) {
    DISCIPLINE("DISCIPLINE", "Discipline", 0xFF8B5CF6),
    MINDFULNESS("MINDFULNESS", "Mindfulness", 0xFFA78BFA),
    FITNESS("FITNESS", "Fitness", 0xFF10B981),
    HEALTH("HEALTH", "Health", 0xFF22C55E),
    HYDRATION("HYDRATION", "Hydration", 0xFF38BDF8),
    LEARNING("LEARNING", "Learning", 0xFF60A5FA),
    PRODUCTIVITY("PRODUCTIVITY", "Productivity", 0xFFF59E0B),
    SLEEP("SLEEP", "Sleep", 0xFF6366F1),
    PERSONAL("PERSONAL", "Personal", 0xFFEC4899);

    companion object {
        fun fromCode(code: String?): HabitCategory =
            entries.firstOrNull { it.code == code } ?: DISCIPLINE
    }
}

enum class JournalMood(val code: String, val label: String, val score: Int, val colorHex: Long) {
    GREAT("GREAT", "Great", 5, 0xFF10B981),
    GOOD("GOOD", "Good", 4, 0xFF34D399),
    OKAY("OKAY", "Okay", 3, 0xFFF59E0B),
    LOW("LOW", "Low", 2, 0xFFFB923C),
    TOUGH("TOUGH", "Tough", 1, 0xFFEF4444);

    companion object {
        fun fromCode(code: String?): JournalMood =
            entries.firstOrNull { it.code == code } ?: GOOD
    }
}

enum class ThemeMode(val code: String, val label: String) {
    DARK("DARK", "Dark"),
    LIGHT("LIGHT", "Light"),
    SYSTEM("SYSTEM", "System");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: DARK
    }
}

enum class NotificationSoundType(val code: String, val label: String) {
    DEFAULT("DEFAULT", "Default Notification"),
    ALARM("ALARM", "Gentle Alarm"),
    SILENT("SILENT", "Silent");

    companion object {
        fun fromCode(code: String?): NotificationSoundType =
            entries.firstOrNull { it.code == code } ?: DEFAULT
    }
}

enum class DayCalendarState {
    COMPLETED,
    PARTIAL,
    MISSED,
    EMPTY,
    FUTURE
}
