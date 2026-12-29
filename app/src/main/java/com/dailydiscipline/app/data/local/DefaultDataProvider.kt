package com.dailydiscipline.app.data.local

import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalDate

object DefaultDataProvider {

    fun defaultHabits(startDate: LocalDate = LocalDate.now()): List<HabitEntity> {
        val startIso = DateUtils.toIsoDate(startDate)
        return listOf(
            HabitEntity(
                name = "Wake Up Early",
                description = "Rise at 4:30 AM and start the day with purpose.",
                iconName = "wb_sunny",
                category = "DISCIPLINE",
                colorHex = 0xFFF59E0B,
                targetHour = 4,
                targetMinute = 30,
                frequency = "DAILY",
                reminderEnabled = true,
                reminderHour = 4,
                reminderMinute = 30,
                startDate = startIso,
                sortOrder = 0
            ),
            HabitEntity(
                name = "Morning Meditation",
                description = "Sit calmly in silence and focus on your breath for 15 minutes.",
                iconName = "self_improvement",
                category = "MINDFULNESS",
                colorHex = 0xFFA78BFA,
                targetHour = 5,
                targetMinute = 0,
                frequency = "DAILY",
                reminderEnabled = true,
                reminderHour = 5,
                reminderMinute = 0,
                startDate = startIso,
                sortOrder = 1
            ),
            HabitEntity(
                name = "Naam Jap",
                description = "Devoted mindful chanting for inner peace and clarity.",
                iconName = "spa",
                category = "MINDFULNESS",
                colorHex = 0xFF8B5CF6,
                targetHour = 5,
                targetMinute = 15,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 5,
                reminderMinute = 15,
                startDate = startIso,
                sortOrder = 2
            ),
            HabitEntity(
                name = "Exercise",
                description = "30 minutes of strength, cardio, or stretching.",
                iconName = "fitness_center",
                category = "FITNESS",
                colorHex = 0xFF10B981,
                targetHour = 5,
                targetMinute = 30,
                frequency = "DAILY",
                reminderEnabled = true,
                reminderHour = 5,
                reminderMinute = 30,
                startDate = startIso,
                sortOrder = 3
            ),
            HabitEntity(
                name = "Reading Books",
                description = "Read at least 20 pages of a meaningful book.",
                iconName = "menu_book",
                category = "LEARNING",
                colorHex = 0xFF60A5FA,
                targetHour = 6,
                targetMinute = 0,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 6,
                reminderMinute = 0,
                startDate = startIso,
                sortOrder = 4
            ),
            HabitEntity(
                name = "Drink Water",
                description = "Stay hydrated with at least 3 liters of water throughout the day.",
                iconName = "water_drop",
                category = "HYDRATION",
                colorHex = 0xFF38BDF8,
                targetHour = 7,
                targetMinute = 30,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 9,
                reminderMinute = 0,
                startDate = startIso,
                sortOrder = 5
            ),
            HabitEntity(
                name = "Study / Learn New Skills",
                description = "Dedicated deep focus block to build valuable skills.",
                iconName = "school",
                category = "LEARNING",
                colorHex = 0xFF3B82F6,
                targetHour = 8,
                targetMinute = 0,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 8,
                reminderMinute = 0,
                startDate = startIso,
                sortOrder = 6
            ),
            HabitEntity(
                name = "Work on Personal Goals",
                description = "Take concrete daily action toward your biggest goals.",
                iconName = "flag",
                category = "PRODUCTIVITY",
                colorHex = 0xFFEC4899,
                targetHour = 14,
                targetMinute = 0,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 14,
                reminderMinute = 0,
                startDate = startIso,
                sortOrder = 7
            ),
            HabitEntity(
                name = "Avoid Social Media",
                description = "Protect your attention from mindless scrolling.",
                iconName = "phone_disabled",
                category = "DISCIPLINE",
                colorHex = 0xFFEF4444,
                targetHour = 20,
                targetMinute = 30,
                frequency = "DAILY",
                reminderEnabled = false,
                reminderHour = 20,
                reminderMinute = 30,
                startDate = startIso,
                sortOrder = 8
            ),
            HabitEntity(
                name = "Sleep on Time",
                description = "Wind down screens and be in bed by 9:30 PM.",
                iconName = "bedtime",
                category = "SLEEP",
                colorHex = 0xFF6366F1,
                targetHour = 21,
                targetMinute = 30,
                frequency = "DAILY",
                reminderEnabled = true,
                reminderHour = 21,
                reminderMinute = 15,
                startDate = startIso,
                sortOrder = 9
            )
        )
    }

    fun defaultRoutineItems(): List<RoutineItemEntity> = listOf(
        RoutineItemEntity(title = "Wake Up", description = "Drink a glass of warm water and make your bed.", iconName = "wb_sunny", category = "DISCIPLINE", startHour = 4, startMinute = 30, durationMinutes = 15, reminderEnabled = true),
        RoutineItemEntity(title = "Freshen Up", description = "Oral hygiene, wash face, and prepare for morning practice.", iconName = "water_drop", category = "HEALTH", startHour = 4, startMinute = 45, durationMinutes = 15, reminderEnabled = false),
        RoutineItemEntity(title = "Naam Jap / Meditation", description = "Quiet mindfulness, gratitude, and spiritual focus.", iconName = "self_improvement", category = "MINDFULNESS", startHour = 5, startMinute = 0, durationMinutes = 30, reminderEnabled = true),
        RoutineItemEntity(title = "Exercise", description = "Workout, yoga, running, or bodyweight training.", iconName = "fitness_center", category = "FITNESS", startHour = 5, startMinute = 30, durationMinutes = 30, reminderEnabled = true),
        RoutineItemEntity(title = "Reading", description = "Read non-fiction, self-growth, or wisdom literature.", iconName = "menu_book", category = "LEARNING", startHour = 6, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Breakfast", description = "Healthy, balanced meal to fuel your morning.", iconName = "restaurant", category = "HEALTH", startHour = 7, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Skill Learning", description = "Focused study, courses, or practicing your core craft.", iconName = "school", category = "LEARNING", startHour = 8, startMinute = 0, durationMinutes = 120, reminderEnabled = false),
        RoutineItemEntity(title = "Work / Important Tasks", description = "Execute your top 3 priorities with deep focus.", iconName = "work", category = "PRODUCTIVITY", startHour = 10, startMinute = 0, durationMinutes = 180, reminderEnabled = false),
        RoutineItemEntity(title = "Lunch", description = "Eat mindfully away from distractions.", iconName = "restaurant", category = "HEALTH", startHour = 13, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Personal Work", description = "Side projects, errands, and personal goal milestones.", iconName = "flag", category = "PERSONAL", startHour = 14, startMinute = 0, durationMinutes = 180, reminderEnabled = false),
        RoutineItemEntity(title = "Walk", description = "Evening outdoor walk to clear your mind and recharge.", iconName = "directions_walk", category = "FITNESS", startHour = 17, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Revision / Learning", description = "Review notes, practice concepts, and consolidate learning.", iconName = "edit_note", category = "LEARNING", startHour = 19, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Dinner", description = "Light, nutritious evening meal.", iconName = "restaurant", category = "HEALTH", startHour = 20, startMinute = 0, durationMinutes = 60, reminderEnabled = false),
        RoutineItemEntity(title = "Daily Review", description = "Fill your reflection journal and plan tomorrow.", iconName = "auto_stories", category = "DISCIPLINE", startHour = 21, startMinute = 0, durationMinutes = 30, reminderEnabled = false),
        RoutineItemEntity(title = "Sleep", description = "Lights out. Quality rest builds tomorrow's discipline.", iconName = "bedtime", category = "SLEEP", startHour = 21, startMinute = 30, durationMinutes = 420, reminderEnabled = true)
    )

    fun defaultGoals(startDate: LocalDate = LocalDate.now()): List<GoalEntity> {
        val startIso = DateUtils.toIsoDate(startDate)
        return listOf(
            GoalEntity(
                title = "Build Discipline in 30 Days",
                description = "Complete at least 80% of daily habits consistently for 30 straight days.",
                category = "DISCIPLINE",
                targetValue = 30,
                currentValue = 0,
                unit = "days",
                startDate = startIso,
                targetDate = DateUtils.toIsoDate(startDate.plusDays(30)),
                colorHex = 0xFF8B5CF6
            ),
            GoalEntity(
                title = "Wake Up Early for 30 Days",
                description = "Beat the snooze button and rise at 4:30 AM every morning.",
                category = "DISCIPLINE",
                targetValue = 30,
                currentValue = 0,
                unit = "days",
                startDate = startIso,
                targetDate = DateUtils.toIsoDate(startDate.plusDays(30)),
                colorHex = 0xFFF59E0B
            ),
            GoalEntity(
                title = "Complete 100 Days of Meditation",
                description = "Cultivate stillness through daily morning meditation and Naam Jap.",
                category = "MINDFULNESS",
                targetValue = 100,
                currentValue = 0,
                unit = "days",
                startDate = startIso,
                targetDate = DateUtils.toIsoDate(startDate.plusDays(100)),
                colorHex = 0xFFA78BFA
            ),
            GoalEntity(
                title = "Learn a New Skill",
                description = "Dedicate 60 focused hours to mastering a high-impact skill.",
                category = "LEARNING",
                targetValue = 60,
                currentValue = 0,
                unit = "hours",
                startDate = startIso,
                targetDate = DateUtils.toIsoDate(startDate.plusDays(60)),
                colorHex = 0xFF60A5FA
            ),
            GoalEntity(
                title = "Improve Physical Fitness",
                description = "Complete 40 workout sessions to build strength and stamina.",
                category = "FITNESS",
                targetValue = 40,
                currentValue = 0,
                unit = "sessions",
                startDate = startIso,
                targetDate = DateUtils.toIsoDate(startDate.plusDays(50)),
                colorHex = 0xFF10B981
            )
        )
    }
}
