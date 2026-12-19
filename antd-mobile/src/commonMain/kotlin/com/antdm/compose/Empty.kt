package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/** Empty state with the default web illustration. */
@Composable
fun Empty(
    modifier: Modifier = Modifier,
    description: String? = null,
    imageWidth: Dp = 64.dp,
    verticalPadding: Dp = 24.dp,
    imageUrl: String? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    image: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            image != null -> image()
            imageUrl != null -> Image(imageUrl, Modifier.width(imageWidth), ContentScale.FillWidth, contentDescription = "empty")
            else -> EmptyIllustration(imageWidth)
        }
        if (!description.isNullOrEmpty() || descriptionContent != null) {
            val labelStyle = TextStyle(
                color = AntTheme.current.colorIconBase, fontSize = 14.sp, lineHeight = 20.sp,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                textAlign = TextAlign.Center,
            )
            Box(Modifier.padding(top = 8.dp)) {
                ProvideAntTextStyle(labelStyle) {
                    if (descriptionContent != null) descriptionContent() else Text(description.orEmpty())
                }
            }
        }
    }
}

@Composable
private fun EmptyIllustration(width: Dp) {
    // The web image's greys (gray 3, 2 and 5 of the light palette) from the theme, so the
    // dark theme draws it in its own greys instead of a white tray on black.
    val theme = AntTheme.current
    val shadow = theme.fillBody
    val fill = androidx.compose.ui.graphics.lerp(theme.fillBase, theme.fillBody, 0.5f)
    val border = androidx.compose.ui.graphics.lerp(theme.borderColorBase, theme.colorIconBase, 0.5f)
    val back = remember { PathParser().parsePathString("M55 12.76L44.854 1.258C44.367.474 43.656 0 42.907 0H21.093c-.749 0-1.46.474-1.947 1.257L9 12.761V22h46v-9.24z").toPath() }
    val front = remember { PathParser().parsePathString("M41.613 15.931c0-1.605.994-2.93 2.227-2.931H55v18.137C55 33.26 53.68 35 52.05 35h-40.1C10.32 35 9 33.259 9 31.137V13h11.16c1.233 0 2.227 1.323 2.227 2.928v.022c0 1.605 1.005 2.901 2.237 2.901h14.752c1.232 0 2.237-1.308 2.237-2.913v-.007z").toPath() }
    Canvas(Modifier.size(width, width * (41f / 64f))) {
        val factor = minOf(size.width / 64f, size.height / 41f)
        val inset = Offset((size.width - 64f * factor) / 2f, (size.height - 41f * factor) / 2f)
        clipRect {
            translate(inset.x, inset.y) {
                scale(factor, factor, pivot = Offset.Zero) {
                    translate(top = 1f) {
                        drawOval(shadow, Offset(0f, 26f), Size(64f, 14f))
                        drawPath(back, border, style = Stroke(1f))
                        drawPath(front, fill)
                        drawPath(front, border, style = Stroke(1f))
                    }
                }
            }
        }
    }
}
