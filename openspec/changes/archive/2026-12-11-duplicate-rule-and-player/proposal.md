# Proposal

## Why

Creating a rule or a player that is almost identical to an existing record forces the user to
re-enter every field by hand. That is slow and error-prone, especially for rules, which have many
set-rule fields. A duplicate action turns a multi-step manual copy into a single tap plus a name
edit.

## What Changes

- Add a **Duplicate** action to the three-dot menu of every rule and player entry, in both list
  cards and detail/profile title cards. It sits directly below **Edit** and above the delete
  divider.
- The action opens the existing **create** form (same screen as New rule / New player)
  pre-populated with the source record's values.
- The copied name is the source name plus a localized `(copy)` suffix: Rules use `name`; Players
  use `firstName` only (last name unchanged).
- The copy is always a new record: `favourite` is set to `false`, and the player photo is
  inherited as an independent copy (the source keeps its own file).
- On load, the copied name field receives focus, the keyboard opens, and the whole name is
  selected so the first typed character replaces it.
- The unsaved-changes snapshot is taken after the copy is loaded. Duplicating and navigating back
  without modifying any value does not show the discard dialog; modifying any value does.
- No database schema, entity, or migration changes.

## Capabilities

### New Capabilities

- `record-duplication`: Duplicating an existing rule or player into the prefilled create form,
  including copy-name generation, non-inherited favourite, inherited photo, initial focus and
  selection of the name, and the unsaved-changes baseline.

### Modified Capabilities

None. The existing rule behavior is unchanged; this capability is new.

## Impact

- UI: `CardOptionsMenu`, `RuleListCard`, `PlayerListCard`, `RuleTitleCard`, `PlayerTitleCard`,
  the Rules/Players list and detail screens, and the form screens.
- Navigation: new `DuplicateRule` and `DuplicatePlayer` routes plus their entries.
- Forms: `RuleFormRoot`/`EditOrNewRuleViewModel`, `PlayerFormRoot`/`EditOrNewPlayerViewModel` and
  their UI states, plus `FormTextField` for focus and select-all support.
- Resources: new strings in `values/strings.xml` and `values-es/strings.xml`.
- Data: none; new records are inserted through the existing repositories.
- Tests: form ViewModel tests, rule details and player profile ViewModel tests.
