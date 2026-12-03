package com.guimor.tennisumpire.domain.ui_messages

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

data class UiText(
    @param:StringRes val resourceId: Int,
    val args: List<Any> = emptyList()
)

@Composable
fun UiText.asString(): String = stringResource(resourceId, *args.toTypedArray())
