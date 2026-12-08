package com.guimor.tennisumpire.feature.main.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.MainSearchField
import com.guimor.tennisumpire.ui.designsystem.TitleCustomTopAppBar
import com.guimor.tennisumpire.ui.icons.tuneIcon

/**
 * Top app bar shown on the Players and Rules tabs: the search field fills the title slot and
 * the filter and settings actions follow it. The filter action shows a badge with the number of
 * applied filters and announces it to accessibility services.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainSearchTopAppBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    activeFilterCount: Int,
    onNavigateToSettings: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    TitleCustomTopAppBar(
        titleContent = {
            MainSearchField(
                query = query,
                onQueryChange = onQueryChange,
            )
        },
        onNavigateToSettings = onNavigateToSettings,
        scrollBehavior = scrollBehavior,
        actions = {
            Box {
                IconButton(onClick = onFilterClick) {
                    Icon(
                        imageVector = tuneIcon,
                        contentDescription = if (activeFilterCount > 0) {
                            stringResource(
                                R.string.content_description_filter_with_count,
                                activeFilterCount
                            )
                        } else {
                            stringResource(R.string.content_description_filter)
                        },
                    )
                }
                if (activeFilterCount > 0) {
                    Badge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clearAndSetSemantics { },
                    ) {
                        Text(text = activeFilterBadgeLabel(activeFilterCount))
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun MainSearchTopAppBarPreview() {
    MaterialTheme {
        MainSearchTopAppBar(
            query = "Nina",
            onQueryChange = { },
            onFilterClick = { },
            activeFilterCount = 12,
            onNavigateToSettings = { },
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        )
    }
}
