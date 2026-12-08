package com.guimor.tennisumpire.feature.players.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.feature.players.components.PlayerAttributeIcon
import com.guimor.tennisumpire.feature.players.components.attributeIcon
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.icons.closeIcon

/**
 * One filter section: a subtitle followed by a wrapping row of chips. A selected chip shows a
 * trailing X as the visual affordance, while the whole chip keeps the tap target and the built-in
 * selected semantics of `FilterChip`.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun <T> PlayerFilterChipGroup(
    title: String,
    options: List<T>,
    selectedOptions: Set<T>,
    optionLabel: @Composable (T) -> String,
    optionIcon: (T) -> PlayerAttributeIcon,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
        )
        SmallSpacer()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option in selectedOptions
                val attributeIcon = optionIcon(option)
                val label = optionLabel(option)
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggle(option) },
                    label = { Text(label) },
                    leadingIcon = {
                        Icon(
                            imageVector = attributeIcon.imageVector,
                            contentDescription = null,
                            modifier = if (attributeIcon.mirrorHorizontally) {
                                Modifier.scale(scaleX = -1f, scaleY = 1f)
                            } else {
                                Modifier
                            },
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = closeIcon,
                                contentDescription = stringResource(
                                    R.string.content_description_remove_item,
                                    label,
                                ),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 160)
@Composable
private fun PlayerFilterChipGroupPreview() {
    MaterialTheme {
        PlayerFilterChipGroup(
            title = "Gender",
            options = PlayerGender.entries,
            selectedOptions = setOf(PlayerGender.FEMALE),
            optionLabel = { gender -> stringResource(gender.displayName) },
            optionIcon = { gender -> gender.attributeIcon },
            onToggle = {},
        )
    }
}
