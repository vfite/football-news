package com.vfite.football.di

import android.content.Context
import com.vfite.football.widget.WidgetMode
import com.vfite.football.widget.renderer.IRemoteViewRenderer
import com.vfite.football.widget.renderer.LatestNewsRenderer
import com.vfite.football.widget.renderer.MatchItemRenderer
import com.vfite.football.widget.renderer.MatchDayRenderer
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.provider

// ApiClient/ApiRepository bindings live in :shared-domain's apiModule().
// This module only wires Android-view-specific renderer bindings.
fun networkModule(
    context: Context
) = DI.Module("BaseNetwork") {

    bind<IRemoteViewRenderer>(WidgetMode.NEWS) with provider {
        LatestNewsRenderer(context, instance(), instance())
    }

    bind<IRemoteViewRenderer>(WidgetMode.MACTHES) with provider {
        MatchDayRenderer(context, instance())
    }

    bind<MatchItemRenderer>() with provider {
        MatchItemRenderer(context)
    }
}