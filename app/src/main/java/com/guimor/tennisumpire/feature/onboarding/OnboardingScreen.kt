package com.guimor.tennisumpire.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.feature.onboarding.settings.OnboardingSettingsRoot
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel,
    onNavigateToMainScreen: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val goToPage: (Int) -> Unit = { index ->
        scope.launch {
            uiState.pagerState.animateScrollToPage(viewModel.targetPage(index))
        }
    }
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                HorizontalPager(
                    state = uiState.pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(
                            weight = 1F,
                            fill = true
                        )
                ) { page ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            space = 16.dp,
                            alignment = Alignment.CenterVertically
                        ),
                    ) {
                        when (page) {
                            0 -> OnboardingScreen1(
                                onNextPage = { goToPage(uiState.pagerState.currentPage + 1) },
                            )

                            1 -> OnboardingScreen2(
                                onNextPage = { goToPage(uiState.pagerState.currentPage + 1) },
                            )

                            else -> OnboardingSettingsRoot(
                                onNextPage = {
                                    onNavigateToMainScreen()
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .padding()
                        .wrapContentHeight()
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(bottom = 26.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    repeat(uiState.pagerState.pageCount) {
                        val color =
                            if (uiState.pagerState.currentPage == it) colorScheme.primary
                            else colorScheme.surfaceContainerHighest
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(color)
                                .size(10.dp)
                                .clickable(
                                    onClick = {
                                        goToPage(it)
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}
