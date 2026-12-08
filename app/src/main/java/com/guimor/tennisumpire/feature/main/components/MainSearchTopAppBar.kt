package com.guimor.tennisumpire.feature.main.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.MainSearchField
import com.guimor.tennisumpire.ui.designsystem.TitleCustomTopAppBar
import com.guimor.tennisumpire.ui.icons.more_vertIcon

/**
 * Top app bar shown on the Players and Rules tabs: the search field fills the title slot and
 * the filter (placeholder) and settings actions follow it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainSearchTopAppBar(
    query: String,
    onQueryChange: (String) -> Unit,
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
            IconButton(onClick = { }) {
                Icon(
                    imageVector = more_vertIcon,
                    contentDescription = stringResource(R.string.content_description_filter),
                )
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
            onNavigateToSettings = { },
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        )
    }
}
