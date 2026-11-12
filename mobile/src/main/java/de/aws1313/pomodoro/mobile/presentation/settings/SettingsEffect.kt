package de.aws1313.pomodoro.mobile.presentation.settings

sealed interface SettingsEffect {
    data class ShowMessage(val message: String) : SettingsEffect
}
