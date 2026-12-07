package com.guimor.tennisumpire.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun OnboardingRoot(
    onNavigateToMainScreen: () -> Unit,
) {
    OnboardingScreen(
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
