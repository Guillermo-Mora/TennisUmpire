package com.guimor.tennisumpire.feature.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.high_chairIcon
import com.guimor.tennisumpire.feature.onboarding.components.OnboardingScreenContent


@Composable
fun OnboardingScreen1(
    onNextPage: () -> Unit,
) {
    OnboardingScreenContent(
        buttonText = stringResource(R.string.onboarding_get_started),
        buttonAction = { onNextPage() }
    ) {
        Icon(
            imageVector = high_chairIcon,
            contentDescription = stringResource(R.string.content_description_tennis_chair_umpire),
            modifier = Modifier
                .fillMaxSize(0.3F)
        )
        Text(
            text = stringResource(R.string.app_name),
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
        )
        Text(
            text = stringResource(R.string.onboarding_app_subtitle)
        )
    }
}
