package com.haimiyakurotsuki.hibikio.feature.download

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.haimiyakurotsuki.hibikio.HibikioApplication
import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Android 10–13 fallback: user-started dataSync foreground service. */
class AudioDownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jobs = mutableMapOf<Int, Pair<DownloadRequest, Job>>()
    private var foregroundId: Int? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT < 29 || Build.VERSION.SDK_INT > 33 || intent?.action != START) {
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        val id = intent.getIntExtra("requestId", -1)
        val trackId = intent.getStringExtra("trackId")
        val url = intent.getStringExtra("url")
        if (id < 0 || trackId == null || url == null) {
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        if (id in jobs) return START_NOT_STICKY
        val request = DownloadRequest(id, CatalogItem(trackId, CatalogKind.SONG,
            intent.getStringExtra("title").orEmpty(), intent.getStringExtra("artist").orEmpty(), url,
            artworkUrl = intent.getStringExtra("artwork")))
        val notifier = DownloadNotifications(this)
        if (!DownloadRequests.accept(id)) {
            notifier.finished(request, false, "Download cancelled")
            DownloadRequests.finish(request)
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        if (foregroundId == null) {
            startForeground(id, notifier.active(request), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            foregroundId = id
        } else notifier.showQueued(request)
        val catalog = (application as HibikioApplication).container.catalog
        val transfer = AudioTransfer(this, catalog)
        val job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                runAudioDownload(this@AudioDownloadService, request, transfer, notifier)
            } finally {
                DownloadRequests.finish(request)
                jobs.remove(id)
                if (foregroundId == id) {
                    val next = jobs.values.firstOrNull()?.first
                    if (next != null) {
                        startForeground(next.id, notifier.active(next), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                        foregroundId = next.id
                    } else {
                        stopForeground(STOP_FOREGROUND_DETACH)
                        foregroundId = null
                    }
                }
                if (jobs.isEmpty()) stopSelf()
            }
        }
        jobs[id] = request to job
        DownloadRequests.running(request, transfer, job)
        job.start()
        return START_NOT_STICKY
    }

    override fun onDestroy() { jobs.values.forEach { it.second.cancel() }; scope.cancel(); super.onDestroy() }

    companion object { const val START = "com.haimiyakurotsuki.hibikio.download.START" }
}
