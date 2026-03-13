package com.journal.app.data.remote.api

import com.journal.app.data.remote.dto.AiDraftRequest
import com.journal.app.data.remote.dto.AiResponse
import com.journal.app.data.remote.dto.TopicSuggestionRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AiApiService {

    @POST("v1/messages")
    suspend fun generateDraft(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: AiDraftRequest
    ): AiResponse

    @POST("v1/messages")
    suspend fun suggestTopics(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: TopicSuggestionRequest
    ): AiResponse
}
