package com.journal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val mood: String,          // HAPPY, SAD, NEUTRAL, EXCITED, ANXIOUS, GRATEFUL
    val weather: String,       // SUNNY, CLOUDY, RAINY, SNOWY, WINDY
    val createdAt: Long,       // Unix timestamp
    val updatedAt: Long,
    val imagePaths: String,    // JSON array of image paths
    val audioPath: String?,    // 음성 녹음 파일 경로
    val tags: String,          // JSON array of tags
    val wordCount: Int,
    val isAiDraft: Boolean = false
)
