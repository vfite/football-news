package com.vfite.football.api

import com.prof18.rssparser.model.RawEnclosure
import com.prof18.rssparser.model.RssItem

internal fun rssItem(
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
