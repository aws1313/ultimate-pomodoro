package de.aws1313.pomodoro.shared.domain.timer.usecase

import de.aws1313.pomodoro.shared.domain.timer.model.TimerSettings
import de.aws1313.pomodoro.shared.domain.timer.repository.TimerRepository

class UpdateTimerSettingsUseCase(
    private val timerRepository: TimerRepository
) {
    operator fun invoke(newSettings: TimerSettings) {
        timerRepository.updateSettings(newSettings)
    }
}
