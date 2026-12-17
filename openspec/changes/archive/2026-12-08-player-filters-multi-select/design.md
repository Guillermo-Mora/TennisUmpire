# Design

## Context

See `proposal.md` for motivation and `specs/ui/player-filters/spec.md` for the behavior contract.

The current panel is built from single-value controls. `PlayerFilters` stores nullable
`Country`, `PlayerGender`, `PlayerDominantHand` and `PlayerBackhand` values plus a boolean;
`Player.matchesFilters` compares each one with equality; `PlayerFiltersSaver` encodes five
strings; and `PlayerFiltersSheet` lays out three `FormDropDownMenu` rows and one
`FormDropDownMenuWithSearch` row, all using the `rowLabel` variant that puts the attribute name on
the left and the control on the right.

Constraints that shape the approach:

- `Player.country`, `gender`, `dominantHand` and `backhand` are nullable, so "no restriction" and
  "every known value selected" are not equivalent.
- The sheet caps its content at 560 dp and scrolls its body; the actions stay outside the scroll.
- Compose BOM 2026.12 provides a stable `FlowRow`, and Material 3 1.5 provides `FilterChip`,
  `InputChip` and `HorizontalDivider`.
- `docs/testing.md` makes L1 and L2 tests mandatory; L4 Compose UI tests are a follow-up level.
- `FormDropDownMenuWithSearch` is also used by Settings and the player form, so it cannot be
  reshaped around the filter use case.

## Goals / Non-Goals

**Goals:**

- Make every attribute independently multi-valued without changing the staged draft lifecycle.
- Keep the existing filter semantics for "no selection" and for missing player values.
- Persist multi-value filters across process death with a format that still reads the current
  single-value encoding.
- Present the panel as labelled sections with wrapping chips, dividers and a dedicated country
  picker.

**Non-Goals:**

- Adding new attribute values (for example an ambidextrous backhand) or new filter attributes.
- Changing the country list order or localizing its sort order.
- Reworking the app bar badge beyond the count definition.
- Adding L4 UI tests; the testing guide treats them as a later level.
- Migrating stored data: filters are session state, not persisted records.

## Decisions

### Model: `Set<T>` with empty meaning unrestricted

Replace each nullable attribute with a `Set` (`countries`, `genders`, `dominantHands`,
`backhands`). Empty is the "all" state. A set gives O(1) membership checks during paging, removes
duplicates for free and has value equality, which `rememberSaveable` already relies on.

Alternatives considered:

- `List<T>`: preserves selection order but allows duplicates and makes membership O(n).
- A sealed `All | Values(...)` type: more explicit, but it adds a branch to every consumer and
  makes the default constructor less convenient.

The set wins because the UI never needs selection order, and the existing default-argument style
(`PlayerFilters()`) keeps working.

### Matching: OR inside an attribute, AND across attributes

`matchesFilters` becomes:

```kotlin
(filters.countries.isEmpty() || country in filters.countries) &&
    (filters.genders.isEmpty() || gender in filters.genders) &&
    (filters.dominantHands.isEmpty() || dominantHand in filters.dominantHands) &&
    (filters.backhands.isEmpty() || backhand in filters.backhands) &&
    (!filters.onlyFavourites || favourite)
```

The empty check is deliberate: it is what keeps players with missing values in the result when the
attribute is unrestricted. For the same reason, the model does not normalize "all known options
selected" to an empty set; that normalization would silently change the result for players with a
null attribute.

### Persistence: flat, separator-joined enum names

`encodePlayerFilters` keeps returning a `List<String>`, but each attribute slot holds its selected
enum names joined by `|` (`"ES|FR"`, or `""` for none). `decodePlayerFilters` splits the slot,
drops blanks and unknown names, and keeps the current tolerant behavior.

Why this shape:

- `listSaver` needs a flat list of bundle-safe values; nested lists are avoidable complexity.
- Enum names cannot contain `|`, so the separator is unambiguous.
- The old encoding (`"ES"`) is a one-element join, so saved state written by the current build
  still decodes. No version marker or migration step is needed.
- Unknown names still fall back to "no restriction" instead of crashing, preserving the current
  guarantee.

Alternative considered: a custom `Saver` returning a `Bundle` with a string array per attribute.
It works, but it is more code for the same result and breaks the existing `listSaver` pattern.

### Chips: `FilterChip` with a leading icon and a trailing X

Each option is a `FilterChip` with the option icon in `leadingIcon` and, when selected,
`closeIcon` in `trailingIcon`. The whole chip toggles on tap; the X is the visual affordance, not a
separate target. This keeps a full chip-sized touch target and lets `FilterChip`'s built-in
selected semantics do the accessibility work.

Alternatives considered:

- `InputChip`: designed for removable input, but its semantics describe removal rather than a
  filter toggle, and it has no selected state to announce.
- An `IconButton` inside the trailing slot: creates a second, cramped target inside the chip and
  complicates the semantics.

The chips wrap in a `FlowRow`. A lazy grid is unnecessary because each group has at most a handful
of options and the whole body is already a scrolling column.

### Icon mapping: one shared source for form and filters

The form already maps values to icons inline (`maleIcon`/`femaleIcon`, `pan_toolIcon` with a
mirrored left hand, `sign_languageIcon` for the two-handed backhand). Extract that mapping into a
small shared helper so the chips and the form cannot drift. Mirroring stays a presentation detail:
the chip applies the same horizontal flip as the form.

### Country picker: a new generic multi-select component

Add `FormMultiSelectDropDownMenuWithSearch<T>` to `ui/designsystem` instead of adding a mode flag to
`FormDropDownMenuWithSearch`. The existing component is used by Settings and the player form and
has a close-on-select contract that does not fit multi-select.

Component behavior:

- The anchor is an `ExposedDropdownMenuBox` field showing `allLabel`, the single item label, or a
  count summary.
- The menu contains the search field and a `LazyColumn` of options. Each option row is a
  `DropdownMenuItem` with a `Checkbox(onCheckedChange = null)` (or equivalent selected semantics)
  so screen readers announce the checked state while the row handles the tap.
- Selecting an option does not close the menu and does not clear the search text, so several
  matches can be selected in a row.
- An "all" row at the top clears the selection.
- Selected countries render below the anchor as `InputChip`s with the flag and a trailing X. The
  whole chip removes the country and announces "Remove <country>".
- Chips render in a stable order (the option list order), not selection order, so removing one does
  not reshuffle the rest.

Alternative considered: a country-specific component. The generic version costs little, mirrors
the existing generic search dropdown and leaves room for another searchable multi-select filter.

### Layout: full-bleed dividers, padded sections

The sheet's content column stops applying a single horizontal padding. Each section owns its
16 dp padding, and `HorizontalDivider` spans the content column edge to edge. The 560 dp content cap
stays, so on a tablet the divider stops at the content column rather than at the raw sheet edge.
The title and the action row keep their padding.

### Badge: count selected values, cap the display

`activeCount` becomes the number of selected values plus the favourites toggle. The badge text is
capped at `9+`, while the accessibility description keeps the real number. Counting sections was
the alternative; it is more stable as the number of countries grows, but it hides the fact that
three countries are three restrictions and reads oddly next to the multi-select UI.

## Risks / Trade-offs

- **Selecting every option still excludes players with a missing value** -> Keep "no selection"
  as the only unrestricted state, document it in the spec, and avoid offering an "all" chip that
  would imply equivalence.
- **The badge can grow quickly with many countries** -> Cap the visible text at `9+`; keep the
  exact count in the content description.
- **Many selected countries make the chip row tall** -> The sheet body already scrolls; chips wrap
  in a `FlowRow` and the actions stay pinned below the scroll area.
- **The menu stays open with the keyboard visible** -> The sheet already uses `imePadding` and the
  spec requires the actions to remain visible above the keyboard; verify on a short screen.
- **A generic component can accumulate options it does not need** -> Keep the API to selection,
  search, labels and item rendering; do not add filter-specific concepts to it.
- **`FormDropDownMenu` becomes dead code** -> Remove it in the same change if no usage remains, or
  keep it deliberately as a design-system building block; the task records the choice.
- **Country order stays English-alphabetical** -> Pre-existing behavior; changing it is a separate
  localization decision.

## Migration Plan

No data migration. The new saver reads the current single-value encoding, and filters are not
persisted outside saved instance state. Rolling back is a code revert; saved state written by the
new build decodes as a single value per attribute under the old decoder only if it contains no
separator, so a rollback after selecting several values may drop the extra values. That is
acceptable for session state.

## Open Questions

None that change the spec or the task breakdown. Localized country sorting and an L4 test suite are
deferred to separate changes.
