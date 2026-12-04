package com.guimor.tennisumpire.domain.validation

import com.guimor.tennisumpire.domain.validation.ValidationRules.isNotNumberGreaterThanZero
import com.guimor.tennisumpire.domain.validation.ValidationRules.isNumberGreaterThanZero

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationRulesTest {
    @Test
    fun `valid positive numbers are accepted`() {
        listOf(
            "1",
            "2",
            "10",
            "999999",
            "1.5",
            "1,5",
            "10.25",
            "10,25",
            "0.5",
            "0,5",
            "0.0001",
            "0,0001",
        ).forEach { value ->
            assertTrue("Expected '$value' to be a number greater than zero", value.isNumberGreaterThanZero())
            assertFalse(value.isNotNumberGreaterThanZero())
        }
    }

    @Test
    fun `zero is rejected in every representation`() {
        listOf("0", "0.0", "0,0", "0.00", "0,00", "0.000").forEach { value ->
            assertFalse("Expected '$value' to be rejected", value.isNumberGreaterThanZero())
            assertTrue(value.isNotNumberGreaterThanZero())
        }
    }

    @Test
    fun `comma and dot decimals both work`() {
        assertTrue("1,83".isNumberGreaterThanZero())
        assertTrue("1.83".isNumberGreaterThanZero())
        assertTrue("72,5".isNumberGreaterThanZero())
        assertTrue("72.5".isNumberGreaterThanZero())
    }

    @Test
    fun `negative values are rejected`() {
        listOf("-1", "-0.5", "-0,5", "-10.25").forEach { value ->
            assertFalse("Expected '$value' to be rejected", value.isNumberGreaterThanZero())
        }
    }

    @Test
    fun `blank values are rejected`() {
        listOf("", " ", "   ", "\t", "\n").forEach { value ->
            assertFalse("Expected blank value to be rejected", value.isNumberGreaterThanZero())
        }
    }

    @Test
    fun `malformed values are rejected`() {
        listOf(
            "abc",
            "1a",
            "1.2.3",
            "1,2,3",
            ".",
            ",",
            "1.",
            ".5",
            ",5",
            "1,",
            "1 ",
            " 1",
            "00.5",
            "00,5",
            "+1",
            "1e5",
            "NaN",
            "Infinity",
        ).forEach { value ->
            assertFalse("Expected '$value' to be rejected", value.isNumberGreaterThanZero())
        }
    }
}
