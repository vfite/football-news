package com.vfite.football.di

import com.prof18.rssparser.RssParser
import com.vfite.football.api.ApiClient
import com.vfite.football.api.ApiRepository
import com.vfite.football.api.KtorApiRepository
import com.vfite.football.api.createHttpClientEngine
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

private const val REQUEST_TIMEOUT_MILLIS = 20_000L

val apiModule: Module = module {

    single<HttpClient> {
        HttpClient(createHttpClientEngine()) {
            expectSuccess = true
            install(HttpTimeout) {
                requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    single<RssParser> {
        RssParser()
    }

    single<ApiClient> {
        ApiClient(httpClient = get(), rssParser = get())
    }

    single<ApiRepository> {
        KtorApiRepository(apiClient = get())
    }
}
