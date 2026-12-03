package com.guimor.tennisumpire.ui.components.snackbar_host

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.ui_messages.asString
import com.guimor.tennisumpire.ui.icons.check_circleIcon
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.errorIcon
import com.guimor.tennisumpire.ui.icons.infoIcon
import com.guimor.tennisumpire.ui.messages.UiMessage
import com.guimor.tennisumpire.ui.messages.UiMessageType

/**
 * Shared snackbar state provided once at the navigation root, so a message survives navigation.
 * The default value keeps previews working without a provider.
 */
val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }

@Composable
fun OperationSnackBarHost(
    snackBarHostState: SnackbarHostState = LocalSnackbarHostState.current
) {
    SnackbarHost(
        hostState = snackBarHostState,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .shadow(elevation = 5.dp, shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.onBackground)
    ) { snackBarData ->
        val visuals = snackBarData.visuals as OperationSnackBarVisuals
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(8f)
            ) {
                Icon(
                    imageVector = when (visuals.uiMessage.type) {
                        UiMessageType.ERROR -> errorIcon
                        UiMessageType.INFO -> infoIcon
                        UiMessageType.SUCCESS -> check_circleIcon
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.background
                )
                Text(
                    text = visuals.uiMessage.text.asString(),
                    color = MaterialTheme.colorScheme.background,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp
                )
            }
            Row(
                modifier = Modifier
                    .weight(2f),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { snackBarHostState.currentSnackbarData?.dismiss() },
                ) {
                    Icon(
                        imageVector = closeIcon,
                        contentDescription = stringResource(R.string.content_description_close_message),
                        tint = MaterialTheme.colorScheme.background
                    )
                }
            }
        }
    }
}

data class OperationSnackBarVisuals (
    val uiMessage: UiMessage,
    override val duration: SnackbarDuration,
    override val actionLabel: String? = null,
    override val message: String = "",
    override val withDismissAction: Boolean = false
) : SnackbarVisuals
