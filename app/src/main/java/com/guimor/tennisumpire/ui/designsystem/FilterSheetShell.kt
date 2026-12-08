package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R

private const val CONTENT_MAX_WIDTH_DP = 560
private val SectionPadding = 16.dp
private val SectionVerticalPadding = 8.dp

/**
 * Shared body of a filter modal sheet: title, scrollable sections and the Cancel/Reset/Apply
 * footer. The scrollable column is separated so it can be previewed at phone and tablet widths.
 */
@Composable
fun FilterSheetShell(
    title: String,
    onCancel: () -> Unit,
    onReset: () -> Unit,
    resetEnabled: Boolean,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CONTENT_MAX_WIDTH_DP.dp)
                .fillMaxWidth()
                .imePadding(),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(
                    horizontal = SectionPadding,
                    vertical = SectionVerticalPadding,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                content = content,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = SectionPadding,
                        vertical = SectionVerticalPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onCancel) {
                    Text(text = stringResource(R.string.filter_cancel))
                }
                TextButton(
                    onClick = onReset,
                    enabled = resetEnabled,
                ) {
                    Text(text = stringResource(R.string.filter_reset))
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = onApply) {
                    Text(text = stringResource(R.string.filter_apply))
                }
            }
        }
    }
}

/**
 * Padded section inside a filter sheet. Keeps the horizontal and vertical rhythm of the shell.
 */
@Composable
fun FilterSheetSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.padding(
            horizontal = SectionPadding,
            vertical = SectionVerticalPadding,
        ),
        content = content,
    )
}
