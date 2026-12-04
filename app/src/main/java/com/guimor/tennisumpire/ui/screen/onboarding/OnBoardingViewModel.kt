package com.guimor.tennisumpire.ui.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnBoardingViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<OnBoardingUiState> =
        MutableStateFlow(OnBoardingUiState())
    val uiState: StateFlow<OnBoardingUiState> = _uiState.asStateFlow()

    fun nextPage() {
        goToPage(uiState.value.pagerState.currentPage + 1)
    }

    fun previousPage() {
        goToPage(uiState.value.pagerState.currentPage - 1)
    }

    fun goToPage(index: Int) {
        val pagerState = uiState.value.pagerState
        if (pagerState.pageCount == 0) return
        val targetPage = index.coerceIn(0, pagerState.pageCount - 1)
        viewModelScope.launch {
            pagerState.animateScrollToPage(targetPage)
        }
    }
}