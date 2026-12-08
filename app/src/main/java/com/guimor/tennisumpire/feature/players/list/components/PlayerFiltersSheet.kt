package com.guimor.tennisumpire.feature.players.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.search.SearchText
import com.guimor.tennisumpire.feature.players.components.attributeIcon
import com.guimor.tennisumpire.feature.players.list.PlayerFiltersSaver
import com.guimor.tennisumpire.ui.designsystem.FormMultiSelectDropDownMenuWithSearch
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon

private const val CONTENT_MAX_WIDTH_DP = 560
private val SectionPadding = 16.dp
private val SectionVerticalPadding = 8.dp

/**
 * Modal sheet that edits a draft of the player filters. Applying commits the draft; cancelling or
 * dismissing discards it. Reset clears the draft in place and never commits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerFiltersSheet(
    appliedFilters: PlayerFilters,
    onApply: (PlayerFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    /*
     * A popup menu inside the sheet measures its lazy option list with intrinsic constraints,
     * which a lazy list cannot answer. A concrete width short-circuits that measurement, and
     * deriving it from the screen keeps the menu inside narrow phones.
     */
    var draft by rememberSaveable(appliedFilters, stateSaver = PlayerFiltersSaver) {
        mutableStateOf(appliedFilters)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        PlayerFiltersSheetContent(
            draft = draft,
            onDraftChange = { filters -> draft = filters },
            onApply = { onApply(draft) },
            onCancel = onDismiss,
        )
    }
}

/**
 * Sheet body separated from the modal container so it can be previewed at phone and tablet
 * widths. Each section owns its horizontal padding and the dividers span the content width.
 */
@Composable
internal fun PlayerFiltersSheetContent(
    draft: PlayerFilters,
    onDraftChange: (PlayerFilters) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CONTENT_MAX_WIDTH_DP.dp)
                .fillMaxWidth()
                .imePadding(),
        ) {
            Text(
                text = stringResource(R.string.filter_title),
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
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = SectionPadding,
                        vertical = SectionVerticalPadding,
                    ),
                ) {
                    FormMultiSelectDropDownMenuWithSearch(
                        label = stringResource(R.string.player_country),
                        options = Country.entries,
                        selectedOptions = draft.countries,
                        onSelectionChange = { countries ->
                            onDraftChange(draft.copy(countries = countries))
                        },
                        getItemValue = { country -> stringResource(country.displayName) },
                        allLabel = stringResource(R.string.filter_all_countries),
                        searchFilter = { searchValue, countries ->
                            countries.filter { country ->
                                SearchText.matches(
                                    query = searchValue,
                                    target = stringResource(country.displayName),
                                )
                            }
                        },
                        itemIcon = { country -> painterResource(country.flag) },
                        countLabel = { count ->
                            pluralStringResource(R.plurals.filter_country_count, count, count)
                        },
                    )
                }
                HorizontalDivider()
                PlayerFilterChipGroup(
                    title = stringResource(R.string.player_gender),
                    options = PlayerGender.entries,
                    selectedOptions = draft.genders,
                    optionLabel = { gender -> stringResource(gender.displayName) },
                    optionIcon = { gender -> gender.attributeIcon },
                    onToggle = { gender ->
                        onDraftChange(draft.copy(genders = draft.genders.toggle(gender)))
                    },
                )
                HorizontalDivider()
                PlayerFilterChipGroup(
                    title = stringResource(R.string.player_dominant_hand),
                    options = PlayerDominantHand.entries,
                    selectedOptions = draft.dominantHands,
                    optionLabel = { hand -> stringResource(hand.displayName) },
                    optionIcon = { hand -> hand.attributeIcon },
                    onToggle = { hand ->
                        onDraftChange(
                            draft.copy(dominantHands = draft.dominantHands.toggle(hand))
                        )
                    },
                )
                HorizontalDivider()
                PlayerFilterChipGroup(
                    title = stringResource(R.string.player_backhand),
                    options = PlayerBackhand.entries,
                    selectedOptions = draft.backhands,
                    optionLabel = { backhand -> stringResource(backhand.displayName) },
                    optionIcon = { backhand -> backhand.attributeIcon },
                    onToggle = { backhand ->
                        onDraftChange(draft.copy(backhands = draft.backhands.toggle(backhand)))
                    },
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = SectionPadding,
                            vertical = SectionVerticalPadding,
                        ),
                ) {
                    FilterChip(
                        selected = draft.onlyFavourites,
                        onClick = {
                            onDraftChange(
                                draft.copy(onlyFavourites = !draft.onlyFavourites)
                            )
                        },
                        label = { Text(stringResource(R.string.filter_favourites_only)) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (draft.onlyFavourites) {
                                    starFilledIcon
                                } else {
                                    starIcon
                                },
                                contentDescription = null,
                            )
                        },
                        trailingIcon = if (draft.onlyFavourites) {
                            {
                                Icon(
                                    imageVector = closeIcon,
                                    contentDescription = stringResource(
                                        R.string.content_description_remove_item,
                                        stringResource(R.string.filter_favourites_only),
                                    ),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }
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
                    onClick = { onDraftChange(PlayerFilters()) },
                    enabled = draft.isActive,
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

private fun <T> Set<T>.toggle(value: T): Set<T> =
    if (value in this) this - value else this + value

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun PlayerFiltersSheetContentPhonePreview() {
    MaterialTheme {
        var draft by remember {
            mutableStateOf(
                PlayerFilters(
                    countries = setOf(Country.COLOMBIA, Country.SPAIN),
                    genders = setOf(PlayerGender.FEMALE),
                    dominantHands = setOf(PlayerDominantHand.LEFT),
                    backhands = setOf(PlayerBackhand.TWO_HANDED),
                    onlyFavourites = true,
                )
            )
        }
        PlayerFiltersSheetContent(
            draft = draft,
            onDraftChange = { draft = it },
            onApply = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 600, heightDp = 720)
@Composable
private fun PlayerFiltersSheetContentTabletPreview() {
    MaterialTheme {
        PlayerFiltersSheetContent(
            draft = PlayerFilters(),
            onDraftChange = {},
            onApply = {},
            onCancel = {},
        )
    }
}
