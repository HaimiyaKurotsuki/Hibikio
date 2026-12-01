package com.haimiyakurotsuki.hibikio

import android.app.Application
import com.haimiyakurotsuki.hibikio.core.designsystem.artwork.configureHibikioImages
import com.haimiyakurotsuki.hibikio.feature.feedback.DiagnosticLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class HibikioApplication : Application() {
    val container by lazy { com.haimiyakurotsuki.hibikio.app.AppContainer(this) }
    override fun onCreate() {
        super.onCreate()
        DiagnosticLog.install(this)
        configureHibikioImages()
        com.haimiyakurotsuki.hibikio.updates.AppUpdates.get(this).start()
        container.applicationScope.launch {
            try {
                container.backup.recoverPendingRestore()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                DiagnosticLog.recordError("backup_restore_recovery", error)
            }
        }
    }
}
