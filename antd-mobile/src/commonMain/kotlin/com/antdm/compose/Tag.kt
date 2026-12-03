package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

enum class TagTone { Default, Primary, Success, Warning, Danger }
enum class TagFill { Solid, Outline }

/** Compact label with semantic colors, independent fill and optional press handling. */
@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    selected: Boolean = false,
    closable: Boolean = false,
    small: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onClose: () -> Unit = {},
    afterClose: () -> Unit = {},
    onLongPress: (() -> Unit)? = null,
    tone: TagTone = TagTone.Default,
    color: Color? = null,
    fill: TagFill = TagFill.Solid,
    round: Boolean = false,
    radius: Dp = 2.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    textColor: Color? = null,
    onPress: (() -> Unit)? = null,
) {
    if (disabled || selected || closable || small || onChange != null || onLongPress != null) {
        SelectableTag(text, modifier, disabled, selected, closable, small, onChange, onClose, afterClose, onLongPress)
        return
    }
    Tag(modifier, tone, color, fill, round, radius, backgroundColor, borderColor, textColor, onPress) {
        Text(text, maxLines = 1, softWrap = false, modifier = Modifier.height(with(LocalDensity.current) { 11.sp.toDp() }))
    }
}

@Composable
fun Tag(
    modifier: Modifier = Modifier,
    tone: TagTone = TagTone.Default,
    color: Color? = null,
    fill: TagFill = TagFill.Solid,
    round: Boolean = false,
    radius: Dp = 2.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    textColor: Color? = null,
    onPress: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val theme = AntTheme.current
    val accent = color ?: when (tone) {
        TagTone.Default -> theme.colorTextParagraph
        TagTone.Primary -> theme.brandPrimary
        TagTone.Success -> theme.brandSuccess
        TagTone.Warning -> theme.brandWarning
        TagTone.Danger -> theme.brandError
    }
    val outline = fill == TagFill.Outline
    val background = backgroundColor ?: if (outline) Color.Transparent else accent
    val foreground = textColor ?: if (outline) accent else Color.White
    val shape = if (round) RoundedCornerShape(percent = 50) else RoundedCornerShape(radius)
    val press = if (onPress == null) Modifier else Modifier.clickable(onClick = onPress)
    Box(
        modifier.clip(shape).background(background).border(1.dp, borderColor ?: accent, shape)
            .then(press).heightIn(min = with(LocalDensity.current) { 11.sp.toDp() } + 6.dp)
            .padding(horizontal = 5.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        ProvideAntTextStyle(TextStyle(fontSize = 11.sp, lineHeight = 11.sp, color = foreground), content)
    }
}

@Composable
private fun SelectableTag(
    text: String,
    modifier: Modifier,
    disabled: Boolean,
    selected: Boolean,
    closable: Boolean,
    small: Boolean,
    onChange: ((Boolean) -> Unit)?,
    onClose: () -> Unit,
    afterClose: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val theme = AntTheme.current
    var isSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) { isSelected = selected }
    var closed by remember { mutableStateOf(false) }
    if (closed) return

    val active = isSelected && !disabled && !small && !closable
    val (bg, border, color) = when {
        disabled -> Triple(theme.fillDisabled, theme.fillDisabled, theme.colorTextDisabled)
        active -> Triple(theme.fillBase, theme.brandPrimary, theme.colorLink)
        else -> Triple(theme.fillBase, theme.borderColorBase, theme.colorTextCaption)
    }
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
                    onLongClick = { if (!disabled) onLongPress?.invoke() },
                    onClick = {
                        if (!disabled) {
                            isSelected = !isSelected
                            onChange?.invoke(isSelected)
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
