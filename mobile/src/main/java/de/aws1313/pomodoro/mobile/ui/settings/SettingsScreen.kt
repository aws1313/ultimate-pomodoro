package de.aws1313.pomodoro.mobile.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.aws1313.pomodoro.mobile.presentation.settings.SettingsEffect
import de.aws1313.pomodoro.mobile.presentation.settings.SettingsIntent
import de.aws1313.pomodoro.mobile.presentation.settings.SettingsUiState
import de.aws1313.pomodoro.mobile.presentation.settings.SettingsViewModel
import de.aws1313.pomodoro.shared.domain.timer.model.TimerMode
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    SettingsScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onNavigateBack = onNavigateBack,
        onNavigateToAbout = onNavigateToAbout,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Timer Mode Selection
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Timer Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimerMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.timerMode == mode,
                                onClick = { onIntent(SettingsIntent.ChangeTimerMode(mode)) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            // Durations & Intervals
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Interval Durations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    DurationSettingRow(
                        title = "Focus Duration",
                        valueMinutes = uiState.focusDurationMin,
                        onDecrease = { onIntent(SettingsIntent.UpdateFocusDuration(uiState.focusDurationMin - 5)) },
                        onIncrease = { onIntent(SettingsIntent.UpdateFocusDuration(uiState.focusDurationMin + 5)) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    DurationSettingRow(
                        title = "Short Break",
                        valueMinutes = uiState.shortBreakDurationMin,
                        onDecrease = { onIntent(SettingsIntent.UpdateShortBreakDuration(uiState.shortBreakDurationMin - 1)) },
                        onIncrease = { onIntent(SettingsIntent.UpdateShortBreakDuration(uiState.shortBreakDurationMin + 1)) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    DurationSettingRow(
                        title = "Long Break",
                        valueMinutes = uiState.longBreakDurationMin,
                        onDecrease = { onIntent(SettingsIntent.UpdateLongBreakDuration(uiState.longBreakDurationMin - 5)) },
                        onIncrease = { onIntent(SettingsIntent.UpdateLongBreakDuration(uiState.longBreakDurationMin + 5)) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    CounterSettingRow(
                        title = "Sessions Until Long Break",
                        count = uiState.pomodorosUntilLongBreak,
                        onDecrease = { onIntent(SettingsIntent.UpdatePomodorosUntilLongBreak(uiState.pomodorosUntilLongBreak - 1)) },
                        onIncrease = { onIntent(SettingsIntent.UpdatePomodorosUntilLongBreak(uiState.pomodorosUntilLongBreak + 1)) }
                    )
                }
            }

            // Automation
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Automation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto-start Breaks",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(
                            checked = uiState.autoStartBreak,
                            onCheckedChange = { onIntent(SettingsIntent.ToggleAutoStartBreak(it)) }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto-start Focus",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(
                            checked = uiState.autoStartFocus,
                            onCheckedChange = { onIntent(SettingsIntent.ToggleAutoStartFocus(it)) }
                        )
                    }
                }
            }

            // Reset Defaults Button
            OutlinedButton(
                onClick = { onIntent(SettingsIntent.ResetToDefaults) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset to Defaults")
            }

            // Information & About Section
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToAbout)
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            text = "About & Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "Version ${uiState.appVersionName} (${uiState.appVersionCode}) • Licenses",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Navigate"
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DurationSettingRow(
    title: String,
    valueMinutes: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedIconButton(
                onClick = onDecrease,
                modifier = Modifier.size(36.dp)
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = "${valueMinutes}m",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(38.dp)
            )
            OutlinedIconButton(
                onClick = onIncrease,
                modifier = Modifier.size(36.dp)
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CounterSettingRow(
    title: String,
    count: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedIconButton(
                onClick = onDecrease,
                modifier = Modifier.size(36.dp)
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(38.dp)
            )
            OutlinedIconButton(
                onClick = onIncrease,
                modifier = Modifier.size(36.dp)
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}
