package com.vfite.football.widget.jobs

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vfite.football.data.MatchesRepository
import com.vfite.football.domain.FeedResult
import com.vfite.football.domain.RefreshDataUseCase
import com.vfite.football.domain.SyncService
import com.vfite.football.domain.SyncState
import com.vfite.football.domain.onError
import com.vfite.football.domain.onSuccess
import com.vfite.football.widget.IWidgetService
import com.vfite.football.widget.data.RemoteSyncService.Companion.JOB_MODE
import com.vfite.football.widget.data.RemoteSyncService.Companion.SYNC_NEWS_MODE
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import timber.log.Timber

class SyncNewsJob(
    private val context: Context,
    private val workerParams: WorkerParameters
) :
    CoroutineWorker(context, workerParams), KoinComponent {

    private val refreshDataUseCase: RefreshDataUseCase by inject()
    private val matchesRepository: MatchesRepository by inject()
    private val widgetService: IWidgetService by inject()
    private val syncService: SyncService by inject()


    override suspend fun doWork(): Result {
        Timber.d("doWork")
        val jobsMode = inputData.getInt(JOB_MODE, SYNC_NEWS_MODE)
        return when (jobsMode) {
            SYNC_NEWS_MODE -> {
                syncNews()
            }
            else -> syncMatches()
        }
    }

    private suspend fun syncMatches(): Result {
        val result = matchesRepository.refresh()
        result.onSuccess {
            syncService.updateState(SyncState.Synced)
        }.onError {
            syncService.updateState(SyncState.Failed)
        }
        widgetService.invalidateWidget()
        return if (result is FeedResult.Success) {
            Result.success()
        } else {
            Result.failure()
        }
    }

    private suspend fun syncNews(): Result {
        val result = refreshDataUseCase.execute()
        result.onSuccess {
            syncService.updateState(SyncState.Synced)
        }.onError {
            syncService.updateState(SyncState.Failed)
        }
        widgetService.invalidateWidget()
        return if (result is FeedResult.Success) {
            Result.success()
        } else {
            Result.failure()
        }
    }

}