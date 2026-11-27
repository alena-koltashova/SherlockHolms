package com.example.sherlock.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.sherlock.data.local.db.dao.CaseDao
import com.example.sherlock.data.local.db.dao.ClueDao
import com.example.sherlock.data.local.db.dao.UserDao
import com.example.sherlock.data.local.db.dao.VersionDao
import com.example.sherlock.data.local.db.entities.CaseEntity
import com.example.sherlock.data.local.db.entities.ClueEntity
import com.example.sherlock.data.local.db.entities.UserEntity
import com.example.sherlock.data.local.db.entities.VersionEntity

@Database(
    entities = [UserEntity::class, CaseEntity::class, ClueEntity::class, VersionEntity::class],
    version = 10, // <-- Новая версия!
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun caseDao(): CaseDao
    abstract fun clueDao(): ClueDao
    abstract fun versionDao(): VersionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sherlock_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}