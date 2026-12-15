package com.vfite.football.api

import com.prof18.rssparser.RssParser
import com.prof18.rssparser.model.RssChannel
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

/**
 * Thin wrapper around the Ktor [HttpClient] for the football data sources.
 * Throws on network/HTTP/parsing errors; callers are expected to translate failures
 * into [com.vfite.football.domain.FeedResult] (see [KtorApiRepository]).
 */
class ApiClient(
    private val httpClient: HttpClient,
    private val rssParser: RssParser
) {

    /** Fetches the news RSS with our own Ktor client and parses it; throws `RssParsingException` on malformed XML. */
    suspend fun getNewsFeed(): RssChannel =
        rssParser.parse(httpClient.get(NEWS_RSS_URL).bodyAsText())

    companion object {
        const val NEWS_RSS_URL = "https://football.ua/rss2.ashx"
    }
}
