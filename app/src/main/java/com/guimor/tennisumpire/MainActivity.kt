package com.guimor.tennisumpire

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.navigation.NavigationRoot
import com.guimor.tennisumpire.ui.theme.TennisUmpireTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // The app-scoped flow starts eagerly, so the splash only waits for its first value.
        splashScreen.setKeepOnScreenCondition {
            userPreferencesRepository.preferences.value is UserPreferences.LoadingUserPreferences
        }
        onAppLaunch(context = this)
        enableEdgeToEdge()
        setContent {
            val preferences by userPreferencesRepository.preferences
                .collectAsStateWithLifecycle()
            val loadedPreferences = preferences as? UserPreferences.LoadedUserPreferences
                ?: return@setContent
            TennisUmpireTheme(theme = loadedPreferences.theme) {
                NavigationRoot(preferences = loadedPreferences)
            }
        }
    }
}
