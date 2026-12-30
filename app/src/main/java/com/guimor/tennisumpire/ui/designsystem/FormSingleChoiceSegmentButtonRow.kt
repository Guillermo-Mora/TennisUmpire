package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption

/**
 * Supporting text precedence for a segmented row: a validation error wins over the required hint.
 */
fun singleChoiceSupportingText(
    required: Boolean,
    requiredText: String,
    errorText: String?,
): String? = when {
    errorText != null -> errorText
    required -> requiredText
    else -> null
}

@Composable
fun <T> FormSingleChoiceSegmentedButtonRow(
    label: String? = null,
    icon: ImageVector? = null,
    selectedOption: T?,
    options: List<SegmentedButtonOption<T>>,
    onClick: (optionValue: T) -> Unit,
    required: Boolean = false,
    errorText: String? = null,
    singleLineOptionLabels: Boolean = false,
) {
    val requiredText = stringResource(R.string.required)
    val supportingText = singleChoiceSupportingText(
        required = required,
        requiredText = requiredText,
        errorText = errorText,
    )
    Row(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier
                            .size(24.dp),
                    )
                }
                label?.let { label -> Text(label) }
            }
            SmallSpacer()
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth(),
            ) {
                options.forEachIndexed { index, option ->
                    SegmentedButton(
                        modifier = if (singleLineOptionLabels) {
                            Modifier.weight(1f)
                        } else {
                            Modifier
                        },
                        selected = option.value == selectedOption,
                        onClick = { onClick(option.value) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size,
                        ),
                        icon = {
                            SegmentedButtonDefaults.Icon(active = option.value == selectedOption)
                        },
                        label = {
                            OptionLabel(
                                option = option,
                                singleLine = singleLineOptionLabels,
                            )
                        }
                    )
                }
            }
            supportingText?.let { text ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    color = if (errorText != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun <T> OptionLabel(
    option: SegmentedButtonOption<T>,
    singleLine: Boolean,
) {
    val icon = option.icon
    if (icon != null) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = option.label,
                modifier = if (option.mirrorIcon) {
                    Modifier.scale(scaleX = -1f, scaleY = 1f)
                } else {
                    Modifier
                }
            )
            option.label?.let { label ->
                OptionText(
                    text = label,
                    singleLine = singleLine,
                    modifier = if (singleLine) Modifier.weight(1f, fill = false) else Modifier,
                )
            }
        }
    } else {
        option.label?.let { label ->
            OptionText(text = label, singleLine = singleLine)
        }
    }
}

@Composable
private fun OptionText(
    text: String,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
) {
    if (singleLine) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
            modifier = modifier,
        )
    } else {
        Text(
            text = text,
            modifier = modifier,
        )
    }
}
