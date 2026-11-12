package de.aws1313.pomodoro.mobile.presentation.settings

import de.aws1313.pomodoro.shared.domain.timer.model.TimerMode

sealed interface SettingsIntent {
    data class UpdateFocusDuration(val minutes: Int) : SettingsIntent
    data class UpdateShortBreakDuration(val minutes: Int) : SettingsIntent
    data class UpdateLongBreakDuration(val minutes: Int) : SettingsIntent
    data class UpdatePomodorosUntilLongBreak(val count: Int) : SettingsIntent
    data class UpdateFlowmodoroBreakFactor(val factor: Float) : SettingsIntent
    data class ToggleAutoStartBreak(val enabled: Boolean) : SettingsIntent
    data class ToggleAutoStartFocus(val enabled: Boolean) : SettingsIntent
    data class ChangeTimerMode(val mode: TimerMode) : SettingsIntent
    data object ResetToDefaults : SettingsIntent
}
