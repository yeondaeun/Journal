package com.journal.app.domain.usecase.journal

import com.journal.app.domain.model.Journal
import com.journal.app.domain.repository.JournalRepository
import javax.inject.Inject

class GetJournalUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(id: Long): Journal? = repository.getJournalById(id)
}
