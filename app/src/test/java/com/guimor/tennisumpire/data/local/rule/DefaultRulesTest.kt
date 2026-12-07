package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultRulesTest {
    @Test
    fun `every default has a non-blank unique name`() {
        DefaultRules.all.forEach { rule ->
            assertTrue("blank default name: '$rule'", rule.name.isNotBlank())
        }

        val names = DefaultRules.all.map { it.name }

        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `best of defaults use an even set quantity of at least two`() {
        DefaultRules.all
            .filter { it.setsQuantityType == RuleSetsQuantityType.BEST_OF }
            .forEach { rule ->
                assertTrue("'${rule.name}' best-of count is below two", rule.setsQuantity >= 2)
                assertEquals("'${rule.name}' best-of count is odd", 0, rule.setsQuantity % 2)
            }
    }

    @Test
    fun `fixed quantity defaults carry no deciding set`() {
        DefaultRules.all
            .filter { it.setsQuantityType == RuleSetsQuantityType.FIXED_QUANTITY }
            .forEach { rule ->
                assertNull("'${rule.name}' declares a deciding set", rule.decidingSetRules)
            }
    }

    @Test
    fun `defaults leave the uid to Room`() {
        DefaultRules.all.forEach { rule ->
            assertEquals("'${rule.name}' must not pin a uid", 0, rule.uid)
        }
    }
}
