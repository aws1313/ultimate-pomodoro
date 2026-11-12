package de.aws1313.pomodoro.mobile.di

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import de.aws1313.pomodoro.mobile.model.AppInfo
import de.aws1313.pomodoro.mobile.presentation.settings.SettingsViewModel
import de.aws1313.pomodoro.mobile.presentation.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mobileModule = module {
    single<AppInfo> {
        val context: Context = androidContext()
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val versionName = packageInfo.versionName ?: "1.0.0"
        val versionCode = packageInfo.longVersionCode
        AppInfo(
            versionName = versionName,
            versionCode = versionCode,
            packageName = context.packageName
        )
    }

    viewModel {
        TimerViewModel(
            startTimerUseCase = get(),
            pauseTimerUseCase = get(),
            resumeTimerUseCase = get(),
            resetTimerUseCase = get(),
            skipPhaseUseCase = get(),
            observeTimerStateUseCase = get(),
            observeCompletedSessionsUseCase = get()
        )
    }

    viewModel {
        SettingsViewModel(
            observeTimerSettingsUseCase = get(),
            updateTimerSettingsUseCase = get(),
            appInfo = get()
        )
    }
}
