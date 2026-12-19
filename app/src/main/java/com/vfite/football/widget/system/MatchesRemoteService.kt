package com.vfite.football.widget.system

import android.content.Intent
import android.widget.RemoteViewsService
import com.vfite.football.widget.ui.LatestNewsViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class MatchesRemoteService : RemoteViewsService(), KoinComponent {

    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {

        val latestNewsViewModel: LatestNewsViewModel = get()
        return MatchesProviderFactory(
            this.applicationContext,
            intent,
            latestNewsViewModel
        )
    }
}