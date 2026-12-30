package com.guimor.tennisumpire.feature.results.form

sealed interface ResultFormSelector {
    data object Rule : ResultFormSelector

    data class Player(val slot: ResultPlayerSlot) : ResultFormSelector
}

/**
 * Screen-only selector sheet state. Only one selector can be open at a time, and opening,
 * selecting, clearing, or dismissing resets the search query.
 */
data class ResultFormSelectorState(
    val openSelector: ResultFormSelector? = null,
    val searchQuery: String = "",
) {
    fun opened(selector: ResultFormSelector): ResultFormSelectorState =
        ResultFormSelectorState(openSelector = selector)

    fun withSearchQuery(query: String): ResultFormSelectorState =
        copy(searchQuery = query)

    fun dismissed(): ResultFormSelectorState = ResultFormSelectorState()

    fun selected(onSelected: () -> Unit): ResultFormSelectorState {
        onSelected()
        return dismissed()
    }

    fun cleared(onClear: () -> Unit): ResultFormSelectorState {
        onClear()
        return dismissed()
    }
}
