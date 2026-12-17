# Proposal

## Why

The rules seeded on a fresh install are the ones the app itself ships, but the UI treats them
exactly like user-created rules: they can be edited and deleted, and deleting one is permanent
because seeding never runs again. The user cannot tell which rules come from the app and which
were created locally. Marking the seeded rules as system rules makes that distinction visible and
prevents accidental loss of the built-in rule set.

## What Changes

- Add `isSystem: Boolean = false` to the `Rule` entity. The value is persisted, not derived.
- Mark every rule in `DefaultRules.all` as a system rule.
- System rules show a lock icon in front of the rule name, in both the rule list card and the
  rule title card (details screen). The icon is decorative guidance, not an action.
- System rules cannot be edited or deleted: their options menu omits Edit and Delete. Details and
  Duplicate remain available for them.
- Duplicating a system rule produces a normal, non-system rule, because the create/edit form never
  writes `isSystem = true`.
- **BREAKING (development environment only)**: no Room migration is written. `AppDatabase` moves
  from version 3 to 4 and existing installs must be uninstalled and reinstalled so the defaults
  are seeded again with the new flag. This follows the project's current migration policy.
- Replace the hardcoded `CardOptionsMenu` API (`CardMenuDetails` + one callback per action) with a
  data-driven list of menu items, so each caller declares its own menu and the design-system
  component no longer knows about rules, players, edit, duplicate, or delete.
- Menus are built as a flat list with explicit dividers. The component groups items into sections
  around dividers so Material 3 item shapes stay correct. Destructive confirmation is part of the
  delete action, not of the menu component's callbacks.
- New user-facing strings for the lock icon content description in English and Spanish.

## Capabilities

### New Capabilities

- `system-rules`: what makes a rule a system rule, how it is marked visually, which operations it
  allows, and the guarantee that user-created, edited, and duplicated rules are never system rules.
- `card-action-menus`: the data-driven options menu shared by player and rule cards, including how
  callers declare their actions and which actions each card type exposes.

### Modified Capabilities

<!-- None: the project has no main specs yet; both capabilities above are introduced as deltas. -->

## Impact

- Data: `Rule` entity, `DefaultRules`, Room schema generated at version 4 (`4.json`), installs must
  be reinstalled.
- Domain/UI: `CardOptionsMenu`, `CardMenuDetails` removal, the four card components
  (`RuleListCard`, `RuleTitleCard`, `PlayerListCard`, `PlayerTitleCard`), `RulesScreen`,
  `RuleDetailsScreen`.
- Forms: `EditOrNewRuleViewModel.buildRule()` always writes `isSystem = false`.
- Resources: `values/strings.xml`, `values-es/strings.xml`.
- Tests: `DefaultRulesTest`, `EditOrNewRuleViewModelTest`, `RuleBuilder`, and new card/preview or
  UI-state tests where the menu contents are observable.
