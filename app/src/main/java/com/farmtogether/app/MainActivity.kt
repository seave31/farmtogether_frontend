package com.farmtogether.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.farmtogether.app.core.navigation.AppNavHost
import com.farmtogether.app.core.session.SessionManager
import com.farmtogether.app.core.session.SessionState
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.feature.reminder.presentation.ReminderSync
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var reminderSync: ReminderSync

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // The only splash: it stays until we know which screen comes first, then fades into that screen
        splashScreen.setKeepOnScreenCondition { sessionManager.state.value == SessionState.Unknown }
        splashScreen.setOnExitAnimationListener { splash ->
            // The splash resets the system bars both here and when it is removed, which would leave white icons
            // on a light screen, so they are set up again each time
            enableEdgeToEdge()
            splash.view.animate()
                .alpha(0f)
                .setDuration(SPLASH_FADE_MS)
                .withEndAction {
                    splash.remove()
                    enableEdgeToEdge()
                }
                .start()
        }
        enableEdgeToEdge()
        setContent {
            FarmTogetherTheme {
                AppNavHost(sessionManager)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        reminderSync.sync()
    }

    /** Also when leaving, to include what was just added or marked as done. */
    override fun onStop() {
        reminderSync.sync()
        super.onStop()
    }

    private companion object {
        const val SPLASH_FADE_MS = 350L
    }
}
