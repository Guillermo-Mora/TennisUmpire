package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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
    fun `best of defaults use an odd set quantity of at least one`() {
        DefaultRules.all
            .filter { it.setsQuantityType == RuleSetsQuantityType.BEST_OF }
            .forEach { rule ->
                assertTrue("'${rule.name}' best-of count is below one", rule.setsQuantity >= 1)
                assertNotEquals("'${rule.name}' best-of count is even", 0, rule.setsQuantity % 2)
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
    fun `every default is a system rule`() {
        DefaultRules.all.forEach { rule ->
            assertTrue("'${rule.name}' must be a system rule", rule.isSystem)
        }
    }

    @Test
    fun `defaults leave the uid to Room`() {
        DefaultRules.all.forEach { rule ->
            assertEquals("'${rule.name}' must not pin a uid", 0, rule.uid)
        }
    }

    @Test
    fun `every default uses traditional timing`() {
        DefaultRules.all.forEach { rule ->
            val label = "'${rule.name}'"
            assertTrue("$label side changes must be enabled", rule.sideChangesEnabled)
            assertTrue("$label point interval must be enabled", rule.timingRules.pointIntervalEnabled)
            assertEquals("$label point interval", 25, rule.timingRules.pointIntervalSeconds)
            assertTrue("$label changeover must be enabled", rule.timingRules.changeoverEnabled)
            assertEquals("$label changeover", 90, rule.timingRules.changeoverSeconds)
            assertTrue("$label set break must be enabled", rule.timingRules.setBreakEnabled)
            assertEquals("$label set break", 120, rule.timingRules.setBreakSeconds)
        }
    }

    @Test
    fun `tiebreak starts on is declared only where it applies`() {
        DefaultRules.all.forEach { rule ->
            listOfNotNull(rule.setRules, rule.decidingSetRules).forEach { setRules ->
                val label = "'${rule.name}' ${setRules.setType}/${setRules.setDecider}"
                if (setRules.setType == RuleSetType.GAMES &&
                    setRules.setDecider == RuleSetDecider.TIEBREAK
                ) {
                    assertEquals(label, setRules.gamesPerSet, setRules.tiebreakStartsOn)
                } else {
                    assertNull(label, setRules.tiebreakStartsOn)
                }
            }
        }
    }
}
