package com.guimor.tennisumpire.ui.screen.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStoreViewModel
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsRoot(
    onNavigateBack: () -> Unit,
    viewModel: PreferencesDataStoreViewModel = viewModel(factory = PreferencesDataStoreViewModel.Factory)
) {
    val uiState by viewModel.userPreferencesDataStore.collectAsStateWithLifecycle()
    val snackBarHostState = LocalSnackbarHostState.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    SettingsScreen(
        onNavigateBack = onNavigateBack,
        viewModel = viewModel,
        uiState = uiState,
        snackBarHostState = snackBarHostState,
        scrollBehavior = scrollBehavior,
    )
}