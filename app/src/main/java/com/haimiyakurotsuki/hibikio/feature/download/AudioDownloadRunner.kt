package com.haimiyakurotsuki.hibikio.feature.download

import android.content.Context
import com.haimiyakurotsuki.hibikio.HibikioApplication
import kotlinx.coroutines.CancellationException

/** Shared transfer outcome handling for the service and user-initiated job. */
internal suspend fun runAudioDownload(
    context: Context,
    request: DownloadRequest,
    transfer: AudioTransfer,
    notifications: DownloadNotifications,
) {
    try {
        transfer.run(request.track) { bytes, total -> notifications.showProgress(request, bytes, total) }
        (context.applicationContext as HibikioApplication).container.localAudio.invalidate()
        notifications.finished(request, true, "Saved to Music/Hibikio")
    } catch (_: CancellationException) {
        notifications.finished(request, false, "Download cancelled")
    } catch (error: Exception) {
        if (!transfer.isCancelled) logDownloadFailure(error)
        notifications.finished(request, false, if (transfer.isCancelled) "Download cancelled"
            else downloadFailureMessage(error))
    }
}
