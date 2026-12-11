package com.guimor.tennisumpire.feature.players.profile

sealed interface PlayerProfileEvent {
    data object OnToggleFavourite : PlayerProfileEvent
    data object OnDeletePlayer : PlayerProfileEvent
    data object OnEditPlayer : PlayerProfileEvent
    data object OnDuplicatePlayer : PlayerProfileEvent
    data object OnBackPressed : PlayerProfileEvent
}
