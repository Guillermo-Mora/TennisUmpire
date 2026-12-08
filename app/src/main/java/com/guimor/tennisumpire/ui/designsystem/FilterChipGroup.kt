package com.guimor.tennisumpire.ui.designsystem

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.closeIcon

/**
 * Leading icon of a filter chip. [mirrorHorizontally] lets a directional icon point the other
 * way without needing a separate asset.
 */
data class FilterChipIcon(
    val imageVector: ImageVector,
    val mirrorHorizontally: Boolean = false,
)

/**
 * One filter section: a subtitle followed by a wrapping row of chips. A selected chip shows a
 * trailing X as the visual affordance, while the whole chip keeps the tap target and the built-in
 * selected semantics of `FilterChip`. The leading icon is optional.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun <T> FilterChipGroup(
    title: String,
    options: List<T>,
    selectedOptions: Set<T>,
    optionLabel: @Composable (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionIcon: ((T) -> FilterChipIcon)? = null,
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
                val icon = optionIcon?.invoke(option)
                val label = optionLabel(option)
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggle(option) },
                    label = { Text(label) },
                    leadingIcon = icon?.let {
                        {
                            Icon(
                                imageVector = it.imageVector,
                                contentDescription = null,
                                modifier = if (it.mirrorHorizontally) {
                                    Modifier.scale(scaleX = -1f, scaleY = 1f)
                                } else {
                                    Modifier
                                },
                            )
                        }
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

@Preview(showBackground = true, widthDp = 240)
@Composable
private fun FilterChipGroupPreview() {
    MaterialTheme {
        FilterChipGroup(
            title = "Options",
            options = listOf("First", "Second", "Third"),
            selectedOptions = setOf("Second"),
            optionLabel = { option -> option },
            onToggle = {},
        )
    }
}
