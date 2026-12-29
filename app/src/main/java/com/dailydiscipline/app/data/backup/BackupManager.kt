package com.dailydiscipline.app.data.backup

import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.local.entity.RoutineLogEntity
import com.dailydiscipline.app.data.preferences.AppSettings
import com.dailydiscipline.app.domain.model.NotificationSoundType
import com.dailydiscipline.app.domain.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek

data class AppBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val settings: AppSettings,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val routineItems: List<RoutineItemEntity>,
    val routineLogs: List<RoutineLogEntity>,
    val journalEntries: List<JournalEntryEntity>,
    val goals: List<GoalEntity>
)

object BackupSerializer {

    fun toJson(payload: AppBackupPayload): String {
        val root = JSONObject()
        root.put("app", "DailyDiscipline")
        root.put("version", payload.version)
        root.put("exportedAt", payload.exportedAt)

        root.put("settings", JSONObject().apply {
            put("userName", payload.settings.userName)
            put("userMotto", payload.settings.userMotto)
            put("themeMode", payload.settings.themeMode.code)
            put("startOfWeek", payload.settings.startOfWeek.value)
            put("dailyResetHour", payload.settings.dailyResetHour)
            put("dailyResetMinute", payload.settings.dailyResetMinute)
            put("notificationsEnabled", payload.settings.notificationsEnabled)
            put("habitRemindersEnabled", payload.settings.habitRemindersEnabled)
            put("routineRemindersEnabled", payload.settings.routineRemindersEnabled)
            put("notificationSound", payload.settings.notificationSound.code)
            put("vibrationEnabled", payload.settings.vibrationEnabled)
        })

        root.put("habits", JSONArray().apply {
            payload.habits.forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("name", h.name)
                    put("description", h.description)
                    put("iconName", h.iconName)
                    put("category", h.category)
                    put("colorHex", h.colorHex)
                    put("targetHour", h.targetHour)
                    put("targetMinute", h.targetMinute)
                    put("frequency", h.frequency)
                    put("customDaysCsv", h.customDaysCsv)
                    put("reminderEnabled", h.reminderEnabled)
                    put("reminderHour", h.reminderHour)
                    put("reminderMinute", h.reminderMinute)
                    put("startDate", h.startDate)
                    put("isActive", h.isActive)
                    put("sortOrder", h.sortOrder)
                    put("createdAt", h.createdAt)
                })
            }
        })

        root.put("habitLogs", JSONArray().apply {
            payload.habitLogs.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id)
                    put("habitId", l.habitId)
                    put("date", l.date)
                    put("status", l.status)
                    put("completedAt", l.completedAt)
                })
            }
        })

        root.put("routineItems", JSONArray().apply {
            payload.routineItems.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("description", r.description)
                    put("iconName", r.iconName)
                    put("category", r.category)
                    put("startHour", r.startHour)
                    put("startMinute", r.startMinute)
                    put("durationMinutes", r.durationMinutes)
                    put("reminderEnabled", r.reminderEnabled)
                    put("isActive", r.isActive)
                })
            }
        })

        root.put("routineLogs", JSONArray().apply {
            payload.routineLogs.forEach { rl ->
                put(JSONObject().apply {
                    put("id", rl.id)
                    put("routineItemId", rl.routineItemId)
                    put("date", rl.date)
                    put("isCompleted", rl.isCompleted)
                    put("completedAt", rl.completedAt)
                })
            }
        })

        root.put("journalEntries", JSONArray().apply {
            payload.journalEntries.forEach { j ->
                put(JSONObject().apply {
                    put("id", j.id)
                    put("date", j.date)
                    put("accomplished", j.accomplished)
                    put("learned", j.learned)
                    put("mistakes", j.mistakes)
                    put("improveTomorrow", j.improveTomorrow)
                    put("howWasDay", j.howWasDay)
                    put("mood", j.mood)
                    put("updatedAt", j.updatedAt)
                })
            }
        })

        root.put("goals", JSONArray().apply {
            payload.goals.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("title", g.title)
                    put("description", g.description)
                    put("category", g.category)
                    put("targetValue", g.targetValue)
                    put("currentValue", g.currentValue)
                    put("unit", g.unit)
                    put("startDate", g.startDate)
                    put("targetDate", g.targetDate)
                    put("colorHex", g.colorHex)
                    put("isCompleted", g.isCompleted)
                    put("createdAt", g.createdAt)
                })
            }
        })

        return root.toString(2)
    }

    fun fromJson(rawJson: String): AppBackupPayload {
        val root = JSONObject(rawJson)
        require(root.optString("app") == "DailyDiscipline") {
            "Invalid backup file format."
        }

        val sObj = root.optJSONObject("settings") ?: JSONObject()
        val settings = AppSettings(
            userName = sObj.optString("userName", "Champion"),
            userMotto = sObj.optString("userMotto", "Consistency beats intensity every single day."),
            themeMode = ThemeMode.fromCode(sObj.optString("themeMode", "DARK")),
            startOfWeek = if (sObj.optInt("startOfWeek", DayOfWeek.MONDAY.value) == DayOfWeek.SUNDAY.value) {
                DayOfWeek.SUNDAY
            } else {
                DayOfWeek.MONDAY
            },
            dailyResetHour = sObj.optInt("dailyResetHour", 0).coerceIn(0, 23),
            dailyResetMinute = sObj.optInt("dailyResetMinute", 0).coerceIn(0, 59),
            notificationsEnabled = sObj.optBoolean("notificationsEnabled", true),
            habitRemindersEnabled = sObj.optBoolean("habitRemindersEnabled", true),
            routineRemindersEnabled = sObj.optBoolean("routineRemindersEnabled", true),
            notificationSound = NotificationSoundType.fromCode(sObj.optString("notificationSound", "DEFAULT")),
            vibrationEnabled = sObj.optBoolean("vibrationEnabled", true),
            seededInitialData = true
        )

        val habits = buildList {
            val arr = root.optJSONArray("habits") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    HabitEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        iconName = o.optString("iconName", "check_circle"),
                        category = o.optString("category", "DISCIPLINE"),
                        colorHex = o.optLong("colorHex", 0xFF8B5CF6),
                        targetHour = o.optInt("targetHour", 7),
                        targetMinute = o.optInt("targetMinute", 0),
                        frequency = o.optString("frequency", "DAILY"),
                        customDaysCsv = o.optString("customDaysCsv", ""),
                        reminderEnabled = o.optBoolean("reminderEnabled", false),
                        reminderHour = o.optInt("reminderHour", 7),
                        reminderMinute = o.optInt("reminderMinute", 0),
                        startDate = o.getString("startDate"),
                        isActive = o.optBoolean("isActive", true),
                        sortOrder = o.optInt("sortOrder", i),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val habitLogs = buildList {
            val arr = root.optJSONArray("habitLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    HabitLogEntity(
                        id = o.optLong("id", 0),
                        habitId = o.getLong("habitId"),
                        date = o.getString("date"),
                        status = o.getString("status"),
                        completedAt = o.optLong("completedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val routineItems = buildList {
            val arr = root.optJSONArray("routineItems") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    RoutineItemEntity(
                        id = o.getLong("id"),
                        title = o.getString("title"),
                        description = o.optString("description", ""),
                        iconName = o.optString("iconName", "schedule"),
                        category = o.optString("category", "DISCIPLINE"),
                        startHour = o.optInt("startHour", 6),
                        startMinute = o.optInt("startMinute", 0),
                        durationMinutes = o.optInt("durationMinutes", 30),
                        reminderEnabled = o.optBoolean("reminderEnabled", false),
                        isActive = o.optBoolean("isActive", true)
                    )
                )
            }
        }

        val routineLogs = buildList {
            val arr = root.optJSONArray("routineLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    RoutineLogEntity(
                        id = o.optLong("id", 0),
                        routineItemId = o.getLong("routineItemId"),
                        date = o.getString("date"),
                        isCompleted = o.optBoolean("isCompleted", true),
                        completedAt = o.optLong("completedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val journalEntries = buildList {
            val arr = root.optJSONArray("journalEntries") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    JournalEntryEntity(
                        id = o.optLong("id", 0),
                        date = o.getString("date"),
                        accomplished = o.optString("accomplished", ""),
                        learned = o.optString("learned", ""),
                        mistakes = o.optString("mistakes", ""),
                        improveTomorrow = o.optString("improveTomorrow", ""),
                        howWasDay = o.optString("howWasDay", ""),
                        mood = o.optString("mood", "GOOD"),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val goals = buildList {
            val arr = root.optJSONArray("goals") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    GoalEntity(
                        id = o.optLong("id", 0),
                        title = o.getString("title"),
                        description = o.optString("description", ""),
                        category = o.optString("category", "DISCIPLINE"),
                        targetValue = o.optInt("targetValue", 30),
                        currentValue = o.optInt("currentValue", 0),
                        unit = o.optString("unit", "days"),
                        startDate = o.getString("startDate"),
                        targetDate = o.getString("targetDate"),
                        colorHex = o.optLong("colorHex", 0xFF8B5CF6),
                        isCompleted = o.optBoolean("isCompleted", false),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        return AppBackupPayload(
            version = root.optInt("version", 1),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            settings = settings,
            habits = habits,
            habitLogs = habitLogs,
            routineItems = routineItems,
            routineLogs = routineLogs,
            journalEntries = journalEntries,
            goals = goals
        )
    }
}
