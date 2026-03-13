package com.journal.app.domain.repository

import com.journal.app.data.remote.dto.UserContext

interface AiRepository {
    suspend fun generateDraft(context: UserContext): Result<String>
    suspend fun suggestTopics(context: UserContext): Result<List<String>>
}
