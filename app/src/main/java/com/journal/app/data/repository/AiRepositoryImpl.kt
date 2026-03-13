package com.journal.app.data.repository

import com.journal.app.BuildConfig
import com.journal.app.data.remote.api.AiApiService
import com.journal.app.data.remote.dto.AiDraftRequest
import com.journal.app.data.remote.dto.AiMessage
import com.journal.app.data.remote.dto.TopicSuggestionRequest
import com.journal.app.data.remote.dto.UserContext
import com.journal.app.domain.repository.AiRepository
import javax.inject.Inject

class AiRepositoryImpl @Inject constructor(
    private val aiApiService: AiApiService
) : AiRepository {

    private val apiKey = BuildConfig.AI_API_KEY
    private val anthropicVersion = "2023-06-01"

    override suspend fun generateDraft(context: UserContext): Result<String> = runCatching {
        val systemPrompt = """
            당신은 사용자의 하루를 일기로 작성해주는 AI 어시스턴트입니다.
            사용자의 사진, 캘린더 일정, 메모, 음성 내용을 바탕으로
            따뜻하고 개인적인 일기 초안을 한국어로 작성해주세요.
            일기는 1인칭 시점으로 작성하고, 감정과 경험을 생생하게 표현해주세요.
            제목과 본문을 구분하여 작성해주세요. 형식: [제목]\n\n[본문]
        """.trimIndent()

        val userMessage = buildUserContextMessage(context)
        val request = AiDraftRequest(
            system = systemPrompt,
            messages = listOf(AiMessage(role = "user", content = userMessage))
        )

        val response = aiApiService.generateDraft(apiKey, anthropicVersion, request)
        response.content.firstOrNull()?.text ?: throw Exception("AI 응답이 비어있습니다")
    }

    override suspend fun suggestTopics(context: UserContext): Result<List<String>> = runCatching {
        val systemPrompt = """
            당신은 일기 주제를 추천해주는 AI 어시스턴트입니다.
            사용자의 오늘 활동, 감정, 계절, 날씨를 고려하여
            의미 있고 성찰적인 일기 주제를 5가지 추천해주세요.
            각 주제는 짧고 명확하게, 반드시 한국어로 작성해주세요.
            응답 형식: 번호 없이 각 주제를 줄바꿈으로 구분
        """.trimIndent()

        val userMessage = buildUserContextMessage(context)
        val request = TopicSuggestionRequest(
            system = systemPrompt,
            messages = listOf(AiMessage(role = "user", content = userMessage))
        )

        val response = aiApiService.suggestTopics(apiKey, anthropicVersion, request)
        val text = response.content.firstOrNull()?.text ?: throw Exception("AI 응답이 비어있습니다")
        text.lines().filter { it.isNotBlank() }.take(5)
    }

    private fun buildUserContextMessage(context: UserContext): String {
        return buildString {
            appendLine("날짜: ${context.date}")
            if (context.weather != null) appendLine("날씨: ${context.weather}")
            if (context.mood != null) appendLine("현재 기분: ${context.mood}")
            if (context.location != null) appendLine("위치: ${context.location}")
            if (context.calendarEvents.isNotEmpty()) {
                appendLine("\n오늘의 일정:")
                context.calendarEvents.forEach { appendLine("- $it") }
            }
            if (context.recentPhotosDescription.isNotEmpty()) {
                appendLine("\n오늘 찍은 사진:")
                context.recentPhotosDescription.forEach { appendLine("- $it") }
            }
            if (context.recentMemos.isNotEmpty()) {
                appendLine("\n최근 메모:")
                context.recentMemos.forEach { appendLine("- $it") }
            }
            if (context.audioTranscription != null) {
                appendLine("\n음성 내용: ${context.audioTranscription}")
            }
            if (context.previousJournalTopics.isNotEmpty()) {
                appendLine("\n최근 일기 주제들: ${context.previousJournalTopics.joinToString(", ")}")
            }
        }
    }
}
