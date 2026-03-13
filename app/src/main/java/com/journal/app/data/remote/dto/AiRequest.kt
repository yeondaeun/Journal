package com.journal.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AiDraftRequest(
    @SerializedName("model") val model: String = "claude-opus-4-6",
    @SerializedName("max_tokens") val maxTokens: Int = 2048,
    @SerializedName("system") val system: String,
    @SerializedName("messages") val messages: List<AiMessage>
)

data class AiMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class TopicSuggestionRequest(
    @SerializedName("model") val model: String = "claude-opus-4-6",
    @SerializedName("max_tokens") val maxTokens: Int = 512,
    @SerializedName("system") val system: String,
    @SerializedName("messages") val messages: List<AiMessage>
)

data class UserContext(
    val date: String,
    val recentPhotosDescription: List<String> = emptyList(),
    val calendarEvents: List<String> = emptyList(),
    val recentMemos: List<String> = emptyList(),
    val audioTranscription: String? = null,
    val mood: String? = null,
    val weather: String? = null,
    val location: String? = null,
    val previousJournalTopics: List<String> = emptyList()
)
