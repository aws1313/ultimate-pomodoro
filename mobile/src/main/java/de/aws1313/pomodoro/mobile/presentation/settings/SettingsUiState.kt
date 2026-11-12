package de.aws1313.pomodoro.mobile.presentation.settings

import de.aws1313.pomodoro.shared.domain.timer.model.TimerMode
import de.aws1313.pomodoro.shared.domain.timer.model.TimerSettings

data class SettingsUiState(
    val settings: TimerSettings = TimerSettings(),
    val appVersionName: String = "1.0.0",
    val appVersionCode: Long = 1L,
    val packageName: String = "de.aws1313.pomodoro"
) {
    val timerMode: TimerMode get() = settings.timerMode
    val focusDurationMin: Int get() = settings.focusDurationMin
    val shortBreakDurationMin: Int get() = settings.shortBreakDurationMin
    val longBreakDurationMin: Int get() = settings.longBreakDurationMin
    val pomodorosUntilLongBreak: Int get() = settings.pomodorosUntilLongBreak
    val flowmodoroBreakFactor: Float get() = settings.flowmodoroBreakFactor
    val autoStartBreak: Boolean get() = settings.autoStartBreak
    val autoStartFocus: Boolean get() = settings.autoStartFocus
}
