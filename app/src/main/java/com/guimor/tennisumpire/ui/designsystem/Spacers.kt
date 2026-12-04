package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SmallSpacer() {
    Spacer(
        modifier = Modifier
            .height(8.dp)
    )
}

@Composable
fun DefaultSpacer() {
    Spacer(
        modifier = Modifier
            .height(16.dp)
    )
}

@Composable
fun BigSpacer() {
    Spacer(
        modifier = Modifier
            .height(32.dp)
    )
}

@Composable
fun LastRegistrySpacer() {
    Spacer(Modifier.height(84.dp))
}
