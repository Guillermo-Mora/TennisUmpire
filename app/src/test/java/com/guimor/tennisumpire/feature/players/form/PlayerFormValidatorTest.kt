package com.guimor.tennisumpire.feature.players.form

import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.ui.form.FormFieldData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerFormValidatorTest {
    @Test
    fun `first name is required`() {
        val result = PlayerFormValidator.validateFirstName(FormFieldData(value = ""))

        assertEquals(ValidationError.IS_REQUIRED, result?.error)
    }

    @Test
    fun `first name rejects whitespace as blank`() {
        val result = PlayerFormValidator.validateFirstName(FormFieldData(value = "   "))

        assertEquals(ValidationError.IS_BLANK, result?.error)
    }

    @Test
    fun `first name accepts a real value`() {
        assertNull(PlayerFormValidator.validateFirstName(FormFieldData(value = "Ana")))
    }

    @Test
    fun `last name is required`() {
        val result = PlayerFormValidator.validateLastName(FormFieldData(value = ""))

        assertEquals(ValidationError.IS_REQUIRED, result?.error)
    }

    @Test
    fun `last name rejects whitespace as blank`() {
        val result = PlayerFormValidator.validateLastName(FormFieldData(value = "  "))

        assertEquals(ValidationError.IS_BLANK, result?.error)
    }

    @Test
    fun `last name accepts a real value`() {
        assertNull(PlayerFormValidator.validateLastName(FormFieldData(value = "García")))
    }

    @Test
    fun `height is optional and accepts the empty value`() {
        assertNull(PlayerFormValidator.validateHeight(FormFieldData(value = "")))
    }

    @Test
    fun `height accepts positive numbers with comma or dot`() {
        assertNull(PlayerFormValidator.validateHeight(FormFieldData(value = "183")))
        assertNull(PlayerFormValidator.validateHeight(FormFieldData(value = "1,83")))
        assertNull(PlayerFormValidator.validateHeight(FormFieldData(value = "1.83")))
    }

    @Test
    fun `height rejects invalid numbers`() {
        listOf("0", "-1", "abc", " ", "1.2.3").forEach { value ->
            val result = PlayerFormValidator.validateHeight(FormFieldData(value = value))
            assertEquals("Expected '$value' to be invalid", ValidationError.INVALID_NUMBER, result?.error)
        }
    }

    @Test
    fun `weight is optional and accepts the empty value`() {
        assertNull(PlayerFormValidator.validateWeight(FormFieldData(value = "")))
    }

    @Test
    fun `weight accepts positive numbers with comma or dot`() {
        assertNull(PlayerFormValidator.validateWeight(FormFieldData(value = "72")))
        assertNull(PlayerFormValidator.validateWeight(FormFieldData(value = "72,5")))
        assertNull(PlayerFormValidator.validateWeight(FormFieldData(value = "72.5")))
    }

    @Test
    fun `weight rejects invalid numbers`() {
        listOf("0", "-1", "abc", " ", "1,2,3").forEach { value ->
            val result = PlayerFormValidator.validateWeight(FormFieldData(value = value))
            assertEquals("Expected '$value' to be invalid", ValidationError.INVALID_NUMBER, result?.error)
        }
    }
}
