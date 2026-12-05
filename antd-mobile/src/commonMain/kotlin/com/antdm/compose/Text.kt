package com.antdm.compose

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.RnPlatformTextStyle
import com.antdm.compose.internal.WebStackFontFamily

/**
 * Default text color of a bare React Native `<Text>` on Android.
 */
val RnDefaultTextColor: Color = Color(0xFF000000)

/** The style a bare RN `<Text>` starts from: 14sp, black, RN font padding. */
val RnBaseTextStyle: TextStyle = TextStyle(
    fontSize = 14.sp,
    color = RnDefaultTextColor,
    platformStyle = RnPlatformTextStyle,
)

/**
 * Contextual text style, the analogue of RN components passing text styles down to
 * string children (`AntmView`). Components such as [Button] provide it so that slot
 * content like `Button { Text("ok") }` renders exactly like `<Button>ok</Button>`.
 */
val LocalAntTextStyle = compositionLocalOf { TextStyle.Default }

/**
 * Contextual `numberOfLines` for string children (e.g. `List.Item` without `wrap` renders
 * its text with `numberOfLines={1}`). [Text] uses it as its default `maxLines`.
 */
val LocalAntTextMaxLines = compositionLocalOf { Int.MAX_VALUE }

/** Merges [style] into the current contextual text style for [content]. */
@Composable
fun ProvideAntTextStyle(style: TextStyle, content: @Composable () -> Unit) {
    val merged = LocalAntTextStyle.current.merge(style)
    CompositionLocalProvider(LocalAntTextStyle provides merged, content = content)
}

/** Resolved style for a [Text] with an explicit [style]. */
@Composable
@ReadOnlyComposable
fun currentTextStyle(style: TextStyle = TextStyle.Default): TextStyle =
    TextStyle(
        fontSize = AntTheme.current.fontSizeBase,
        color = AntTheme.current.colorTextBase,
        fontFamily = AntTheme.current.fontFamily ?: WebStackFontFamily,
    ).merge(LocalAntTextStyle.current).merge(style)

/**
 * Themed Compose text with optional single-line ellipsis.
 * `maxLines = 1` reproduces `numberOfLines={1}` (tail ellipsis).
 */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    maxLines: Int = LocalAntTextMaxLines.current,
    overflow: TextOverflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = currentTextStyle(style),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
        onTextLayout = onTextLayout,
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    maxLines: Int = LocalAntTextMaxLines.current,
    overflow: TextOverflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = currentTextStyle(style),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
        inlineContent = inlineContent,
        onTextLayout = onTextLayout,
    )
}
