package com.guimor.tennisumpire.feature.rules.components

import org.junit.Assert.assertEquals
import org.junit.Test

class RuleCardMenuPolicyTest {
    @Test
    fun `regular rule list card offers details edit duplicate and delete`() {
        assertEquals(
            listOf(
                RuleCardMenuAction.DETAILS,
                RuleCardMenuAction.EDIT,
                RuleCardMenuAction.DUPLICATE,
                RuleCardMenuAction.DELETE,
            ),
            ruleCardMenuActions(isSystem = false, includeDetails = true)
        )
    }

    @Test
    fun `regular rule title card offers edit duplicate and delete`() {
        assertEquals(
            listOf(
                RuleCardMenuAction.EDIT,
                RuleCardMenuAction.DUPLICATE,
                RuleCardMenuAction.DELETE,
            ),
            ruleCardMenuActions(isSystem = false, includeDetails = false)
        )
    }

    @Test
    fun `system rule list card offers only details and duplicate`() {
        assertEquals(
            listOf(
                RuleCardMenuAction.DETAILS,
                RuleCardMenuAction.DUPLICATE,
            ),
            ruleCardMenuActions(isSystem = true, includeDetails = true)
        )
    }

    @Test
    fun `system rule title card offers only duplicate`() {
        assertEquals(
            listOf(RuleCardMenuAction.DUPLICATE),
            ruleCardMenuActions(isSystem = true, includeDetails = false)
        )
    }
}
