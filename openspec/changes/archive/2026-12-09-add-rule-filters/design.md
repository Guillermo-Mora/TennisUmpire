# Design

## Context

See `proposal.md` for motivation and `specs/ui/rule-filters/spec.md` for the behavior contract.

The Players list already implements the interaction this change needs: an in-memory filter model,
a draft-based modal sheet, an active-filter count in `MainSearchTopAppBar`, a `rememberSaveable`
saver, an empty-state split and a ViewModel that combines query, filters and the repository. The
Rules list is the same shape of screen, but its filter action is currently inert and its
empty-state logic only looks at the query.

`Rule` stores two `SetRules` blocks: `setRules` (always present) and `decidingSetRules` (nullable,
where `null` means the deciding set uses the same rules). Several `SetRules` fields are nullable
because they only apply to some set types. The form mapper also keeps `tiebreakDecider` only when
`setDecider == TIEBREAK`, so a rule can legitimately have no tiebreak decider even when its set
type is `TIEBREAK`.

## Goals / Non-Goals

**Goals:**

- Reuse the Players filter pattern instead of inventing a second interaction.
- Make the deciding-set selection a scope switch, not just another value filter.
- Keep the matching rules testable as pure functions with no Compose or Room dependency.
- Keep player behavior byte-for-byte identical while sharing the sheet shell and chip group.

**Non-Goals:**

- Filtering by numeric values (`setsQuantity`, `gamesPerSet`, `pointsPerTiebreak`) or by serving
  order. The requested filters are categorical only.
- Any database schema or query change. Filtering stays in memory over `getAllRules()`.
- Reworking the existing rule search, sorting or list layout.

## Decisions

### 1. A dedicated `RuleFilters` domain model

Add `RuleFilters` under `domain/model/rule/`, mirroring `domain/model/player/PlayerFilters`:

```kotlin
data class RuleFilters(
    val setsQuantityTypes: Set<RuleSetsQuantityType> = emptySet(),
    val setTypes: Set<RuleSetType> = emptySet(),
    val setDeciders: Set<RuleSetDecider> = emptySet(),
    val onGameDeuces: Set<RuleOnGameDeuce> = emptySet(),
    val tiebreakDeciders: Set<RuleTiebreakDecider> = emptySet(),
    val decidingSetMode: DecidingSetMode? = null,
    val onlyFavourites: Boolean = false,
) {
    val isActive: Boolean get() = activeCount > 0
    val activeCount: Int get() = /* every selected value + mode + favourites */
}
```

`DecidingSetMode` is a small domain enum (`SAME`, `DIFFERENT`). Keeping it in the domain model
instead of the UI state lets the matching function own the hierarchy.

Why not reuse `PlayerFilters` or a generic map: the attributes and the deciding-set hierarchy are
rule-specific, and a typed model keeps the saver and the sheet exhaustive and compile-safe.

### 2. Per-block matching, with the deciding block gated by scope

Matching lives in `RulesSearch.kt` next to the existing `matchesSearch`:

```text
P(block) = (setTypes empty        || block.setType        in setTypes)
        && (setDeciders empty     || block.setDecider     in setDeciders)
        && (onGameDeuces empty    || block.onGameDeuce    in onGameDeuces)
        && (tiebreakDeciders empty|| block.tiebreakDecider in tiebreakDeciders)

decidingAllows(none, _)      = true
decidingAllows(SAME, D)      = D == null
decidingAllows(DIFFERENT, D) = D != null

inScope(rule, DIFFERENT) = [rule.setRules, rule.decidingSetRules]
inScope(rule, _)         = [rule.setRules]

rule.matchesFilters(filters) =
       decidingAllows(filters.decidingSetMode, rule.decidingSetRules)
    && (filters.setsQuantityTypes empty || rule.setsQuantityType in filters.setsQuantityTypes)
    && (!filters.onlyFavourites || rule.favourite)
    && inScope(rule, filters.decidingSetMode).any { P(it) }
```

A nullable block attribute is compared with `block.value?.let { it in selected } ?: false`, so a
missing value never matches a selection.

**Alternative rejected — OR per attribute:** applying each attribute independently to both
blocks can combine values from different blocks and show a rule that has no single block matching
the full selection (for example `Tiebreak` from one block and `Advantage` from the other). The
bug would be hard to explain. Per-block keeps every match explainable as "this block satisfies
the filters".

**Alternative rejected — deciding block always in scope:** it would make an Advantage filter
match a rule whose only Advantage is in the deciding set, even when the user did not ask about
the deciding set. The deciding selection is therefore a gate: without it, the deciding block is
invisible to the value chips.

### 3. Multi-select value chips, single-select deciding chips

The set-rule attributes reuse the shared multi-select chip group, matching the Players sheet and
the domain model's `Set` fields. The deciding-set option is a different concern: `Same` and
`Different` are mutually exclusive, and selecting both would mean "no restriction" while still
counting twice in the badge. It uses a single-select variant with tap-to-clear.

### 4. Extract the shared sheet shell and chip group

The Players sheet owns a reusable shell: title, scrollable content, dividers and the
Cancel/Reset/Apply footer. Move that shell and a generic `FilterChipGroup<T>` (title, options,
selected set, label, optional leading icon, toggle) into a shared location, then:

- `PlayerFiltersSheet` keeps its player sections, passing the player attribute icon provider.
- `RuleFiltersSheet` supplies the rule sections; the rule enums have no icons, so the icon
  parameter is nullable and no leading icon is rendered.

The favourite chip stays a standalone section at the bottom of both sheets. This is a mechanical
extraction; player previews and behavior should not change.

**Alternative rejected — copy the player sheet:** it duplicates roughly 150 lines and the footer
semantics, and the two copies would drift on the next sheet change.

### 5. Saver with enum names and a version-tolerant decoder

`RuleFiltersSaver` follows `PlayerFiltersSaver`: each attribute is encoded as enum names joined by
`|`, the deciding mode is encoded by enum name, and favourites is a boolean string. The decoder
drops unknown names and treats an empty slot as "no restriction". A payload written by a future
version therefore degrades to fewer filters instead of crashing.

### 6. ViewModel and empty state

`RulesViewModel` gains `filters: MutableStateFlow<RuleFilters>` and combines repository, query
and filters:

```kotlin
combine(ruleRepository.getAllRules(), searchQuery, filters) { rules, query, filters ->
    RulesUiState(
        query = query,
        filters = filters,
        rules = rules.filter { it.matchesQueryAndFilters(query, filters) },
    )
}
```

`RulesScreen` replaces its `query.isBlank()` branch with `rulesEmptyState(itemCount, query,
filters)`, mirroring `playersEmptyState`. This fixes the case that would otherwise show "no rules
yet" while a filter hides every existing rule.

### 7. MainScreen wiring

`MainScreen` gains `rulesFilters` (with `RuleFiltersSaver`) and `showRulesFilters`. The Rules
`MainSearchTopAppBar` receives `onFilterClick = { showRulesFilters = true }` and
`activeFilterCount = rulesFilters.activeCount`. A `RuleFiltersSheet` is rendered only while the
Rules tab is the top-level route, matching the existing Players sheet guard. The screen's query
state is unchanged.

### 8. Testing

Follow `docs/testing.md`: L1 pure logic and L2 ViewModel tests, no SDK overrides.

- `RuleFiltersTest`: active count and `isActive`.
- `RulesSearchTest` (extend): per-block OR/AND, null values, cross-block exclusion, deciding
  hierarchy (`none`/`same`/`different`), favourites, query AND filters.
- `RuleFiltersSaverTest`: round trip, legacy/short payload, unknown names.
- `RulesEmptyStateTest`: store empty vs query vs filters.
- `RulesViewModelTest`: filtered state, query + filters, favourite/delete still target the
  filtered rule.
- Shared component extraction is covered by existing previews; no layout assertions are added,
  consistent with the project's testing guide.

## Risks / Trade-offs

- **Tiebreak decider data asymmetry** → A `TIEBREAK` set may persist without a `tiebreakDecider`
  because the mapper keys it off `setDecider`. The filter reads stored values, so such rules will
  not match a tiebreak-decider selection. Document it in the filter's tests rather than changing
  the mapper in this change.
- **`Different` + fixed quantity is an impossible combination** → It yields the no-results
  state. This is logically correct and avoids silently clearing the user's selection; the empty
  state explains the outcome.
- **`Same` includes fixed-quantity rules** → They have no separate deciding rules, so they pass
  the `decidingSetRules == null` check. This matches the model's meaning of "no separate deciding
  rules" and keeps the filter simple.
- **Shared component extraction touches Players** → Keep the extraction behavior-preserving and
  review the player previews; the filter model and ViewModel are not touched.
- **Legacy saved payload** → Unknown enum names are dropped, so a rename cannot crash the restore.