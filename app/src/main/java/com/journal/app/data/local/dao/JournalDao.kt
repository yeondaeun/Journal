package com.journal.app.data.local.dao

import androidx.room.*
import com.journal.app.data.local.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {

    @Query("SELECT * FROM journals ORDER BY createdAt DESC")
    fun getAllJournals(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE id = :id")
    suspend fun getJournalById(id: Long): JournalEntity?

    @Query("SELECT * FROM journals WHERE createdAt >= :startOfDay AND createdAt < :endOfDay ORDER BY createdAt DESC")
    fun getJournalsByDate(startOfDay: Long, endOfDay: Long): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE createdAt >= :startTime AND createdAt <= :endTime ORDER BY createdAt DESC")
    fun getJournalsByDateRange(startTime: Long, endTime: Long): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchJournals(query: String): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE mood = :mood ORDER BY createdAt DESC")
    fun getJournalsByMood(mood: String): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: JournalEntity): Long

    @Update
    suspend fun updateJournal(journal: JournalEntity)

    @Delete
    suspend fun deleteJournal(journal: JournalEntity)

    @Query("DELETE FROM journals WHERE id = :id")
    suspend fun deleteJournalById(id: Long)

    // 통계 쿼리
    @Query("SELECT COUNT(*) FROM journals WHERE createdAt >= :startTime AND createdAt <= :endTime")
    suspend fun getJournalCountInRange(startTime: Long, endTime: Long): Int

    @Query("SELECT COUNT(*) FROM journals")
    fun getTotalJournalCount(): Flow<Int>

    @Query("SELECT AVG(wordCount) FROM journals WHERE createdAt >= :startTime AND createdAt <= :endTime")
    suspend fun getAverageWordCount(startTime: Long, endTime: Long): Float?

    @Query("SELECT mood, COUNT(*) as count FROM journals WHERE createdAt >= :startTime AND createdAt <= :endTime GROUP BY mood")
    suspend fun getMoodDistribution(startTime: Long, endTime: Long): List<MoodCount>

    @Query("SELECT strftime('%Y-%m-%d', datetime(createdAt/1000, 'unixepoch')) as date, COUNT(*) as count FROM journals WHERE createdAt >= :startTime AND createdAt <= :endTime GROUP BY date ORDER BY date")
    suspend fun getDailyWritingActivity(startTime: Long, endTime: Long): List<DailyActivity>

    @Query("SELECT MAX(wordCount) FROM journals")
    suspend fun getMaxWordCount(): Int?

    @Query("SELECT SUM(wordCount) FROM journals")
    suspend fun getTotalWordCount(): Int?

    // 연속 작성 일수 계산을 위한 작성 날짜 목록
    @Query("SELECT DISTINCT strftime('%Y-%m-%d', datetime(createdAt/1000, 'unixepoch')) as writeDate FROM journals ORDER BY writeDate DESC")
    suspend fun getAllWriteDates(): List<String>
}

data class MoodCount(
    val mood: String,
    val count: Int
)

data class DailyActivity(
    val date: String,
    val count: Int
)
