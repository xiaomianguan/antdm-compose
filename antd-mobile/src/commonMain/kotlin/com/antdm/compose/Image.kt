package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

/** RN `<Image source={{ uri }} />` with the default `resizeMode="cover"`. */
@Composable
fun NetworkImage(
    uri: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null,
) {
    AsyncImage(model = uri, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale)
}

/** Loads an image with configurable scaling and placeholder and error painters. */
@Composable
fun Image(
    uri: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.FillBounds,
    contentDescription: String? = null,
    placeholder: androidx.compose.ui.graphics.painter.Painter? = null,
    error: androidx.compose.ui.graphics.painter.Painter? = null,
) {
    AsyncImage(
        model = uri,
        modifier = modifier,
        contentScale = contentScale,
        contentDescription = contentDescription,
        placeholder = placeholder,
        error = error,
        fallback = error,
    )
}
