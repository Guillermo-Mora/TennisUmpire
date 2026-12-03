package com.guimor.tennisumpire.ui.screen.onboarding

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.components.onboarding.OnBoardingScreenContent

@Composable
fun OnBoardingScreen2(
    onNextPage: () -> Unit
) {
    OnBoardingScreenContent(
        buttonText = stringResource(R.string.onboarding_continue),
        buttonAction = { onNextPage() }
    ) {
        Text(
            text = stringResource(R.string.onboarding_track_matches),
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            lineHeight = 40.sp
        )
    }
}
