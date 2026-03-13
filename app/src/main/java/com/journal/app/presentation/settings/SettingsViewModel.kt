package com.journal.app.presentation.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.journal.app.worker.NotificationWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    companion object {
        val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.catch { }.collect { prefs ->
                _uiState.update {
                    it.copy(
                        notificationEnabled = prefs[NOTIFICATION_ENABLED] ?: true,
                        notificationHour = prefs[NOTIFICATION_HOUR] ?: 21,
                        notificationMinute = prefs[NOTIFICATION_MINUTE] ?: 0,
                        aiApiKey = prefs[AI_API_KEY] ?: "",
                        themeMode = prefs[THEME_MODE] ?: ThemeMode.SYSTEM.name
                    )
                }
            }
        }
    }

    fun setNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[NOTIFICATION_ENABLED] = enabled
            }
            if (enabled) scheduleNotification() else cancelNotification()
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[NOTIFICATION_HOUR] = hour
                prefs[NOTIFICATION_MINUTE] = minute
            }
            if (_uiState.value.notificationEnabled) scheduleNotification()
        }
    }

    fun setAiApiKey(apiKey: String) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[AI_API_KEY] = apiKey
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[THEME_MODE] = mode.name
            }
        }
    }

    private fun scheduleNotification() {
        val hour = _uiState.value.notificationHour
        val minute = _uiState.value.notificationMinute

        val inputData = workDataOf(
            NotificationWorker.KEY_HOUR to hour,
            NotificationWorker.KEY_MINUTE to minute
        )

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
            .setInputData(inputData)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NotificationWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelNotification() {
        WorkManager.getInstance(context).cancelUniqueWork(NotificationWorker.WORK_NAME)
    }
}

enum class ThemeMode(val label: String) {
    LIGHT("라이트"),
    DARK("다크"),
    SYSTEM("시스템 설정")
}

data class SettingsUiState(
    val notificationEnabled: Boolean = true,
    val notificationHour: Int = 21,
    val notificationMinute: Int = 0,
    val aiApiKey: String = "",
    val themeMode: String = ThemeMode.SYSTEM.name
)
