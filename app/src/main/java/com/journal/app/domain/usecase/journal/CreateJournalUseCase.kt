package com.journal.app.domain.usecase.journal

import com.journal.app.domain.model.Journal
import com.journal.app.domain.repository.JournalRepository
import javax.inject.Inject

class CreateJournalUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(journal: Journal): Long {
        val wordCount = journal.content.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        return repository.createJournal(
            journal.copy(
                wordCount = wordCount,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
