package com.guimor.tennisumpire.feature.players.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.ui.effects.UiEffectChannel
import com.guimor.tennisumpire.ui.message.EntityType
import com.guimor.tennisumpire.ui.message.OperationAction
import com.guimor.tennisumpire.ui.message.OperationMessages
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayersViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val uiMessageManager: UiMessageManager,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val filters = MutableStateFlow(PlayerFilters())

    /**
     * The query and the filters update immediately so the empty-results message reacts as the
     * user types or applies filters. The paged result below is the part that waits for the query
     * debounce.
     */
    val uiState: StateFlow<PlayersUiState> = combine(searchQuery, filters) { query, filters ->
        PlayersUiState(query = query, filters = filters)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayersUiState()
    )

    /**
     * Players are an unbounded collection, so they keep the paging stream. The screen receives
     * the resulting `LazyPagingItems` as a declared UI exception.
     *
     * Only the query is debounced. The debounced query is combined with the filters so applying a
     * filter recreates the Pager immediately. Each loaded page is filtered in memory with both
     * predicates, so paging still loads further matches instead of switching to a complete list.
     */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val players: Flow<PagingData<Player>> = searchQuery
        .debounce { query -> if (query.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        .combine(filters) { query, filters -> query to filters }
        .flatMapLatest { (query, filters) ->
            Pager(
                config = PagingConfig(pageSize = 50)
            ) { playerRepository.getAllPlayers() }
                .flow
                .map { pagingData ->
                    pagingData.filter { player ->
                        player.matchesQueryAndFilters(query = query, filters = filters)
                    }
                }
        }
        .cachedIn(viewModelScope)

    private val uiEffects = UiEffectChannel<PlayersEffect>()
    val effects = uiEffects.effects

    fun onEvent(event: PlayersEvent) {
        when (event) {
            is PlayersEvent.OnDeletePlayer -> deletePlayer(playerUid = event.playerUid)
            is PlayersEvent.OnToggleFavourite -> toggleAddPlayerToFavourites(
                playerUid = event.playerUid
            )

            is PlayersEvent.OnSearchQueryChange -> searchQuery.value = event.query
            is PlayersEvent.OnFiltersChange -> filters.value = event.filters
            PlayersEvent.OnBackPressed -> uiEffects.send(PlayersEffect.NavigateBack)
        }
    }

    private fun toggleAddPlayerToFavourites(playerUid: Int) {
        viewModelScope.launch {
            playerRepository.toggleAddPlayerToFavourites(playerUid)
        }
    }

    private fun deletePlayer(playerUid: Int) {
        viewModelScope.launch {
            val playerAbbreviatedName = playerRepository.getPlayer(playerUid).let {
                "${it.firstName.first().uppercase()}. ${it.lastName}"
            }
            when (val result = playerRepository.deletePlayer(playerUid)) {
                is OperationResult.Success -> uiMessageManager.show(
                    OperationMessages.success(
                        entityType = EntityType.PLAYER,
                        action = OperationAction.DELETED,
                        name = playerAbbreviatedName
                    )
                )

                is OperationResult.Failure -> uiMessageManager.show(
                    OperationMessages.error(
                        entityType = EntityType.PLAYER,
                        error = result.error,
                        name = playerAbbreviatedName
                    )
                )
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
