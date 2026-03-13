package com.journal.app.domain.usecase.ai

import com.journal.app.data.remote.dto.UserContext
import com.journal.app.domain.repository.AiRepository
import javax.inject.Inject

class SuggestTopicsUseCase @Inject constructor(
    private val aiRepository: AiRepository
) {
    suspend operator fun invoke(context: UserContext): Result<List<String>> =
        aiRepository.suggestTopics(context)
}
