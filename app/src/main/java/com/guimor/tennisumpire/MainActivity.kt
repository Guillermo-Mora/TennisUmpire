package com.guimor.tennisumpire

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guimor.tennisumpire.feature.settings.SettingsViewModel
import com.guimor.tennisumpire.navigation.NavigationRoot
import com.guimor.tennisumpire.ui.theme.TennisUmpireTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val preferencesDataStoreViewModel: SettingsViewModel
            by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onAppLaunch(context = this)
        enableEdgeToEdge()
        setContent {
            val uiState by preferencesDataStoreViewModel.uiState.collectAsStateWithLifecycle()
            TennisUmpireTheme(
                theme = uiState.theme
            ) {
                NavigationRoot()
            }
        }
    }
}