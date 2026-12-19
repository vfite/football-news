package com.vfite.football

import com.vfite.football.data.MatchesRepository
import com.vfite.football.data.NewsRepository
import com.vfite.football.data.db.createDatabaseBuilder
import com.vfite.football.di.apiModule
import com.vfite.football.di.databaseModule
import com.vfite.football.di.sharedDomainModule
import com.vfite.football.domain.RefreshDataUseCase
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication

object SharedGraph {

    private var app: KoinApplication? = null

    private val koin: Koin
        get() = app?.koin ?: error("SharedGraph.start() not called")

    @Throws(IllegalStateException::class)
    fun start(appGroupId: String) {
        if (app != null) return
        val builder = createDatabaseBuilder(appGroupId)
        app = koinApplication {
            modules(
                apiModule,
                databaseModule(builder),
                sharedDomainModule
            )
        }
    }

    val newsRepository: NewsRepository
        get() = koin.get()

    val matchesRepository: MatchesRepository
        get() = koin.get()

    val refreshDataUseCase: RefreshDataUseCase
        get() = koin.get()
}
