package com.antdm.showcase.demos

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import com.antdm.compose.Button

@Composable
internal actual fun ImageViewerVideo(uri: String) {
    val handler = LocalUriHandler.current
    Button("播放视频", onPress = { handler.openUri(uri) })
}
