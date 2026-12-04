package com.guimor.tennisumpire.feature.onboarding

import androidx.compose.foundation.pager.PagerState

data class OnboardingUiState(
    val pagerState: PagerState = PagerState(pageCount = { 3 })
)