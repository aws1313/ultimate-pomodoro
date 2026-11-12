package de.aws1313.pomodoro.shared.domain.timer.usecase

import de.aws1313.pomodoro.shared.domain.timer.model.TimerSettings
import de.aws1313.pomodoro.shared.domain.timer.repository.TimerRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveTimerSettingsUseCase(
    private val timerRepository: TimerRepository
) {
    operator fun invoke(): StateFlow<TimerSettings> = timerRepository.settings
}
