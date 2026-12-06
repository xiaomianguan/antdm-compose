package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

/**
 * Port of RN `Card`. [full] removes the radius and side borders. [footerSpace] is the RN
 * card's padding under its body (v_spacing_sm, for a `Card.Footer`); 0 for a card without one.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    full: Boolean = false,
    footerSpace: Dp = AntTheme.current.vSpacingSm,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = AntTheme.current
    val m = if (full) {
        Modifier.background(theme.fillBase)
            .sideBorders(theme.borderColorBase, top = theme.borderWidthMd, bottom = theme.borderWidthMd)
    } else {
        val shape = RoundedCornerShape(theme.radiusMd)
        Modifier.clip(shape).background(theme.fillBase, shape)
            .border(theme.borderWidthMd, theme.borderColorBase, shape)
            .padding(theme.borderWidthMd)
    }
    Column(modifier.fillMaxWidth().then(m).padding(bottom = footerSpace), content = content)
}

/** Web card with optional header and body, each with its own click target. */
@Composable
fun Card(
    title: String?,
    modifier: Modifier = Modifier,
    radius: Dp = 8.dp,
    titleContent: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    extra: (@Composable () -> Unit)? = null,
    headerStyle: TextStyle = TextStyle.Default,
    bodyStyle: TextStyle = TextStyle.Default,
    onClick: (() -> Unit)? = null,
    onHeaderClick: (() -> Unit)? = null,
    onBodyClick: (() -> Unit)? = null,
    horizontalPadding: Dp = 12.dp,
    headerPadding: Dp = 12.dp,
    bodyPadding: Dp = 12.dp,
    headerGap: Dp = 8.dp,
    headerBorderWidth: Dp = 0.5.dp,
    headerBorderColor: Color = AntTheme.current.borderColorBase,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val theme = AntTheme.current
    val hasHeader = !title.isNullOrEmpty() || titleContent != null || extra != null
    val shape = RoundedCornerShape(radius)
    Column(
        modifier.fillMaxWidth().clip(shape).background(theme.fillBase)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .padding(horizontal = horizontalPadding),
    ) {
        if (hasHeader) {
            Row(
                Modifier.fillMaxWidth()
                    .then(if (content == null) Modifier else Modifier.sideBorders(headerBorderColor, bottom = headerBorderWidth))
                    .then(if (onHeaderClick == null) Modifier else Modifier.clickable {
                        onHeaderClick()
                        onClick?.invoke()
                    })
                    .padding(vertical = headerPadding),
                horizontalArrangement = spaceBetweenWithGap(headerGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.invoke()
                val style = TextStyle(
                    color = theme.colorTextBase, fontSize = 15.sp, lineHeight = 21.sp,
                    fontWeight = FontWeight.Bold,
                ).merge(headerStyle)
                Box(Modifier.weight(1f, fill = false)) {
                    ProvideAntTextStyle(style) {
                        if (titleContent != null) titleContent() else if (title != null) Text(title)
                    }
                }
                extra?.invoke()
            }
        }
        if (content != null) {
            Column(
                Modifier.fillMaxWidth()
                    .then(if (onBodyClick == null) Modifier else Modifier.clickable {
                        onBodyClick()
                        onClick?.invoke()
                    })
                    .padding(vertical = bodyPadding),
            ) {
                ProvideAntTextStyle(bodyStyle) { content() }
            }
        }
    }
}

/**
 * `Card.Header`. String [title]/[extra] get the RN header text styles; [thumbUrl] renders an
 * image of [thumbSize] (RN `thumbStyle`).
 */
@Composable
fun CardHeader(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleContent: (@Composable () -> Unit)? = null,
    thumbUrl: String? = null,
    thumb: (@Composable () -> Unit)? = null,
    thumbSize: Dp? = null,
    extra: String? = null,
    extraContent: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    Row(
        modifier.fillMaxWidth().padding(start = theme.hSpacingLg)
            .padding(vertical = theme.vSpacingSm).padding(end = theme.hSpacingLg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (thumbUrl != null) {
                NetworkImage(
                    thumbUrl,
                    Modifier.padding(end = theme.hSpacingSm).let { if (thumbSize != null) it.size(thumbSize) else it },
                )
            } else thumb?.invoke()
            when {
                titleContent != null -> Box(Modifier.weight(1f)) { titleContent() }
                title != null -> Text(
                    title, Modifier.weight(1f),
                    style = TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeHeading),
                )
            }
        }
        when {
            extraContent != null -> Box(Modifier.weight(1f)) { extraContent() }
            !extra.isNullOrEmpty() -> Text(
                extra, Modifier.weight(1f),
                style = TextStyle(fontSize = theme.fontSizeHeading, color = theme.colorTextCaption, textAlign = TextAlign.End),
            )
        }
    }
}

/** `Card.Body`: top-bordered area with at least 48dp height. */
@Composable
fun CardBody(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val theme = AntTheme.current
    Column(
        modifier.fillMaxWidth()
            .sideBorders(theme.borderColorBase, top = theme.borderWidthMd)
            .heightIn(min = 48.dp - theme.borderWidthMd)
            .padding(vertical = theme.vSpacingMd),
        content = content,
    )
}

/** `Card.Footer` with caption-styled [content] and right-aligned [extra]. */
@Composable
fun CardFooter(
    modifier: Modifier = Modifier,
    content: String? = null,
    extra: String? = null,
    contentSlot: (@Composable () -> Unit)? = null,
    extraSlot: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val style = TextStyle(fontSize = theme.fontSizeBase, color = theme.colorTextCaption)
    Row(modifier.fillMaxWidth().padding(horizontal = theme.hSpacingLg)) {
        if (contentSlot != null) Box(Modifier.weight(1f)) { contentSlot() }
        else Text(content ?: "", Modifier.weight(1f), style = style)
        if (extraSlot != null) Box(Modifier.weight(1f)) { extraSlot() }
        else if (!extra.isNullOrEmpty()) Text(extra, style = style.copy(textAlign = TextAlign.End))
    }
}

/** CSS `justify-content: space-between` combined with a minimum `gap`. */
internal fun spaceBetweenWithGap(gap: Dp): Arrangement.Horizontal = object : Arrangement.Horizontal {
    override val spacing: Dp = gap

    override fun androidx.compose.ui.unit.Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        outPositions: IntArray,
    ) {
        val n = sizes.size
        if (n == 0) return
        val free = totalSize - sizes.sum()
        val between = if (n > 1) maxOf(gap.roundToPx().toFloat(), free / (n - 1f)) else 0f
        val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        var x = 0f
        for (i in 0 until n) {
            val index = if (rtl) n - 1 - i else i
            outPositions[index] = if (rtl) totalSize - kotlin.math.round(x).toInt() - sizes[index] else kotlin.math.round(x).toInt()
            x += sizes[index] + between
        }
    }
}
