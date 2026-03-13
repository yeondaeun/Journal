package com.journal.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.journal.app.domain.model.Journal
import com.journal.app.domain.model.Mood
import com.journal.app.domain.usecase.ai.SuggestTopicsUseCase
import com.journal.app.domain.usecase.journal.DeleteJournalUseCase
import com.journal.app.domain.usecase.journal.GetJournalListUseCase
import com.journal.app.data.remote.dto.UserContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getJournalListUseCase: GetJournalListUseCase,
    private val deleteJournalUseCase: DeleteJournalUseCase,
    private val suggestTopicsUseCase: SuggestTopicsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadJournals()
        loadTodayTopics()
    }

    private fun loadJournals() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .flatMapLatest { query ->
                    if (query.isBlank()) getJournalListUseCase.getAll()
                    else getJournalListUseCase.search(query)
                }
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { journals ->
                    _uiState.update { it.copy(journals = journals, isLoading = false) }
                }
        }
    }

    private fun loadTodayTopics() {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val context = UserContext(date = today)
            suggestTopicsUseCase(context)
                .onSuccess { topics -> _uiState.update { it.copy(suggestedTopics = topics) } }
                .onFailure { /* 실패 시 조용히 무시 */ }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun deleteJournal(id: Long) {
        viewModelScope.launch {
            runCatching { deleteJournalUseCase(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun filterByMood(mood: Mood?) {
        viewModelScope.launch {
            if (mood == null) {
                getJournalListUseCase.getAll()
            } else {
                getJournalListUseCase.getByMood(mood)
            }
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { journals ->
                    _uiState.update { it.copy(journals = journals, selectedMoodFilter = mood) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class HomeUiState(
    val journals: List<Journal> = emptyList(),
    val suggestedTopics: List<String> = emptyList(),
    val selectedMoodFilter: Mood? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
