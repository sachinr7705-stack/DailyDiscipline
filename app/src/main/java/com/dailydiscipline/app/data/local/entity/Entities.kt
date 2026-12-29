package com.dailydiscipline.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val iconName: String = "check_circle",
    val category: String = "DISCIPLINE",
    val colorHex: Long = 0xFF8B5CF6,
    val targetHour: Int = 7,
    val targetMinute: Int = 0,
    val frequency: String = "DAILY",
    val customDaysCsv: String = "",
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 0,
    val startDate: String,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val date: String,
    val status: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routine_items")
data class RoutineItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val iconName: String = "schedule",
    val category: String = "DISCIPLINE",
    val startHour: Int,
    val startMinute: Int,
    val durationMinutes: Int = 30,
    val reminderEnabled: Boolean = false,
    val isActive: Boolean = true
)

@Entity(
    tableName = "routine_logs",
    foreignKeys = [
        ForeignKey(
            entity = RoutineItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routineItemId", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class RoutineLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineItemId: Long,
    val date: String,
    val isCompleted: Boolean = true,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["date"], unique = true)
    ]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val accomplished: String = "",
    val learned: String = "",
    val mistakes: String = "",
    val improveTomorrow: String = "",
    val howWasDay: String = "",
    val mood: String = "GOOD",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "DISCIPLINE",
    val targetValue: Int = 30,
    val currentValue: Int = 0,
    val unit: String = "days",
    val startDate: String,
    val targetDate: String,
    val colorHex: Long = 0xFF8B5CF6,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
