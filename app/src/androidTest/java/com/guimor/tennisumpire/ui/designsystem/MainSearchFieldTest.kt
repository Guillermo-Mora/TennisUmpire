package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.AnnotatedString
import androidx.test.platform.app.InstrumentationRegistry
import com.guimor.tennisumpire.R
import org.junit.Rule
import org.junit.Test

class MainSearchFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clearDescription =
        InstrumentationRegistry.getInstrumentation()
            .targetContext
            .getString(R.string.content_description_clear_search)

    @Test
    fun clearEmptiesTheQueryAndKeepsTheFieldFocused() {
        composeRule.setContent {
            var query by remember { mutableStateOf("Nina") }
            MainSearchField(query = query, onQueryChange = { query = it })
        }

        composeRule.onNodeWithContentDescription(clearDescription).performClick()
        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
            .assertIsFocused()
    }

    @Test
    fun clearActionIsAbsentWhenTheQueryIsEmpty() {
        composeRule.setContent {
            MainSearchField(query = "", onQueryChange = {})
        }

        composeRule.onNodeWithContentDescription(clearDescription).assertDoesNotExist()
    }
}
