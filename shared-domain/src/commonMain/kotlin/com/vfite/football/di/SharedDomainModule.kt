package com.vfite.football.di

import com.vfite.football.data.DefaultMatchesRepository
import com.vfite.football.data.DefaultNewsRepository
import com.vfite.football.data.MatchesRepository
import com.vfite.football.data.NewsRepository
import com.vfite.football.domain.RefreshDataUseCase
import org.koin.dsl.module

val sharedDomainModule = module {

    single<NewsRepository> {
        DefaultNewsRepository(
            apiRepository = get(),
            newsDataSource = get()
        )
    }

    single<MatchesRepository> {
        DefaultMatchesRepository(
            apiRepository = get(),
            matchesDataSource = get()
        )
    }

    single<RefreshDataUseCase> {
        RefreshDataUseCase(
            newsRepository = get(),
            matchesRepository = get()
        )
    }
}
