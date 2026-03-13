package com.journal.app.presentation.editor

import android.content.ContentResolver
import android.content.Context
import android.provider.CalendarContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.journal.app.data.remote.dto.UserContext
import com.journal.app.domain.model.Journal
import com.journal.app.domain.model.Mood
import com.journal.app.domain.model.Weather
import com.journal.app.domain.usecase.ai.GenerateDraftUseCase
import com.journal.app.domain.usecase.journal.CreateJournalUseCase
import com.journal.app.domain.usecase.journal.DeleteJournalUseCase
import com.journal.app.domain.usecase.journal.GetJournalUseCase
import com.journal.app.domain.usecase.journal.UpdateJournalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val getJournalUseCase: GetJournalUseCase,
    private val createJournalUseCase: CreateJournalUseCase,
    private val updateJournalUseCase: UpdateJournalUseCase,
    private val deleteJournalUseCase: DeleteJournalUseCase,
    private val generateDraftUseCase: GenerateDraftUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun loadJournal(journalId: Long) {
        if (journalId == -1L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val journal = getJournalUseCase(journalId)
            if (journal != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEditMode = true,
                        journalId = journal.id,
                        title = journal.title,
                        content = journal.content,
                        mood = journal.mood,
                        weather = journal.weather,
                        imagePaths = journal.imagePaths,
                        audioPath = journal.audioPath,
                        tags = journal.tags
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateTitle(title: String) = _uiState.update { it.copy(title = title) }
    fun updateContent(content: String) = _uiState.update { it.copy(content = content) }
    fun updateMood(mood: Mood) = _uiState.update { it.copy(mood = mood) }
    fun updateWeather(weather: Weather) = _uiState.update { it.copy(weather = weather) }
    fun addTag(tag: String) = _uiState.update { it.copy(tags = it.tags + tag) }
    fun removeTag(tag: String) = _uiState.update { it.copy(tags = it.tags - tag) }
    fun addImagePath(path: String) = _uiState.update { it.copy(imagePaths = it.imagePaths + path) }
    fun removeImagePath(path: String) = _uiState.update { it.copy(imagePaths = it.imagePaths - path) }
    fun setAudioPath(path: String?) = _uiState.update { it.copy(audioPath = path) }

    fun saveJournal(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank() && state.content.isBlank()) {
            _uiState.update { it.copy(error = "제목 또는 내용을 입력해주세요") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val journal = Journal(
                id = state.journalId,
                title = state.title.ifBlank { state.content.take(20) },
                content = state.content,
                mood = state.mood,
                weather = state.weather,
                imagePaths = state.imagePaths,
                audioPath = state.audioPath,
                tags = state.tags
            )
            runCatching {
                if (state.isEditMode) updateJournalUseCase(journal)
                else createJournalUseCase(journal)
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }

    fun generateAiDraft() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingDraft = true) }
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val calendarEvents = getCalendarEvents()
            val userContext = UserContext(
                date = today,
                calendarEvents = calendarEvents,
                mood = _uiState.value.mood.label,
                weather = _uiState.value.weather.label,
                imagePaths = _uiState.value.imagePaths
            )
            generateDraftUseCase(userContext)
                .onSuccess { draft ->
                    val lines = draft.lines()
                    val title = if (lines.size > 1) lines.first() else ""
                    val content = if (lines.size > 1) lines.drop(2).joinToString("\n") else draft
                    _uiState.update {
                        it.copy(
                            isGeneratingDraft = false,
                            title = title.ifBlank { it.title },
                            content = content,
                            isAiDraft = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isGeneratingDraft = false, error = "AI 초안 생성 실패: ${e.message}") }
                }
        }
    }

    private fun getCalendarEvents(): List<String> {
        return runCatching {
            val events = mutableListOf<String>()
            val today = System.currentTimeMillis()
            val endOfDay = today + 86400000L
            val cursor = context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART),
                "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ?",
                arrayOf(today.toString(), endOfDay.toString()),
                CalendarContract.Events.DTSTART
            )
            cursor?.use {
                while (it.moveToNext()) {
                    val title = it.getString(0) ?: continue
                    events.add(title)
                }
            }
            events
        }.getOrDefault(emptyList())
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}

data class EditorUiState(
    val journalId: Long = 0,
    val isEditMode: Boolean = false,
    val title: String = "",
    val content: String = "",
    val mood: Mood = Mood.NEUTRAL,
    val weather: Weather = Weather.SUNNY,
    val imagePaths: List<String> = emptyList(),
    val audioPath: String? = null,
    val tags: List<String> = emptyList(),
    val isAiDraft: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isGeneratingDraft: Boolean = false,
    val error: String? = null
)
