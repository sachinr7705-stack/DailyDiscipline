package com.dailydiscipline.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dailydiscipline.app.data.local.dao.GoalDao
import com.dailydiscipline.app.data.local.dao.HabitDao
import com.dailydiscipline.app.data.local.dao.HabitLogDao
import com.dailydiscipline.app.data.local.dao.JournalDao
import com.dailydiscipline.app.data.local.dao.RoutineDao
import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.data.local.entity.RoutineLogEntity

@Database(
    entities = [
        HabitEntity::class,
        HabitLogEntity::class,
        RoutineItemEntity::class,
        RoutineLogEntity::class,
        JournalEntryEntity::class,
        GoalEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class DailyDisciplineDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun routineDao(): RoutineDao
    abstract fun journalDao(): JournalDao
    abstract fun goalDao(): GoalDao

    companion object {
        private const val DB_NAME = "daily_discipline.db"

        @Volatile
        private var INSTANCE: DailyDisciplineDatabase? = null

        fun getInstance(context: Context): DailyDisciplineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DailyDisciplineDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
