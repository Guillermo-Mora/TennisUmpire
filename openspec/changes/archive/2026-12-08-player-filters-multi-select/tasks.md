# Tasks

## 1. Filter model and matching

- [x] 1.1 Replace the four nullable fields in `PlayerFilters` with sets (`countries`, `genders`, `dominantHands`, `backhands`) and update `activeCount` to count selected values plus favourites. Update production call sites (`MainScreen`, `PlayersViewModel`, `PlayersUiState`, `PlayersRootPreview`). Verify: `./gradlew :app:compileDebugKotlin` passes.
- [x] 1.2 Update `Player.matchesFilters` to use `isEmpty() || value in set` per attribute, keeping AND across attributes. Verify: `PlayersSearchTest` passes and covers OR within one attribute and AND across attributes.
- [x] 1.3 Migrate `PlayerFiltersTest`, `PlayersEmptyStateTest`, `PlayersViewModelTest` and `PlayersSearchTest` to the set-based constructor. Verify: `./gradlew :app:testDebugUnitTest` passes.
- [x] 1.4 Add tests proving that no selection includes a player with a null attribute, while selecting every known option of that attribute excludes it. Verify: the new tests pass.

## 2. Persistence

- [x] 2.1 Encode each attribute as its selected enum names joined by `|`, and decode by splitting, dropping blanks and unknown names. Verify: `PlayerFiltersSaverTest` round-trips empty, single-value and multi-value filters for every attribute.
- [x] 2.2 Add a decode test for the legacy single-value payload written by the current build. Verify: the legacy payload decodes to a one-element set and the test passes.

## 3. Shared option presentation

- [x] 3.1 Extract the gender, dominant hand and backhand icon mapping from `EditOrNewPlayerScreen` into a shared helper and use it from the form. Verify: the form preview is unchanged and the existing form tests pass.
- [x] 3.2 Apply the same mirrored left-hand treatment used by the form when the icon is rendered in a chip. Verify: the preview shows the left-hand chip mirrored like the form.

## 4. Sheet sections and chips

- [x] 4.1 Restructure the sheet so each section owns its 16 dp horizontal padding and `HorizontalDivider` spans the content width between sections. Verify: previews at phone width and at the 560 dp content cap show full-bleed dividers with the title and actions still padded.
- [x] 4.2 Add a reusable chip group composable with a subtitle and a `FlowRow` of `FilterChip`s, using the attribute icon as `leadingIcon` and the close icon as `trailingIcon` when selected. Verify: a preview shows unselected, selected and wrapped states.
- [x] 4.3 Replace the gender, dominant hand and backhand dropdowns with the chip groups wired to the draft. Verify: tapping toggles values in the draft and apply, cancel and reset still behave as before.
- [x] 4.4 Add the trailing close icon to the favourites chip when selected. Verify: the preview and a device check show the X only while the toggle is on.
- [x] 4.5 Add the chip removal content description and confirm the selected state is announced. Verify: TalkBack announces the label and selected state, and the X is not a separate focus target.

## 5. Country multi-select

- [x] 5.1 Create `FormMultiSelectDropDownMenuWithSearch<T>` in `ui/designsystem` with the anchor field, search field, option rows and an "all" row that clears the selection. Verify: a preview renders and the project compiles.
- [x] 5.2 Make the menu stay open while options are toggled, keep the search text, and give each row checked semantics. Verify: a manual check shows several options can be selected in a row and a screen reader announces the checked state.
- [x] 5.3 Render selected countries as removable flag chips below the anchor and show the summary (`All countries`, the single name, or the count). Verify: previews with zero, one and three selected countries show the correct summary and chips.
- [x] 5.4 Add the plural count string and the "Remove %1$s" string. Verify: `./gradlew :app:assembleDebug` reports no missing resources.
- [x] 5.5 Replace the country dropdown in the sheet with the new component wired to the draft. Verify: selecting and removing countries updates the draft, apply commits it and cancel discards it.
- [x] 5.6 Check the country menu on a short screen with the soft keyboard open. Verify: the body scrolls and the filter actions remain visible above the keyboard.

## 6. App bar badge

- [x] 6.1 Add a pure helper that turns the active filter count into the badge label (`1`-`9`, then `9+`) and test it for zero, four, nine and ten. Verify: the helper test passes.
- [x] 6.2 Wire the helper into `MainSearchTopAppBar`, keeping the real count in the accessibility description. Verify: the app bar preview shows the capped label and TalkBack announces the real number.

## 7. Cleanup and integration

- [x] 7.1 Remove `FormDropDownMenu` if it has no remaining usages, or record why it stays. Verify: a search shows no usages and the build passes.
- [x] 7.2 Run the full unit suite. Verify: `./gradlew :app:testDebugUnitTest` passes.
- [x] 7.3 Validate the change. Verify: `openspec validate player-filters-multi-select --strict` passes.
- [x] 7.4 Walk the delta spec scenarios on a device: open/apply/cancel/reset, rotate, process death, short screen, keyboard, tablet and TalkBack. Verify: each scenario behaves as written.

## Workflow follow-up

- Archive the change after implementation and review are complete.
