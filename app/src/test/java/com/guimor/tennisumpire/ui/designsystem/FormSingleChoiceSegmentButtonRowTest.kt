package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormSingleChoiceSegmentedButtonRowTest {
    @Test
    fun `required hint is shown when there is no error`() {
        assertEquals(
            "* Required",
            singleChoiceSupportingText(
                required = true,
                requiredText = "* Required",
                errorText = null,
            ),
        )
    }

    @Test
    fun `validation error takes precedence over the required hint`() {
        assertEquals(
            "This field is required",
            singleChoiceSupportingText(
                required = true,
                requiredText = "* Required",
                errorText = "This field is required",
            ),
        )
    }

    @Test
    fun `optional field without an error has no supporting text`() {
        assertNull(
            singleChoiceSupportingText(
                required = false,
                requiredText = "* Required",
                errorText = null,
            ),
        )
    }
}
