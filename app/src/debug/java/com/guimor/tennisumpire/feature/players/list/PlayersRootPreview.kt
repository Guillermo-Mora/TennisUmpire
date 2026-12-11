package com.guimor.tennisumpire.feature.players.list

import android.annotation.SuppressLint
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.ui.message.UiMessageManager

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    widthDp = 300
)
@Composable
fun PlayersRootPreview() {
    MaterialTheme {
        Scaffold {
            PlayersRoot(
                searchQuery = "",
                filters = PlayerFilters(),
                onNavigateBack = { },
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                viewModel = viewModel {
                    PlayersViewModel(
                        playerRepository = FakePlayerRepository(),
                        uiMessageManager = UiMessageManager()
                    )
                },
                onNavigateToEditPlayer = { _ -> },
                onNavigateToDuplicatePlayer = { _ -> },
                onNavigateToPlayerProfile = {},
            )
        }
    }
}
