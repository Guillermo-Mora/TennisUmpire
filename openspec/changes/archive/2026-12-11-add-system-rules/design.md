# Design

## Context

See `proposal.md` for the motivation and `specs/system-rules` plus `specs/card-action-menus` for
the required behavior. The current code shapes the approach:

- `Rule` is a Room entity with `@ColumnInfo` fields; `DefaultRules.all` is the only place the
  shipped rules are declared, and `DefaultRulesInitializer` inserts it once behind a DataStore
  flag.
- The rule form builds a `Rule` in `EditOrNewRuleViewModel.buildRule()`, which starts from the
  form state and never receives database-only fields.
- `CardOptionsMenu` is shared by four cards and hardcodes its action count and item indices.
  `CardMenuDetails` carries the details/profile entry, and delete confirmation lives inside the
  menu component.
- `AppDatabase` is at version 3, only `MIGRATION_1_2` is registered, and `app/roomSchemas` holds
  `1.json`, `2.json`, and `3.json`.
- JVM tests are the only gate. There are no Compose UI tests, so UI composables cannot be the
  test seam for menu contents.

## Goals / Non-Goals

**Goals:**

- Persist the system marker with the rule and seed it on every default.
- Keep the "system rules are not editable or deletable" policy in the rules feature, not in the
  shared design system.
- Make the shared options menu data-driven so each card declares its own actions.
- Keep the delete confirmation and the destructive styling intact.
- Provide a pure, JVM-testable seam for which actions a rule card exposes.

**Non-Goals:**

- No Room migration and no backfill of existing installs; reinstalling is accepted.
- No hide/unhide or visibility filters; the earlier exploration of a hidden state is dropped.
- No repository-level enforcement of "system rules cannot be edited or deleted". The rule form
  and the rules cards are the only paths that can edit or delete a rule.
- No new Compose UI test infrastructure.

## Decisions

### Store `isSystem` on the entity

Add `@ColumnInfo(defaultValue = "0") val isSystem: Boolean = false` to `Rule`. It is a persisted
column, not derived from a name list, so renaming or duplicating cannot change the classification.
`defaultValue = "0"` is only future-proofing for a possible `ALTER TABLE`; it does not affect
fresh installs, because Room always writes every column on insert.

Alternative considered: keep system status derived from a fixed name set. Rejected because it is
fragile against renames and would silently classify user rules with a default name as system.

### Seed the flag with the defaults and always clear it in the form

Every entry in `DefaultRules.all` gets `isSystem = true`. `buildRule()` in
`EditOrNewRuleViewModel` builds a `Rule` without copying the flag, so its Kotlin default `false`
applies on create, edit, and duplicate. This is explicit in code with a comment and covered by
tests.

Alternative considered: preserve `isSystem` when editing a system rule. Rejected because the UI
never allows editing one, and preserving it would require loading the flag into form state and
special-casing the edit path for no observable behavior.

### Bump `AppDatabase` to version 4 with no migration

The change adds a column, so Room's identity hash changes. Keeping version 3 would crash existing
installs anyway. Bumping to 4 keeps the exported schema honest (`4.json` is added; `3.json` is
untouched) and makes the required reinstall explicit. No `MIGRATION_3_4` is registered.

Alternative considered: write `MIGRATION_3_4` with `ALTER TABLE` plus a name-based backfill of
the eight defaults. Rejected for this environment: the project already skipped the 2→3 migration,
there are no production users to protect, and a name-based backfill could wrongly mark a
user-created rule as system.

### Replace `CardMenuDetails` with a caller-declared item list

```kotlin
sealed interface CardMenuItem {
    data class Action(
        @StringRes val text: Int,
        val icon: ImageVector,
        val onClick: () -> Unit,
        val isDestructive: Boolean = false,
        val confirmation: CardMenuConfirmation? = null,
    ) : CardMenuItem

    data object Divider : CardMenuItem
}

data class CardMenuConfirmation(
    @StringRes val title: Int,
    @StringRes val body: Int,
    @StringRes val confirmText: Int,
    val titleArgs: List<Any> = emptyList(),
)

@Composable
fun CardOptionsMenu(
    items: List<CardMenuItem>,
    modifier: Modifier = Modifier,
    button: @Composable (onOpenMenu: () -> Unit) -> Unit,
)
```

- Callers use `buildList` to add the actions that apply, so a single `if (!rule.isSystem)` removes
  edit and delete and the same component serves players and rules.
- `Divider` is an item in the flat list. Inside the component, the list is split into sections at
  dividers; each section is a `DropdownMenuGroup` shaped with `MenuDefaults.groupShape`, and each
  action is shaped with `MenuDefaults.itemShape(index, section.size)`.
- If `items` is empty, the component composes nothing, so a title card can simply ask
  `items.isNotEmpty()` instead of combining three null checks.
- Confirmation lives on the action because it is a property of the action, not of the menu. This
  removes `registryName` and the per-action callback plumbing from the component and keeps the
  delete dialog where it is.
- The pending confirmation is held in `remember`, not `rememberSaveable`, because lambdas are not
  saveable. A process death closes the dialog, which is acceptable for a confirmation.
- The destructive colors currently applied to Delete are driven by `isDestructive`, so an action
  group continues to render Delete in the error color and everything else in the default color.

Alternatives considered:

- `vararg CardMenuItem`: rejected because conditionally building the list is awkward.
- `List<List<Action>>` with implicit dividers: rejected because it forces nested list building at
  every call site; the flat list plus `buildList` is simpler.
- Passing an `onClick` straight to the component and moving the confirmation to each caller:
  rejected because it would duplicate the dialog in four cards.

### Extract the rule menu policy into a pure function

To keep menu policy testable on the JVM without Compose UI tests, add a small policy that returns
which rule actions apply:

```kotlin
internal enum class RuleCardMenuAction { DETAILS, EDIT, DUPLICATE, DELETE }

internal fun ruleCardMenuActions(
    isSystem: Boolean,
    includeDetails: Boolean,
): List<RuleCardMenuAction>
```

`RuleListCard` calls it with `includeDetails = true`; `RuleTitleCard` with `false`. The card maps
the result to `CardMenuItem`s, adding the divider before `DELETE`. A JVM test asserts the four
combinations (regular/system × list/title), which is exactly what the spec requires, while the
composable stays a thin renderer.

### Lock icon placement

The lock is the first child of the name row in both cards: `Modifier.size(16.dp)`, tint
`MaterialTheme.colorScheme.onSurfaceVariant`, and a localized `contentDescription`. It is only
composed for system rules, so regular rules keep their current alignment instead of reserving
empty space. The name rows already use `Arrangement.spacedBy(8.dp)`, and the lock sits at the
opposite end from the favourite and options controls, so it cannot be mistaken for an action and
is never clipped by the name ellipsis.

## Risks / Trade-offs

- **Existing installs crash until reinstalled** → Accepted for the current development stage.
  Documented in the proposal; the version bump makes it deterministic instead of a silent schema
  hash failure.
- **Menu item shapes can be wrong if indices ignore groups** → The component computes section
  sizes after splitting, and the divider is never rendered inside a section. Items within a group
  get the rounded first/last shape.
- **The system title card menu has a single action** → Accepted for consistency. Keeping the menu
  leaves room for future system-rule actions and avoids a one-off direct copy button.
- **Policy and rendering can drift** → The extracted pure function is the single source for which
  actions exist; the composable only maps actions to labels and icons.
- **The form could regress to copying `isSystem`** → A test asserts that creating, editing, and
  duplicating store `isSystem = false`.
- **Unused generated icons** → `visibility.kt` and `visibility_off.kt` are not needed by this
  change. They are left untouched rather than deleted, in case the visibility filter returns
  later.

## Migration Plan

1. Add the column and bump the database to version 4; KSP writes `4.json`.
2. Uninstall the app from the development device and install the new build so the defaults are
   seeded with `isSystem = true`.
3. No rollback path is needed: going back to an older build also requires uninstalling, because
   the database version differs.

## Open Questions

None. The scope, the no-migration policy, the menu API, and the lock placement were decided
before writing this design.
