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
