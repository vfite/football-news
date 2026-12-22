package com.vfite.football.data.db

import androidx.room.Room
import androidx.room.RoomDatabase
import platform.Foundation.NSFileManager

internal const val APP_GROUP_ID = "group.com.vfite.football"

internal fun createDatabaseBuilder(): RoomDatabase.Builder<FootballDatabase> {
    val containerPath = NSFileManager.defaultManager
        .containerURLForSecurityApplicationGroupIdentifier(APP_GROUP_ID)
        ?.path
    checkNotNull(containerPath) { "No App Group container for '$APP_GROUP_ID'; check the target's entitlements" }
    return Room.databaseBuilder<FootballDatabase>(name = "$containerPath/$DATABASE_NAME")
}
