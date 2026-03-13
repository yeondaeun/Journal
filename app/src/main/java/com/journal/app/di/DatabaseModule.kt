package com.journal.app.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.journal.app.data.local.dao.JournalDao
import com.journal.app.data.local.database.JournalDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideJournalDatabase(
        @ApplicationContext context: Context
    ): JournalDatabase = Room.databaseBuilder(
        context,
        JournalDatabase::class.java,
        JournalDatabase.DATABASE_NAME
    )
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    @Singleton
    fun provideJournalDao(database: JournalDatabase): JournalDao =
        database.journalDao()

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()
}
