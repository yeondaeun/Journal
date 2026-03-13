package com.journal.app.domain.usecase.journal

import com.journal.app.domain.repository.JournalRepository
import javax.inject.Inject

class DeleteJournalUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteJournal(id)
}
