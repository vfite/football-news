package com.vfite.football.data

import com.vfite.football.api.ApiRepository
import com.vfite.football.data.models.MatchItem
import com.vfite.football.data.models.MatchesData
import com.vfite.football.data.models.MatchesFeed
import com.vfite.football.data.models.NewsCategory
import com.vfite.football.data.models.NewsItem
import com.vfite.football.domain.FeedResult
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

class FakeApiRepository : ApiRepository {
    var newsResult: FeedResult<List<NewsItem>> = FeedResult.Error(Exception("not set"))
    var matchesResult: FeedResult<MatchesData> = FeedResult.Error(Exception("not set"))
    val requestedMatchDates = mutableListOf<LocalDate>()

    override suspend fun getNewsFeed(): FeedResult<List<NewsItem>> = newsResult

    override suspend fun getMatchesFeed(date: LocalDate): FeedResult<MatchesData> {
        requestedMatchDates += date
        return matchesResult
    }
}

class FakeClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

fun newsItem(id: Int) = NewsItem(
    id = id.toLong(),
    title = "News $id",
    description = "",
    link = "https://football.ua/x/$id-a.html",
    imageUrl = "https://images.football.ua/$id.jpg",
    pubDate = Instant.fromEpochSeconds(id.toLong()),
    category = NewsCategory.OTHER
)

fun matchItem(gameId: Int) = MatchItem(gameId = gameId, team1Score = "-", team2Score = "-", time = "20:00")

fun matchesData(vararg items: MatchItem) = MatchesData(MatchesFeed(items = items.toList()))
