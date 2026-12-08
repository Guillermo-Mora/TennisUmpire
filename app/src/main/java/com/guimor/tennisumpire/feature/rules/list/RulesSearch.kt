package com.guimor.tennisumpire.feature.rules.list

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.domain.search.SearchText

/**
 * Rules match against their name.
 */
fun Rule.matchesSearch(query: String): Boolean =
    SearchText.matches(query = query, target = name)
