package com.vfite.football.di

import com.vfite.football.widget.ui.LatestNewsViewModel
import com.vfite.football.widget.data.RemoteSyncService
import com.vfite.football.domain.SyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

const val APPLICATION_SCOPE_TAG = "APPLICATION_SCOPE_TAG"

val domainModule = module {

    single<CoroutineScope>(named(APPLICATION_SCOPE_TAG)) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    single<SyncService> {
        RemoteSyncService(
            context = androidContext(),
            widgetService = get()
        )
    }

    single<LatestNewsViewModel> {
        LatestNewsViewModel(
            syncService = get(),
            newsRepository = get(),
            matchesRepository = get(),
            applicationScope = get(named(APPLICATION_SCOPE_TAG))
        )
    }
}
