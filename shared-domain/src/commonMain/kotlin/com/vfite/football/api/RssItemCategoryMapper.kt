package com.vfite.football.api

import com.vfite.football.data.models.NewsCategory

internal fun parseNewsCategory(link: String): NewsCategory? {
    if (!link.startsWith(NEWS_LINK_PREFIX)) return null
    val segment = link.removePrefix(NEWS_LINK_PREFIX).substringBefore('/')
    return CATEGORY_BY_SEGMENT[segment] ?: NewsCategory.OTHER
}

private const val NEWS_LINK_PREFIX = "https://football.ua/"

private val CATEGORY_BY_SEGMENT = mapOf(
    "ukraine" to NewsCategory.UKRAINE,
    "england" to NewsCategory.ENGLAND,
    "spain" to NewsCategory.SPAIN,
    "italy" to NewsCategory.ITALY,
    "germany" to NewsCategory.GERMANY,
    "france" to NewsCategory.FRANCE,
    "netherlands" to NewsCategory.NETHERLANDS,
    "portugal" to NewsCategory.PORTUGAL,
    "poland" to NewsCategory.POLAND,
    "turkey" to NewsCategory.TURKEY,
    "champions" to NewsCategory.CHAMPIONS
)
