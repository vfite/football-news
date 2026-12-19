package com.vfite.football.widget.system

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import com.vfite.football.widget.renderer.IRemoteViewRenderer
import com.vfite.football.widget.ui.LatestNewsViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.qualifier.named
import timber.log.Timber

class FootballWidgetProvider : AppWidgetProvider(), KoinComponent {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager?,
        appWidgetIds: IntArray
    ) {
        val latestNewsViewModel = get<LatestNewsViewModel>()
        latestNewsViewModel.loadData()
        val currentWidgetMode = latestNewsViewModel.mode
        Timber.d("onUpdate, appWidgetIds= $appWidgetIds, currentWidgetMode=$currentWidgetMode")

        val renderer: IRemoteViewRenderer = get(named(currentWidgetMode))

        for (widgetId in appWidgetIds) {
            val remoteViews = renderer.render(widgetId)
            appWidgetManager?.updateAppWidget(widgetId, remoteViews)
        }
    }
}