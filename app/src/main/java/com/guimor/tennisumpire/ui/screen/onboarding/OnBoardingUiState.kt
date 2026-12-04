package com.guimor.tennisumpire.ui.screen.onboarding

import androidx.compose.foundation.pager.PagerState

data class OnBoardingUiState(
    val pagerState: PagerState = PagerState(pageCount = { 3 })
)