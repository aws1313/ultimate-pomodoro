package de.aws1313.pomodoro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import de.aws1313.pomodoro.mobile.ui.settings.AboutRoute
import de.aws1313.pomodoro.mobile.ui.settings.LicensesScreen
import de.aws1313.pomodoro.mobile.ui.settings.SettingsRoute
import de.aws1313.pomodoro.mobile.ui.theme.PomodoroTheme
import de.aws1313.pomodoro.mobile.ui.timer.TimerRoute

sealed interface AppScreen {
    data object Timer : AppScreen
    data object Settings : AppScreen
    data object About : AppScreen
    data object Licenses : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PomodoroTheme {
                MainAppNavHost()
            }
        }
    }
}

@Composable
fun MainAppNavHost() {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Timer) }

    BackHandler(enabled = currentScreen != AppScreen.Timer) {
        currentScreen = when (currentScreen) {
            AppScreen.Licenses -> AppScreen.About
            AppScreen.About -> AppScreen.Settings
            AppScreen.Settings -> AppScreen.Timer
            AppScreen.Timer -> AppScreen.Timer
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "AppScreenTransition",
    ) { screen ->
        when (screen) {
            AppScreen.Timer -> {
                TimerRoute(
                    onNavigateToSettings = { currentScreen = AppScreen.Settings }
                )
            }
            AppScreen.Settings -> {
                SettingsRoute(
                    onNavigateBack = { currentScreen = AppScreen.Timer },
                    onNavigateToAbout = { currentScreen = AppScreen.About }
                )
            }
            AppScreen.About -> {
                AboutRoute(
                    onNavigateBack = { currentScreen = AppScreen.Settings },
                    onNavigateToLicenses = { currentScreen = AppScreen.Licenses }
                )
            }
            AppScreen.Licenses -> {
                LicensesScreen(
                    onNavigateBack = { currentScreen = AppScreen.About }
                )
            }
        }
    }
}
