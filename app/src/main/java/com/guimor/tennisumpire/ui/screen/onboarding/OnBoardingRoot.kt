package com.guimor.tennisumpire.ui.screen.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OnBoardingRoot(
    onNavigateToMainScreen: () -> Unit,
    viewModel: OnBoardingViewModel = viewModel { OnBoardingViewModel() },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.pagerState.currentPage >= 1) {
        BackHandler {
            viewModel.previousPage()
        }
    }
    OnBoardingScreen(
        uiState = uiState,
        viewModel = viewModel,
        onNavigateToMainScreen = onNavigateToMainScreen,
    )
}

@Preview
@Composable
fun OnBoardingRootPreview() {
    OnBoardingRoot(
        onNavigateToMainScreen = {}
    )
}
