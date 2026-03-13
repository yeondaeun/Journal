package com.journal.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.journal.app.data.local.dao.JournalDao
import com.journal.app.data.local.entity.JournalEntity

@Database(
    entities = [JournalEntity::class],
    version = 1,
    exportSchema = true
)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao

    companion object {
        const val DATABASE_NAME = "journal_database"
    }
}
