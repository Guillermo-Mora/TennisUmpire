package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.testing.builders.RuleBuilder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesSearchTest {
    private fun rule(name: String) = RuleBuilder().withName(name).build()

    @Test
    fun `query matches the rule name by token`() {
        assertTrue(rule("Tiebreak rule").matchesSearch("tie break"))
    }

    @Test
    fun `rule name matching ignores case and accents`() {
        assertTrue(rule("José rule").matchesSearch("JOSE"))
    }

    @Test
    fun `non matching query is excluded`() {
        assertFalse(rule("Tiebreak rule").matchesSearch("advantage"))
    }
}
