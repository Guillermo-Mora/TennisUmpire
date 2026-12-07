package com.guimor.tennisumpire.feature.onboarding

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.pager.rememberPagerState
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

private const val ONBOARDING_PAGE_COUNT = 3

@Composable
fun OnboardingScreen(
    onNavigateToMainScreen: () -> Unit,
) {
    //The pager is Compose-only state, so it lives in the screen instead of a ViewModel.
    val pagerState = rememberPagerState { ONBOARDING_PAGE_COUNT }
    val scope = rememberCoroutineScope()
    if (pagerState.currentPage >= 1) {
        BackHandler {
            scope.launch {
                pagerState.animateScrollToPage(pagerState.currentPage - 1)
            }
        }
    }
    val goToPage: (Int) -> Unit = { index ->
        scope.launch {
            pagerState.animateScrollToPage(index.coerceIn(0, ONBOARDING_PAGE_COUNT - 1))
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
                    state = pagerState,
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
                                onNextPage = { goToPage(pagerState.currentPage + 1) },
                            )

                            1 -> OnboardingScreen2(
                                onNextPage = { goToPage(pagerState.currentPage + 1) },
                            )

                            else -> OnboardingSettingsRoot(
                                onNavigateToMainScreen = onNavigateToMainScreen,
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
                    repeat(ONBOARDING_PAGE_COUNT) {
                        val color =
                            if (pagerState.currentPage == it) colorScheme.primary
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
