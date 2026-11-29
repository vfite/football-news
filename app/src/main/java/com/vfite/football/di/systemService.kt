package com.vfite.football.di

import com.vfite.football.widget.system.FootballWidgetProvider
import com.vfite.football.widget.IWidgetService
import com.vfite.football.widget.system.SystemWidgetService
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val systemModule = module {

    single<IWidgetService> {
        SystemWidgetService(
            context = androidContext(),
            widgetClass = FootballWidgetProvider::class.java
        )
    }
}
