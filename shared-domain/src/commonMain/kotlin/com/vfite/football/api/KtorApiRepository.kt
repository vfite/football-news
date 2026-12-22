package com.vfite.football.api

import com.vfite.football.data.models.MatchesData
import com.vfite.football.data.models.MatchesFeed
import com.vfite.football.data.models.NewsItem
import com.vfite.football.domain.FeedResult
import io.ktor.client.plugins.ResponseException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.datetime.LocalDate

/**
 * [ApiRepository] implementation backed by Ktor's [ApiClient]. Replaces the
 * old Retrofit-based `RetrofitApiRepository` + `handleApi` in `:app`.
 */
class KtorApiRepository(
    private val apiClient: ApiClient
) : ApiRepository {

    override suspend fun getNewsFeed(): FeedResult<List<NewsItem>> =
        safeCall { apiClient.getNewsFeed().items.map { it.toNewsItem() } }

    // TODO: matches source not migrated yet; returns an empty day until it is.
    override suspend fun getMatchesFeed(date: LocalDate): FeedResult<MatchesData> =
        FeedResult.Success(MatchesData(MatchesFeed(date = date.toString(), items = emptyList())))

    private suspend fun <T : Any> safeCall(execute: suspend () -> T): FeedResult<T> {
        return try {
            FeedResult.Success(execute())
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnresolvedAddressException) {
            FeedResult.Error(Exception(e.message, e))
        } catch (e: SerializationException) {
            FeedResult.Error(Exception(e.message, e))
        } catch (e: Exception) {
            FeedResult.Error(Exception(e.message, e))
        }
    }
}
