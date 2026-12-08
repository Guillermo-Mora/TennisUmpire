package com.guimor.tennisumpire.domain.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTextTest {
    @Test
    fun `case does not matter`() {
        assertTrue(SearchText.matches(query = "nina", target = "Nina"))
    }

    @Test
    fun `accents in the query are ignored`() {
        assertTrue(SearchText.matches(query = "josé", target = "Jose"))
    }

    @Test
    fun `accents in the value are ignored`() {
        assertTrue(SearchText.matches(query = "jose", target = "José"))
    }

    @Test
    fun `multiple tokens must all match`() {
        assertTrue(SearchText.matches(query = "nina lar", target = "Nina Larsson"))
        assertFalse(SearchText.matches(query = "nina lar", target = "Nina Ruiz"))
    }

    @Test
    fun `blank and whitespace queries match everything`() {
        assertTrue(SearchText.matches(query = "", target = "Nina Larsson"))
        assertTrue(SearchText.matches(query = "   ", target = "Nina Larsson"))
    }

    @Test
    fun `normalization trims and lowercases text without combining marks`() {
        assertEquals("plain text", SearchText.normalize("  Plain Text  "))
    }

    @Test
    fun `characters NFD leaves untouched are not folded`() {
        assertFalse(SearchText.matches(query = "o", target = "ø"))
    }
}
