package com.vfite.football.di

import com.vfite.football.widget.WidgetMode
import com.vfite.football.widget.renderer.IRemoteViewRenderer
import com.vfite.football.widget.renderer.LatestNewsRenderer
import com.vfite.football.widget.renderer.MatchItemRenderer
import com.vfite.football.widget.renderer.MatchDayRenderer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val networkModule: Module = module {

    factory<IRemoteViewRenderer>(named(WidgetMode.NEWS)) {
        LatestNewsRenderer(androidContext(), get(), get())
    }

    factory<IRemoteViewRenderer>(named(WidgetMode.MACTHES)) {
        MatchDayRenderer(androidContext(), get())
    }

    factory<MatchItemRenderer> {
        MatchItemRenderer(androidContext())
    }
}
