package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlin.math.max
import kotlin.math.min

/** RN `List.Item` arrow: `horizontal` → right, `down`, `up`, `empty` (reserves the gap only). */
enum class ListArrow { Horizontal, Down, Up, Empty }

/** RN `List.Item` `align` (only effective with `multipleLine`). */
enum class ListAlign { Top, Middle, Bottom }

enum class ListMode { Default, Card }

object ListStyles {
    private val lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

    @Composable fun header(): TextStyle = AntTheme.current.let {
        TextStyle(
            fontSize = it.fontSizeSubhead, color = it.colorTextCaption,
            lineHeight = it.fontSizeSubhead * 1.4f, lineHeightStyle = lineHeightStyle,
        )
    }

    @Composable fun content(): TextStyle = AntTheme.current.let {
        TextStyle(
            color = it.colorTextBase, fontSize = it.fontSizeHeading,
            lineHeight = it.fontSizeHeading * 1.5f, lineHeightStyle = lineHeightStyle,
        )
    }

    @Composable fun extra(): TextStyle = AntTheme.current.let {
        TextStyle(
            color = it.colorTextCaption, fontSize = it.fontSizeSubhead, textAlign = TextAlign.End,
            lineHeight = it.fontSizeSubhead * 1.5f, lineHeightStyle = lineHeightStyle,
        )
    }

    @Composable fun brief(): TextStyle = AntTheme.current.let {
        TextStyle(
            color = it.colorTextCaption, fontSize = it.fontSizeBase,
            lineHeight = it.fontSizeBase * 1.5f, lineHeightStyle = lineHeightStyle,
        )
    }
}

/**
 * A full-width or card-style list. String headers and footers use the caption style;
 * use the composable overload for custom header/footer content.
 */
@Composable
fun List(
    modifier: Modifier = Modifier,
    renderHeader: String? = null,
    renderFooter: String? = null,
    backgroundColor: Color? = null,
    mode: ListMode = ListMode.Default,
    content: @Composable ColumnScope.() -> Unit,
) {
    List(
        modifier = modifier,
        header = renderHeader?.let { h -> { ListHeader(h, inset = mode == ListMode.Default) } },
        footer = renderFooter?.let { f -> { ListFooter(f) } },
        backgroundColor = backgroundColor,
        mode = mode,
        content = content,
    )
}

/** The caption-styled string header of a [List] (RN `renderHeader="..."`). */
@Composable
fun ListHeader(text: String, modifier: Modifier = Modifier, inset: Boolean = true) {
    Text(
        text,
        modifier.fillMaxWidth().padding(
            start = if (inset) 12.dp else 0.dp, end = 12.dp,
            top = 8.dp, bottom = 8.dp,
        ),
        style = ListStyles.header(),
    )
}

/** The caption-styled string footer of a [List] (RN `renderFooter="..."`). */
@Composable
fun ListFooter(text: String, modifier: Modifier = Modifier) {
    val theme = AntTheme.current
    Text(
        text,
        modifier.fillMaxWidth().padding(horizontal = theme.hSpacingLg, vertical = theme.vSpacingMd),
        style = ListStyles.header(),
    )
}

@Composable
fun List(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)? = null,
    backgroundColor: Color? = null,
    mode: ListMode = ListMode.Default,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = AntTheme.current
    val border = 1.dp
    val card = mode == ListMode.Card
    Column(
        modifier
            .background(backgroundColor ?: theme.fillBody)
            .then(if (card) Modifier.padding(12.dp) else Modifier),
    ) {
        header?.invoke()
        val body = if (card) {
            Modifier.clip(RoundedCornerShape(theme.radiusMd)).overlayLinesAfter(theme.fillBase, border)
        } else {
            Modifier.overlayLinesAfter(theme.borderColorBase, border, top = true)
                .padding(bottom = border)
        }
        Column(Modifier.fillMaxWidth().then(body).background(theme.fillBase), content = content)
        footer?.invoke()
    }
}

private fun Modifier.overlayLinesAfter(color: Color, width: Dp, top: Boolean = false): Modifier = drawWithContent {
    drawContent()
    val line = Size(size.width, width.toPx())
    if (top) drawRect(color, Offset.Zero, line)
    drawRect(color, Offset(0f, size.height - line.height), line)
}

/**
 * A full-width list row with optional leading and trailing content.
 *
 * @param extra trailing content (RN `extra`); string extras use [ListItemExtraText].
 * @param thumb leading content; use [ListItem] with `thumbUrl` for an image URL.
 * @param wrap when false, string children are single-line with ellipsis.
 * @param onPress makes the row tappable and shows a trailing arrow by default.
 */
/**
 * Whether [ListItem]s draw their separator (web `--border-inner`). Containers such as
 * [CascaderView] provide `false`, like upstream's `--border-inner: none`.
 */
val LocalListItemBorders = androidx.compose.runtime.compositionLocalOf { true }

@Composable
fun ListItem(
    modifier: Modifier = Modifier,
    onPress: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    disabled: Boolean = LocalAntDisabled.current,
    thumb: (@Composable () -> Unit)? = null,
    thumbUrl: String? = null,
    extra: (@Composable () -> Unit)? = null,
    arrow: ListArrow? = if (onPress != null) ListArrow.Horizontal else null,
    multipleLine: Boolean = false,
    align: ListAlign = ListAlign.Middle,
    wrap: Boolean = true,
    backgroundColor: Color? = null,
    title: String? = null,
    description: String? = null,
    arrowIcon: (@Composable () -> Unit)? = null,
    startPadding: Dp = AntTheme.current.hSpacingLg,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val border = 1.dp
    val pressable = !disabled && onPress != null
    val press = rememberPressState()
    val pressed = pressable && press.pressed
    val lines = if (wrap) Int.MAX_VALUE else 1

    Box(
        modifier
            .fillMaxWidth()
            .background(if (pressed) theme.fillTap else backgroundColor ?: theme.fillBase)
            .let { if (pressable) it.rnPressable(press, onLongPress = onLongPress, onPress = onPress) else it },
    ) {
        CompositionLocalProvider(LocalAntDisabled provides disabled) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = startPadding)
                    .let { if (LocalListItemBorders.current) it.sideBorders(theme.borderColorBase, top = border) else it }
                    .alpha(if (disabled) 0.4f else 1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    thumbUrl != null -> NetworkImage(
                        thumbUrl,
                        Modifier.padding(end = theme.hSpacingLg)
                            .size(if (multipleLine) theme.iconSizeLg else theme.iconSizeMd),
                    )
                    thumb != null -> Box(Modifier.padding(end = 12.dp)) { thumb() }
                }
                val lineAlign = if (multipleLine) align else ListAlign.Middle
                ListLine(
                    Modifier
                        .weight(1f)
                        .padding(end = 12.dp, top = if (multipleLine) 12.dp else 0.dp, bottom = if (multipleLine) 12.dp else 0.dp),
                    align = lineAlign,
                    extraMaxFraction = theme.extraMaxWidth,
                    content = {
                        Box(Modifier.padding(vertical = if (multipleLine) 0.dp else 12.dp)) {
                            CompositionLocalProvider(
                                LocalAntTextStyle provides LocalAntTextStyle.current.merge(ListStyles.content()),
                                LocalAntTextMaxLines provides lines,
                            ) {
                                if (title == null && description == null) {
                                    content?.invoke()
                                } else {
                                    Column {
                                        title?.let { Text(it, style = ListStyles.brief(), maxLines = lines) }
                                        content?.invoke()
                                        description?.let { Text(it, style = ListStyles.brief(), maxLines = lines) }
                                    }
                                }
                            }
                        }
                    },
                    extra = extra?.let { e ->
                        {
                            Box(Modifier.padding(start = 12.dp)) {
                                CompositionLocalProvider(
                                    LocalAntTextStyle provides LocalAntTextStyle.current.merge(ListStyles.extra()),
                                    LocalAntTextMaxLines provides lines,
                                ) { e() }
                            }
                        }
                    },
                    arrow = arrowIcon?.let { icon ->
                        { Box(Modifier.padding(start = 4.dp)) { icon() } }
                    } ?: arrow?.let { a ->
                        {
                            when (a) {
                                ListArrow.Horizontal -> Box(Modifier.padding(start = 4.dp)) {
                                    LocalAntIcons.current.listArrow?.invoke()
                                        ?: Icon(MobileIcon.RightOutline, size = 19.sp, color = theme.colorIconBase)
                                }
                                ListArrow.Down -> Icon(MobileIcon.DownOutline, Modifier.padding(start = 4.dp), size = 19.sp, color = theme.colorIconBase)
                                ListArrow.Up -> Icon(MobileIcon.UpOutline, Modifier.padding(start = 4.dp), size = 19.sp, color = theme.colorIconBase)
                                ListArrow.Empty -> Box(Modifier.padding(start = theme.hSpacingMd, top = theme.vSpacingXs))
                            }
                        }
                    },
                )
            }
        }
    }
}

/** String convenience: `<List.Item extra="..">text</List.Item>`. */
@Composable
fun ListItem(
    text: String,
    modifier: Modifier = Modifier,
    extra: String? = null,
    onPress: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    disabled: Boolean = LocalAntDisabled.current,
    thumb: (@Composable () -> Unit)? = null,
    thumbUrl: String? = null,
    arrow: ListArrow? = if (onPress != null) ListArrow.Horizontal else null,
    multipleLine: Boolean = false,
    align: ListAlign = ListAlign.Middle,
    wrap: Boolean = true,
) = ListItem(
    modifier = modifier,
    onPress = onPress,
    onLongPress = onLongPress,
    disabled = disabled,
    thumb = thumb,
    thumbUrl = thumbUrl,
    extra = extra?.let { { Text(it) } },
    arrow = arrow,
    multipleLine = multipleLine,
    align = align,
    wrap = wrap,
) { Text(text) }

/** RN `List.Item.Brief`: secondary caption text below the item's main text. */
@Composable
fun Brief(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    wrap: Boolean? = null,
) {
    val theme = AntTheme.current
    Box(modifier.heightIn(min = 10.dp)) {
        CompositionLocalProvider(LocalAntTextStyle provides TextStyle.Default) {
            Text(
                text,
                Modifier.padding(top = theme.vSpacingXs).let {
                    if (style.textAlign != null && style.textAlign != TextAlign.Unspecified) it.fillMaxWidth() else it
                },
                style = ListStyles.brief().merge(style),
                maxLines = if (wrap == false) 1 else Int.MAX_VALUE,
            )
        }
    }
}

/**
 * The item's `Line` row: content takes the remaining width (`flex: 1`), extra is sized to its
 * content but at most [extraMaxFraction] of the row (`maxWidth: '70%'`), arrow is intrinsic.
 */
@Composable
private fun ListLine(
    modifier: Modifier,
    align: ListAlign,
    extraMaxFraction: Float,
    content: @Composable () -> Unit,
    extra: (@Composable () -> Unit)?,
    arrow: (@Composable () -> Unit)?,
) {
    Layout(
        contents = listOf(
            { Box { content() } },
            { if (extra != null) Box { extra() } },
            { if (arrow != null) Box { arrow() } },
        ),
        modifier = modifier,
    ) { (contentM, extraM, arrowM), constraints ->
        val width = constraints.maxWidth
        val loose = Constraints(maxWidth = width, maxHeight = constraints.maxHeight)
        val arrowP = arrowM.map { it.measure(loose) }
        val arrowW = arrowP.maxOfOrNull { it.width } ?: 0
        val extraMax = max(0, min((width * extraMaxFraction).toInt(), width - arrowW))
        val extraP = extraM.map { it.measure(Constraints(maxWidth = extraMax, maxHeight = constraints.maxHeight)) }
        val extraW = extraP.maxOfOrNull { it.width } ?: 0
        val contentW = max(0, width - extraW - arrowW)
        val contentP = contentM.map { it.measure(Constraints(minWidth = contentW, maxWidth = contentW, maxHeight = constraints.maxHeight)) }
        val h = max(
            constraints.minHeight,
            maxOf(contentP.maxOfOrNull { it.height } ?: 0, extraP.maxOfOrNull { it.height } ?: 0, arrowP.maxOfOrNull { it.height } ?: 0),
        )
        layout(width, h) {
            fun y(ph: Int) = when (align) {
                ListAlign.Top -> 0
                ListAlign.Middle -> (h - ph) / 2
                ListAlign.Bottom -> h - ph
            }
            var x = 0
            contentP.forEach { it.placeRelative(x, y(it.height)) }
            x += contentW
            extraP.forEach { it.placeRelative(x, y(it.height)) }
            x += extraW
            arrowP.forEach { it.placeRelative(x, y(it.height)) }
        }
    }
}
