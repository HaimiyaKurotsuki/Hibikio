package com.haimiyakurotsuki.hibikio.feature.playlistshare

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.haimiyakurotsuki.hibikio.core.model.library.SharedPlaylist
import java.io.File
import java.io.FileOutputStream

@Composable
fun PlaylistShareHost(model: PlaylistShareViewModel, content: @Composable () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scanner = remember(context) {
        GmsBarcodeScanning.getClient(context, GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build())
    }
    LaunchedEffect(state.scanRequest) {
        if (state.scanRequest == null) return@LaunchedEffect
        val scan = runCatching { scanner.startScan() }.getOrElse {
            model.scanHandled()
            model.scanFailed("Could not open the QR scanner. Check Google Play services and try again.")
            return@LaunchedEffect
        }
        model.scanHandled()
        scan.handleScan(model)
    }
    content()
    state.outgoing?.let { share -> SharePlaylistDialog(share, model::dismissOutgoing) }
    state.incoming?.let { playlist ->
        ImportPlaylistDialog(playlist, state.importing, state.error, model::import, model::dismissIncoming)
    }
    if (state.incoming == null) state.error?.let { message ->
        AlertDialog(onDismissRequest = model::dismissError, title = { Text("Playlist sharing") },
            text = { Text(message) }, confirmButton = { TextButton(model::dismissError) { Text("OK") } })
    }
}

private fun Task<Barcode>.handleScan(model: PlaylistShareViewModel) {
    addOnSuccessListener { barcode ->
        val value = barcode.rawValue
        if (value == null || !model.receive(value)) model.scanFailed("That QR code is not a Hibikio playlist share.")
    }.addOnCanceledListener {
        // Closing the scanner is an expected no-op.
    }.addOnFailureListener {
        model.scanFailed("Could not open the QR scanner. Check Google Play services and try again.")
    }
}

@Composable
private fun SharePlaylistDialog(share: SharedPlaylistShare, dismiss: () -> Unit) {
    val context = LocalContext.current
    val qr = remember(share.link) { createQr(share.link) }
    AlertDialog(onDismissRequest = dismiss, title = { Text("Share ${share.name}") }, text = {
        Column(Modifier.heightIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${share.songCount} songs in the same order. Scanning imports a new copy into Hibikio.",
                style = MaterialTheme.typography.bodyMedium)
            if (qr != null) Image(qr.asImageBitmap(), "QR code for ${share.name}", Modifier.fillMaxWidth().padding(horizontal = 24.dp))
            else Text("This playlist is too large for one QR code. Use the shareable link instead.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (qr != null) OutlinedButton(onClick = { shareQr(context, share.name, qr) }) { Text("Share QR code") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { copyLink(context, share.link) }) { Text("Copy link") }
                TextButton(onClick = { shareLink(context, share.name, share.link) }) { Text("Share link") }
            }
        }
    }, confirmButton = { TextButton(dismiss) { Text("Done") } })
}

@Composable
private fun ImportPlaylistDialog(playlist: SharedPlaylist, importing: Boolean, error: String?,
    import: () -> Unit, dismiss: () -> Unit) {
    AlertDialog(onDismissRequest = { if (!importing) dismiss() }, title = { Text("Add shared playlist?") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${playlist.name} has ${playlist.tracks.size} songs. It will be added as a new playlist in your Library.")
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }
    }, confirmButton = {
        TextButton(import, enabled = !importing) {
            if (importing) CircularProgressIndicator(Modifier.padding(end = 8.dp), strokeWidth = 2.dp)
            Text("Add playlist")
        }
    }, dismissButton = { TextButton(dismiss, enabled = !importing) { Text("Cancel") } })
}

private fun createQr(link: String): Bitmap? = runCatching {
    val matrix = QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 720, 720, mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 2,
    ))
    Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888).also { bitmap ->
        for (y in 0 until matrix.height) for (x in 0 until matrix.width) {
            bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
}.getOrNull()

private fun copyLink(context: Context, link: String) {
    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
        .setPrimaryClip(ClipData.newPlainText("Hibikio playlist", link))
}

private fun shareLink(context: Context, name: String, link: String) {
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Listen to my $name playlist in Hibikio:\n$link")
        putExtra(Intent.EXTRA_TITLE, name)
    }, "Share playlist"))
}

private fun shareQr(context: Context, name: String, qr: Bitmap) {
    val directory = File(context.cacheDir, "shared/playlist_qr").apply { mkdirs() }
    val image = File(directory, "playlist-qr.png")
    FileOutputStream(image).use { qr.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.playlistshare", image)
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TITLE, "$name playlist QR code")
        clipData = ClipData.newRawUri("Hibikio playlist QR code", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }, "Share playlist QR code"))
}
