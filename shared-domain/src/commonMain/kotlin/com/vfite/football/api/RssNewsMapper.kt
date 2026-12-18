package com.vfite.football.api

import com.prof18.rssparser.model.RssItem
import com.vfite.football.data.models.NewsItem
import kotlinx.datetime.Instant
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char

internal fun RssItem.toNewsItem(): NewsItem {
    val link = (link ?: guid).orEmpty()
    return NewsItem(
        id = parseNewsId(link),
        title = title.orEmpty(),
        description = description.orEmpty(),
        link = link,
        imageUrl = (image ?: rawEnclosure?.url).orEmpty(),
        pubDate = pubDate?.let(::parseRssPubDate),
        category = parseNewsCategory(link)
    )
}

internal fun parseNewsId(link: String): Long? {
    val lastSegment = link.substringBefore('?').substringBefore('#').trimEnd('/').substringAfterLast('/')
    return NEWS_ID_REGEX.find(lastSegment)?.groupValues?.get(1)?.toLongOrNull()
}

private val NEWS_ID_REGEX = Regex("""^(\d+)[-.]""")

internal fun parseRssPubDate(raw: String): Instant? =
    runCatching { RSS_UA_DATE_FORMAT.parse(raw.trim()).toInstantUsingOffset() }.getOrNull()

private val UA_MONTHS = MonthNames(
    listOf("Січ", "Лют", "Бер", "Кві", "Тра", "Чер", "Лип", "Сер", "Вер", "Жов", "Лис", "Гру")
)
private val UA_DAYS = DayOfWeekNames(listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд"))

private val RSS_UA_DATE_FORMAT = DateTimeComponents.Format {
    dayOfWeek(UA_DAYS); chars(", ")
    dayOfMonth(); char(' '); monthName(UA_MONTHS); char(' '); year(); char(' ')
    hour(); char(':'); minute(); char(':'); second(); char(' ')
    offset(UtcOffset.Formats.FOUR_DIGITS)
}
