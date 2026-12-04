package com.guimor.tennisumpire.feature.onboarding

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<OnboardingUiState> =
        MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun targetNextPage(): Int = targetPage(uiState.value.pagerState.currentPage + 1)

    fun targetPreviousPage(): Int = targetPage(uiState.value.pagerState.currentPage - 1)

    fun targetPage(index: Int): Int {
        val pagerState = uiState.value.pagerState
        if (pagerState.pageCount == 0) return pagerState.currentPage
        return index.coerceIn(0, pagerState.pageCount - 1)
    }
}