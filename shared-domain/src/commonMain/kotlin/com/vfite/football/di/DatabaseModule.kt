package com.vfite.football.di

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.vfite.football.data.LatestNewsDataSource
import com.vfite.football.data.MatchesDataSource
import com.vfite.football.data.RoomLatestNewsDataSource
import com.vfite.football.data.RoomMatchesDataSource
import com.vfite.football.data.db.FootballDatabase
import com.vfite.football.data.db.MIGRATION_1_2
import com.vfite.football.data.db.SnapshotDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module

fun databaseModule(builder: RoomDatabase.Builder<FootballDatabase>): Module = module {

    single<FootballDatabase> {
        builder
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single<SnapshotDao> {
        get<FootballDatabase>().snapshotDao()
    }

    single<LatestNewsDataSource> {
        RoomLatestNewsDataSource(dao = get())
    }

    single<MatchesDataSource> {
        RoomMatchesDataSource(dao = get())
    }
}
