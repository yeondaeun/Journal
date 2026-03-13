package com.journal.app.domain.usecase.journal

import com.journal.app.domain.model.Journal
import com.journal.app.domain.repository.JournalRepository
import javax.inject.Inject

class UpdateJournalUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(journal: Journal) {
        val wordCount = journal.content.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        repository.updateJournal(
            journal.copy(
                wordCount = wordCount,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
