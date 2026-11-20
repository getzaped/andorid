package com.orblabs.zaped.storage.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.orblabs.zaped.storage.db.dao.TaskDao
import com.orblabs.zaped.storage.db.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ZapedDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        const val DATABASE_NAME = "zaped_db"
    }
}
