package com.guimor.tennisumpire.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoot(
    onNavigateToMainScreen: () -> Unit,
    viewModel: OnboardingViewModel = viewModel { OnboardingViewModel() },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    if (uiState.pagerState.currentPage >= 1) {
        BackHandler {
            scope.launch {
                uiState.pagerState.animateScrollToPage(viewModel.targetPreviousPage())
            }
        }
    }
    OnboardingScreen(
        uiState = uiState,
        viewModel = viewModel,
        onNavigateToMainScreen = onNavigateToMainScreen,
    )
}

@Preview
@Composable
fun OnboardingRootPreview() {
    OnboardingRoot(
        onNavigateToMainScreen = {}
    )
}
