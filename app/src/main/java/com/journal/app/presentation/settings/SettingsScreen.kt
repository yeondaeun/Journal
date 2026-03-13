package com.journal.app.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }
    var showApiKeyField by remember { mutableStateOf(false) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var editApiKey by remember { mutableStateOf("") }

    LaunchedEffect(uiState.aiApiKey) {
        editApiKey = uiState.aiApiKey
    }

    val notificationPermissionState = rememberPermissionState(
        android.Manifest.permission.POST_NOTIFICATIONS
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("설정", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로가기")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 알림 설정 섹션
            SettingsSectionTitle("알림 설정")

            // 알림 권한 요청
            if (!notificationPermissionState.status.isGranted) {
                SettingsItem(
                    icon = Icons.Default.NotificationsActive,
                    title = "알림 권한 허용",
                    subtitle = "일기 작성 알림을 받으려면 권한이 필요합니다"
                ) {
                    Button(onClick = { notificationPermissionState.launchPermissionRequest() }) {
                        Text("허용")
                    }
                }
                HorizontalDivider()
            }

            SettingsItemWithSwitch(
                icon = Icons.Default.Notifications,
                title = "일기 알림",
                subtitle = "매일 정해진 시간에 알림을 받아요",
                checked = uiState.notificationEnabled,
                onCheckedChange = viewModel::setNotificationEnabled
            )
            HorizontalDivider()

            if (uiState.notificationEnabled) {
                SettingsItem(
                    icon = Icons.Default.AccessTime,
                    title = "알림 시간",
                    subtitle = "%02d:%02d".format(uiState.notificationHour, uiState.notificationMinute)
                ) {
                    TextButton(onClick = { showTimePicker = true }) {
                        Text("변경")
                    }
                }
                HorizontalDivider()
            }

            // AI 설정 섹션
            SettingsSectionTitle("AI 설정")

            SettingsItem(
                icon = Icons.Default.Key,
                title = "Anthropic API 키",
                subtitle = if (uiState.aiApiKey.isBlank()) "설정되지 않음" else "설정됨 (****${uiState.aiApiKey.takeLast(4)})"
            ) {
                TextButton(onClick = { showApiKeyField = !showApiKeyField }) {
                    Text(if (showApiKeyField) "접기" else "설정")
                }
            }

            if (showApiKeyField) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    OutlinedTextField(
                        value = editApiKey,
                        onValueChange = { editApiKey = it },
                        label = { Text("API 키") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                Icon(
                                    if (apiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.setAiApiKey(editApiKey)
                            showApiKeyField = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("저장")
                    }
                }
            }

            HorizontalDivider()

            // 테마 설정 섹션
            SettingsSectionTitle("화면 설정")

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    "테마",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.values().forEach { mode ->
                        FilterChip(
                            selected = uiState.themeMode == mode.name,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }

            // 앱 정보
            SettingsSectionTitle("앱 정보")
            SettingsItem(
                icon = Icons.Default.Info,
                title = "버전",
                subtitle = "1.0.0"
            ) {}
        }
    }

    if (showTimePicker) {
        TimePickerDialog(
            initialHour = uiState.notificationHour,
            initialMinute = uiState.notificationMinute,
            onTimeSelected = { hour, minute ->
                viewModel.setNotificationTime(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        trailing()
    }
}

@Composable
private fun SettingsItemWithSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingsItem(
        icon = icon,
        title = title,
        subtitle = subtitle
    ) {
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("알림 시간 설정") },
        text = { TimePicker(state = timePickerState) },
        confirmButton = {
            TextButton(
                onClick = { onTimeSelected(timePickerState.hour, timePickerState.minute) }
            ) { Text("확인") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )
}
