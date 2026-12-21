package com.vfite.football.api

import com.vfite.football.data.models.NewsCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RssItemCategoryMapperTest {

    @Test
    fun mapsEveryDefinedSegment() {
        val expected = mapOf(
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

        expected.forEach { (segment, category) ->
            assertEquals(category, parseNewsCategory("https://football.ua/$segment/593843-napoli.html"), segment)
        }
    }

    @Test
    fun countriesElseIsOther() {
        assertEquals(NewsCategory.OTHER, parseNewsCategory("https://football.ua/countrieselse/123-a.html"))
    }

    @Test
    fun unknownSegmentIsOther() {
        assertEquals(NewsCategory.OTHER, parseNewsCategory("https://football.ua/world/123-a.html"))
    }

    @Test
    fun linkWithoutSegmentIsOther() {
        assertEquals(NewsCategory.OTHER, parseNewsCategory("https://football.ua/"))
    }

    @Test
    fun emptyLinkHasNoCategory() {
        assertNull(parseNewsCategory(""))
    }

    @Test
    fun linkWithoutDomainHasNoCategory() {
        assertNull(parseNewsCategory("/italy/593843-napoli.html"))
        assertNull(parseNewsCategory("https://football.ua"))
        assertNull(parseNewsCategory("https://example.com/italy/593843-napoli.html"))
    }

    @Test
    fun mappingKeepsLinkUntouched() {
        val link = "https://football.ua/england/593843-arsenal.html?utm_source=rss"

        val news = rssItem(link = link).toNewsItem()

        assertEquals(link, news.link)
        assertEquals(NewsCategory.ENGLAND, news.category)
    }

    @Test
    fun categoryIsTakenFromGuidWhenLinkIsMissing() {
        assertEquals(NewsCategory.GERMANY, rssItem(guid = "https://football.ua/germany/593843-bayern.html").toNewsItem().category)
    }
}
