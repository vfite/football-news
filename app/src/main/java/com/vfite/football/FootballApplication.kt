package com.vfite.football

import android.app.Application
import com.vfite.football.data.db.createDatabaseBuilder
import com.vfite.football.di.apiModule
import com.vfite.football.di.databaseModule
import com.vfite.football.di.networkModule
import com.vfite.football.di.domainModule
import com.vfite.football.di.sharedDomainModule
import com.vfite.football.di.systemModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class FootballApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        startKoin {
            androidContext(this@FootballApplication)
            modules(
                apiModule,
                databaseModule(createDatabaseBuilder(this@FootballApplication)),
                sharedDomainModule,
                networkModule,
                domainModule,
                systemModule
            )
        }
    }
}
