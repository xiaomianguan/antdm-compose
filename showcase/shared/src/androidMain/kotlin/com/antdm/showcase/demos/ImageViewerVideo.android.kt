package com.antdm.showcase.demos

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.viewinterop.AndroidView
import com.antdm.compose.Button
import com.antdm.compose.SpinLoading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URL

@Composable
internal actual fun ImageViewerVideo(uri: String) {
    val context = LocalContext.current
    val handler = LocalUriHandler.current
    var file by remember(uri) { mutableStateOf<File?>(null) }
    var failed by remember(uri) { mutableStateOf(false) }
    LaunchedEffect(uri) {
        try {
            file = withContext(Dispatchers.IO) {
                val cached = File(context.cacheDir, "image-viewer-${uri.hashCode()}.webm")
                if (!cached.exists()) {
                    val pending = File.createTempFile("image-viewer-", ".webm", context.cacheDir)
                    try {
                        val connection = URL(uri).openConnection().apply {
                            connectTimeout = 10_000
                            readTimeout = 10_000
                        }
                        connection.getInputStream().use { input ->
                            pending.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (!pending.renameTo(cached) && !cached.exists()) throw IOException("Could not cache video")
                    } finally {
                        pending.delete()
                    }
                }
                cached
            }
        } catch (_: IOException) {
            failed = true
        }
    }
    val local = file
    when {
        failed -> Button("播放视频", onPress = { handler.openUri(uri) })
        local == null -> SpinLoading()
        else -> LocalVideo(local) { failed = true }
    }
}

@Composable
private fun LocalVideo(file: File, onError: () -> Unit) {
    val player = remember(file) { MediaPlayer() }
    var ready by remember(player) { mutableStateOf(false) }
    var playing by remember(player) { mutableStateOf(false) }
    var surface by remember(player) { mutableStateOf<Surface?>(null) }
    DisposableEffect(player) {
        onDispose {
            player.release()
            surface?.release()
        }
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        AndroidView(
            factory = { context ->
                TextureView(context).apply {
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                            val output = Surface(texture)
                            surface = output
                            player.setSurface(output)
                            player.setOnPreparedListener {
                                it.setVolume(0f, 0f)
                                it.seekTo(1)
                                ready = true
                            }
                            player.setOnCompletionListener { playing = false }
                            player.setOnErrorListener { _, _, _ -> onError(); true }
                            try {
                                player.setDataSource(file.absolutePath)
                                player.prepareAsync()
                            } catch (_: IOException) {
                                onError()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = Unit
                        override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                        override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 3f),
        )
        Button(if (playing) "暂停视频" else "播放视频", disabled = !ready, onPress = {
            if (playing) player.pause() else player.start()
            playing = !playing
        })
    }
}
