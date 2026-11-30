package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/**
 * Port of RN `Tag`. Tapping toggles selection (reported via [onChange]); [closable] shows a
 * close glyph at the top-left corner that removes the tag.
 *
 * Note: as upstream, a `small` tag has no fixed height and keeps the regular 12sp label.
 */
@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    selected: Boolean = false,
    closable: Boolean = false,
    small: Boolean = false,
    onChange: (Boolean) -> Unit = {},
    onClose: () -> Unit = {},
    afterClose: () -> Unit = {},
    onLongPress: () -> Unit = {},
) {
    val theme = AntTheme.current
    var isSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) { isSelected = selected }
    var closed by remember { mutableStateOf(false) }
    if (closed) return

    val normal = !disabled && (!isSelected || small || closable)
    val active = isSelected && !disabled && !small && !closable
    val (bg, border, color) = when {
        disabled -> Triple(theme.fillDisabled, theme.fillDisabled, theme.colorTextDisabled)
        active -> Triple(theme.fillBase, theme.brandPrimary, theme.colorLink)
        else -> Triple(theme.fillBase, theme.borderColorBase, theme.colorTextCaption)
    }
    @Suppress("UNUSED_VARIABLE") val unused = normal
    val shape = RoundedCornerShape(theme.radiusSm)
    Box(modifier) {
        Box(
            Modifier
                .let { if (small) it else it.height(theme.tagHeight) }
                .background(bg, shape)
                .border(theme.borderWidthSm, border, shape)
                .padding(theme.borderWidthSm)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onLongClick = { if (!disabled) onLongPress() },
                    onClick = {
                        if (!disabled) {
                            isSelected = !isSelected
                            onChange(isSelected)
                        }
                    },
                )
                .padding(horizontal = if (small) theme.hSpacingSm else theme.hSpacingLg),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = TextStyle(fontSize = theme.buttonFontSizeSm, textAlign = TextAlign.Center, color = color))
        }
        if (closable && !disabled && !small) {
            Icon(
                "close",
                Modifier
                    .align(Alignment.TopStart)
                    .wrapContentSize(unbounded = true, align = Alignment.TopStart)
                    .offset((-6).dp, (-6).dp)
                    .clickable(remember { MutableInteractionSource() }, null) {
                        onClose()
                        closed = true
                        afterClose()
                    },
                size = 16.sp,
                color = theme.colorTextPlaceholder,
            )
        }
    }
}
