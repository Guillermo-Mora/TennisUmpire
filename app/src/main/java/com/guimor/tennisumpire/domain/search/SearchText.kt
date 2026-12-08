package com.guimor.tennisumpire.domain.search

import java.text.Normalizer

/**
 * Shared normalization and matching for list search.
 *
 * Both the query and the target are normalized with Unicode NFD, combining marks are removed
 * and the result is lowercased, so matching ignores case and accents. A value matches when
 * every whitespace-separated token of the query occurs in it; a blank query matches everything.
 */
object SearchText {
    private val combiningMarks = Regex("\\p{Mn}+")
    private val whitespace = Regex("\\s+")

    fun normalize(value: String): String =
        Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
            .replace(combiningMarks, "")
            .lowercase()

    fun matches(query: String, target: String): Boolean {
        val tokens = normalize(query)
            .split(whitespace)
            .filter { token -> token.isNotEmpty() }
        if (tokens.isEmpty()) return true
        val normalizedTarget = normalize(target)
        return tokens.all { token -> normalizedTarget.contains(token) }
    }
}
