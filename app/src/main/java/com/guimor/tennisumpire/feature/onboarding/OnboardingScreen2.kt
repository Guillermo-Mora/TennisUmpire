package com.guimor.tennisumpire.feature.onboarding

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.feature.onboarding.components.OnboardingScreenContent

@Composable
fun OnboardingScreen2(
    onNextPage: () -> Unit
) {
    OnboardingScreenContent(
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
