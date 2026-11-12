package de.aws1313.pomodoro.mobile.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.aws1313.pomodoro.mobile.model.AppInfo
import de.aws1313.pomodoro.shared.domain.timer.model.TimerSettings
import de.aws1313.pomodoro.shared.domain.timer.usecase.ObserveTimerSettingsUseCase
import de.aws1313.pomodoro.shared.domain.timer.usecase.UpdateTimerSettingsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeTimerSettingsUseCase: ObserveTimerSettingsUseCase,
    private val updateTimerSettingsUseCase: UpdateTimerSettingsUseCase,
    private val appInfo: AppInfo
) : ViewModel() {

    private val _effectChannel = Channel<SettingsEffect>(Channel.BUFFERED)
    val effect: Flow<SettingsEffect> = _effectChannel.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = observeTimerSettingsUseCase()
        .map { settings ->
            SettingsUiState(
                settings = settings,
                appVersionName = appInfo.versionName,
                appVersionCode = appInfo.versionCode,
                packageName = appInfo.packageName
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsUiState(
                appVersionName = appInfo.versionName,
                appVersionCode = appInfo.versionCode,
                packageName = appInfo.packageName
            )
        )

    fun onIntent(intent: SettingsIntent) {
        val currentSettings = uiState.value.settings
        when (intent) {
            is SettingsIntent.UpdateFocusDuration -> {
                updateSettings(currentSettings.copy(focusDurationMin = intent.minutes.coerceAtLeast(1)))
            }
            is SettingsIntent.UpdateShortBreakDuration -> {
                updateSettings(currentSettings.copy(shortBreakDurationMin = intent.minutes.coerceAtLeast(1)))
            }
            is SettingsIntent.UpdateLongBreakDuration -> {
                updateSettings(currentSettings.copy(longBreakDurationMin = intent.minutes.coerceAtLeast(1)))
            }
            is SettingsIntent.UpdatePomodorosUntilLongBreak -> {
                updateSettings(currentSettings.copy(pomodorosUntilLongBreak = intent.count.coerceAtLeast(1)))
            }
            is SettingsIntent.UpdateFlowmodoroBreakFactor -> {
                updateSettings(currentSettings.copy(flowmodoroBreakFactor = intent.factor.coerceAtLeast(1f)))
            }
            is SettingsIntent.ToggleAutoStartBreak -> {
                updateSettings(currentSettings.copy(autoStartBreak = intent.enabled))
            }
            is SettingsIntent.ToggleAutoStartFocus -> {
                updateSettings(currentSettings.copy(autoStartFocus = intent.enabled))
            }
            is SettingsIntent.ChangeTimerMode -> {
                updateSettings(currentSettings.copy(timerMode = intent.mode))
            }
            SettingsIntent.ResetToDefaults -> {
                updateSettings(TimerSettings())
                emitEffect(SettingsEffect.ShowMessage("Settings reset to defaults"))
            }
        }
    }

    private fun updateSettings(newSettings: TimerSettings) {
        updateTimerSettingsUseCase(newSettings)
    }

    private fun emitEffect(effect: SettingsEffect) {
        viewModelScope.launch {
            _effectChannel.send(effect)
        }
    }
}
