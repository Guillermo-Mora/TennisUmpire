package com.guimor.tennisumpire.feature.rules.components

/**
 * The secondary actions a rule card can expose in its options menu.
 */
internal enum class RuleCardMenuAction {
    DETAILS,
    EDIT,
    DUPLICATE,
    DELETE,
}

/**
 * Single source of truth for which actions a rule card offers.
 *
 * System rules are never editable or deletable, but they can still be inspected from list cards
 * and duplicated from both card types.
 */
internal fun ruleCardMenuActions(
    isSystem: Boolean,
    includeDetails: Boolean,
): List<RuleCardMenuAction> = buildList {
    if (includeDetails) add(RuleCardMenuAction.DETAILS)
    if (!isSystem) add(RuleCardMenuAction.EDIT)
    add(RuleCardMenuAction.DUPLICATE)
    if (!isSystem) add(RuleCardMenuAction.DELETE)
}
