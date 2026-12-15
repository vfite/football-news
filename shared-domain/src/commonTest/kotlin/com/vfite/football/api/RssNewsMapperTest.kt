package com.vfite.football.api

import com.prof18.rssparser.model.RawEnclosure
import com.prof18.rssparser.model.RssItem
import com.vfite.football.data.db.toEntity
import com.vfite.football.data.db.toModel
import com.vfite.football.data.models.NewsItem
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RssNewsMapperTest {

    @Test
    fun parsesUkrainianPubDateWithOffset() {
        assertEquals(
            Instant.parse("2026-12-14T22:51:14Z"),
            parseRssPubDate("Вт, 15 Гру 2026 00:51:14 +0200")
        )
    }

    @Test
    fun parsesSummerOffsetToTheSameTimeline() {
        assertEquals(
            Instant.parse("2026-07-14T21:00:00Z"),
            parseRssPubDate("Ср, 15 Лип 2026 00:00:00 +0300")
        )
    }

    @Test
    fun pubDateWithWrongWeekdayIsNull() {
        assertNull(parseRssPubDate("Пн, 15 Гру 2026 00:51:14 +0200"))
    }

    @Test
    fun pubDateWithUnknownMonthIsNull() {
        assertNull(parseRssPubDate("Вт, 15 Dec 2026 00:51:14 +0200"))
    }

    @Test
    fun garbagePubDateIsNull() {
        assertNull(parseRssPubDate("yesterday"))
    }

    @Test
    fun mapsAllFields() {
        val item = rssItem(
            title = "Title",
            description = "Text",
            link = "https://football.ua/italy/593843-napoli-ta-komo.html",
            image = "https://images.football.ua/a.jpg",
            pubDate = "Вт, 15 Гру 2026 00:51:14 +0200"
        )

        assertEquals(
            NewsItem(
                id = 593843,
                title = "Title",
                description = "Text",
                link = "https://football.ua/italy/593843-napoli-ta-komo.html",
                imageUrl = "https://images.football.ua/a.jpg",
                pubDate = Instant.parse("2026-12-14T22:51:14Z")
            ),
            item.toNewsItem()
        )
    }

    @Test
    fun parsesIdFromArticleLink() {
        assertEquals(593843L, parseNewsId("https://football.ua/italy/593843-napoli-ta-komo-pretendujut-na-zirkze.html"))
    }

    @Test
    fun parsesIdWithQueryOrWithoutSlug() {
        assertEquals(593843L, parseNewsId("https://football.ua/italy/593843-napoli.html?utm_source=rss"))
        assertEquals(593843L, parseNewsId("https://football.ua/italy/593843.html"))
    }

    @Test
    fun idIsNullWhenLinkHasNone() {
        assertNull(parseNewsId(""))
        assertNull(parseNewsId("https://football.ua"))
        assertNull(parseNewsId("https://football.ua/italy/napoli-2026.html"))
    }

    @Test
    fun idIsTakenFromGuidWhenLinkIsMissing() {
        assertEquals(593843L, rssItem(guid = "https://football.ua/italy/593843-napoli.html").toNewsItem().id)
    }

    @Test
    fun imageFallsBackToEnclosureUrl() {
        val item = rssItem(rawEnclosure = RawEnclosure(url = "https://images.football.ua/e.jpg", length = null, type = "image/jpeg"))

        assertEquals("https://images.football.ua/e.jpg", item.toNewsItem().imageUrl)
    }

    @Test
    fun linkFallsBackToGuid() {
        assertEquals("https://football.ua/g.html", rssItem(guid = "https://football.ua/g.html").toNewsItem().link)
    }

    @Test
    fun itemWithMissingFieldsIsKeptWithEmptyValues() {
        assertEquals(
            NewsItem(id = null, title = "", description = "", link = "", imageUrl = "", pubDate = null),
            rssItem().toNewsItem()
        )
    }

    @Test
    fun unparseableDateKeepsOtherFields() {
        val news = rssItem(title = "Title", link = "https://football.ua/a.html", pubDate = "not a date").toNewsItem()

        assertEquals("Title", news.title)
        assertEquals("https://football.ua/a.html", news.link)
        assertNull(news.pubDate)
    }

    @Test
    fun roomRoundTripKeepsNullIdAndPubDate() {
        val news = NewsItem(id = null, title = "T", description = "", link = "", imageUrl = "", pubDate = null)

        assertEquals(news, news.toEntity(position = 0).toModel())
    }

    @Test
    fun roomRoundTripKeepsPubDate() {
        val news = NewsItem(id = 593843, title = "T", description = "", link = "", imageUrl = "", pubDate = Instant.parse("2026-12-14T22:51:14Z"))

        assertEquals(news, news.toEntity(position = 0).toModel())
    }

    private fun rssItem(
        guid: String? = null,
        title: String? = null,
        link: String? = null,
        pubDate: String? = null,
        description: String? = null,
        image: String? = null,
        rawEnclosure: RawEnclosure? = null
    ) = RssItem(
        guid = guid,
        title = title,
        author = null,
        link = link,
        pubDate = pubDate,
        description = description,
        content = null,
        image = image,
        audio = null,
        video = null,
        sourceName = null,
        sourceUrl = null,
        categories = emptyList(),
        itunesItemData = null,
        commentsUrl = null,
        youtubeItemData = null,
        rawEnclosure = rawEnclosure
    )
}
