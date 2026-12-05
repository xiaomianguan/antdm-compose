package com.antdm.compose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

enum class ButtonType { Default, Primary, Success, Warning, Danger, Ghost }
enum class ButtonSize { Mini, Small, Middle, Large }
enum class ButtonFill { Solid, Outline, None }
enum class ButtonShape { Default, Rounded, Rectangular }

@Immutable
data class ButtonActiveStyle(val backgroundColor: Color? = null, val textColor: Color? = null)

/** Ant Design Mobile button with independent color, fill, size and shape. */
@Composable
fun Button(
    onPress: () -> Unit = {},
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.Default,
    size: ButtonSize = ButtonSize.Middle,
    loading: Boolean = false,
    disabled: Boolean = false,
    activeStyle: ButtonActiveStyle? = ButtonDefaults.ActiveStyle,
    underlayColor: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    textStyle: TextStyle = TextStyle.Default,
    onPressIn: (() -> Unit)? = null,
    onPressOut: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    fill: ButtonFill = if (type == ButtonType.Ghost) ButtonFill.Outline else ButtonFill.Solid,
    shape: ButtonShape = ButtonShape.Default,
    block: Boolean = false,
    loadingText: String? = null,
    onPressAsync: (suspend () -> Unit)? = null,
    loadingIcon: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val theme = AntTheme.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf(false) }
    val isLoading = loading || pending
    val enabled = !disabled && !isLoading
    val opacity by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.4f,
        animationSpec = tween(150, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)),
        label = "Button opacity",
    )
    val press = rememberPressState(onPressIn, onPressOut)
    val color = when (type) {
        ButtonType.Default -> theme.colorTextBase
        ButtonType.Primary, ButtonType.Ghost -> theme.brandPrimary
        ButtonType.Success -> theme.brandSuccess
        ButtonType.Warning -> theme.brandWarning
        ButtonType.Danger -> theme.brandError
    }
    val solid = fill == ButtonFill.Solid
    val neutral = type == ButtonType.Default
    val background = backgroundColor ?: when {
        !solid -> Color.Transparent
        neutral -> theme.fillBase
        else -> color
    }
    val border = borderColor ?: if (solid && neutral) theme.borderColorBase else color
    val radius = when (shape) {
        ButtonShape.Default -> theme.radiusSm
        ButtonShape.Rounded -> 1000.dp
        ButtonShape.Rectangular -> 0.dp
    }
    val outline = RoundedCornerShape(radius)
    val (font, vertical) = when (size) {
        ButtonSize.Mini -> theme.fontSizeBase to 3.dp
        ButtonSize.Small -> 15.sp to 3.dp
        ButtonSize.Middle -> 17.sp to 7.dp
        ButtonSize.Large -> 18.sp to 11.dp
    }
    val horizontal = if (size == ButtonSize.Mini && shape == ButtonShape.Rounded) 9.dp else 12.dp
    val stroke = if (fill == ButtonFill.None) 0.dp else 1.dp
    val tint = if (enabled && press.pressed) {
        underlayColor ?: activeStyle?.let { it.backgroundColor ?: Color.Black.copy(alpha = 0.08f) }
    } else null
    val foreground = if (solid && !neutral) theme.colorTextBaseInverse else color
    val style = TextStyle(
        fontSize = font, lineHeight = font * 1.4f, color = foreground,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    ).merge(textStyle)
    val pressedText = if (enabled && press.pressed) activeStyle?.textColor else null
    val lineHeight = with(LocalDensity.current) { (font * 1.4f).toDp() }

    Box(
        modifier
            .then(if (block) Modifier.fillMaxWidth() else Modifier)
            .semantics {
                role = Role.Button
                if (isLoading) loadingText?.let { stateDescription = it }
            }
            .alpha(opacity)
            .clip(outline)
            .background(background)
            .then(if (stroke > 0.dp) Modifier.border(stroke, border, outline) else Modifier)
            .drawWithContent {
                drawContent()
                tint?.let { drawRect(it) }
            }
            .rnPressable(press, enabled = enabled, onLongPress = onLongPress) {
                if (onPressAsync == null) {
                    onPress()
                } else if (!pending) {
                    pending = true
                    scope.launch {
                        try {
                            onPressAsync()
                        } finally {
                            pending = false
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Row(
            Modifier.padding(
                horizontal = horizontal + stroke, vertical = (LocalButtonVerticalPadding.current ?: vertical) + stroke,
            ).then(if (isLoading) Modifier.heightIn(min = lineHeight) else Modifier),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProvideAntTextStyle(if (pressedText == null) style else style.copy(color = pressedText)) {
                if (isLoading) {
                    if (loadingIcon != null) loadingIcon()
                    else DotLoading(color = foreground.copy(alpha = 0.6f), height = font.value.dp)
                    loadingText?.let { Text(it) }
                } else {
                    content()
                }
            }
        }
    }
}

/** Convenience overload for a text label: `<Button>label</Button>`. */
@Composable
fun Button(
    text: String,
    onPress: () -> Unit = {},
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.Default,
    size: ButtonSize = ButtonSize.Middle,
    loading: Boolean = false,
    disabled: Boolean = false,
    activeStyle: ButtonActiveStyle? = ButtonDefaults.ActiveStyle,
    underlayColor: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    textStyle: TextStyle = TextStyle.Default,
    onPressIn: (() -> Unit)? = null,
    onPressOut: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    fill: ButtonFill = if (type == ButtonType.Ghost) ButtonFill.Outline else ButtonFill.Solid,
    shape: ButtonShape = ButtonShape.Default,
    block: Boolean = false,
    loadingText: String? = null,
    onPressAsync: (suspend () -> Unit)? = null,
    loadingIcon: (@Composable () -> Unit)? = null,
) = Button(
    onPress, modifier, type, size, loading, disabled, activeStyle, underlayColor,
    backgroundColor, borderColor, textStyle, onPressIn, onPressOut, onLongPress,
    fill = fill, shape = shape, block = block, loadingText = loadingText,
    onPressAsync = onPressAsync, loadingIcon = loadingIcon,
) { Text(text) }

/** A vertical padding that replaces the size's own (the centered Modal's link-style actions use none). */
internal val LocalButtonVerticalPadding = androidx.compose.runtime.staticCompositionLocalOf<androidx.compose.ui.unit.Dp?> { null }

object ButtonDefaults {
    /** Theme-driven press feedback. */
    val ActiveStyle = ButtonActiveStyle()
}
