package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.theme.hexAlpha

enum class ButtonType { Default, Primary, Ghost, Warning }
enum class ButtonSize { Large, Small }

/**
 * Press feedback of a [Button] (RN `activeStyle`). [backgroundColor] tints the underlay,
 * [textColor] overrides the label color while pressed.
 */
@Immutable
data class ButtonActiveStyle(val backgroundColor: Color? = null, val textColor: Color? = null)

/**
 * Port of RN `Button`.
 *
 * @param activeStyle press feedback; `null` reproduces `activeStyle={false}` (no feedback).
 *   [ButtonDefaults.ActiveStyle] uses the per-type highlight from the theme.
 * @param underlayColor pressed underlay color, like RN `underlayColor`.
 * @param backgroundColor / [borderColor] override the wrapper colors (RN `style`).
 * @param textStyle merged over the label style (RN `styles.rawText`).
 */
@Composable
fun Button(
    onPress: () -> Unit = {},
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.Default,
    size: ButtonSize = ButtonSize.Large,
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
    content: @Composable RowScope.() -> Unit,
) {
    val theme = AntTheme.current
    val press = rememberPressState(onPressIn, onPressOut)
    val pressed = press.pressed
    val feedback = activeStyle != null && pressed

    // ---- wrapper (RN wrapperStyle + size + type + disabled) ----
    var bg: Color
    var border: Color
    var wrapperAlpha = 1f
    when (type) {
        ButtonType.Default -> { bg = theme.fillBase; border = theme.borderColorBase }
        ButtonType.Primary -> { bg = theme.primaryButtonFill; border = theme.primaryButtonFill }
        ButtonType.Ghost -> { bg = Color.Transparent; border = theme.ghostButtonColor }
        ButtonType.Warning -> { bg = theme.warningButtonFill; border = theme.warningButtonFill }
    }
    if (disabled) {
        when (type) {
            ButtonType.Default -> { bg = theme.fillDisabled; border = theme.fillDisabled }
            ButtonType.Primary, ButtonType.Warning -> wrapperAlpha = 0.4f
            ButtonType.Ghost -> border = theme.colorTextBase.hexAlpha(0x1A)
        }
    }
    backgroundColor?.let { bg = it }
    borderColor?.let { border = it }

    // ---- underlay ----
    val underlayBg: Color = when {
        !pressed -> Color.Transparent
        underlayColor != null -> underlayColor
        activeStyle == null -> Color.Transparent
        activeStyle.backgroundColor != null && activeStyle !== ButtonDefaults.ActiveStyle -> activeStyle.backgroundColor
        else -> when (type) {
            ButtonType.Default -> theme.fillTap.hexAlpha(0x4D)
            ButtonType.Primary -> theme.primaryButtonFillTap.hexAlpha(0x4D)
            ButtonType.Ghost -> Color.Transparent
            ButtonType.Warning -> theme.warningButtonFillTap.hexAlpha(0x4D)
        }
    }

    // ---- text ----
    var textColor = when (type) {
        ButtonType.Default -> theme.colorTextBase
        ButtonType.Primary, ButtonType.Warning -> theme.colorTextBaseInverse
        ButtonType.Ghost -> theme.ghostButtonColor
    }
    if (disabled) {
        textColor = when (type) {
            ButtonType.Default -> theme.colorTextBase.hexAlpha(0x4D)
            ButtonType.Primary, ButtonType.Warning -> theme.colorTextBaseInverse.hexAlpha(0x99)
            ButtonType.Ghost -> theme.colorTextBase.hexAlpha(0x1A)
        }
    }
    var resolvedText = TextStyle(
        fontSize = if (size == ButtonSize.Large) theme.buttonFontSize else theme.buttonFontSizeSm,
        color = textColor,
    ).merge(textStyle)
    if (feedback) {
        val highlight = if (activeStyle !== ButtonDefaults.ActiveStyle) activeStyle.textColor else when (type) {
            ButtonType.Default -> theme.colorTextBase.hexAlpha(0x4D)
            ButtonType.Primary, ButtonType.Warning -> theme.colorTextBaseInverse.hexAlpha(0x4D)
            ButtonType.Ghost -> theme.ghostButtonFillTap
        }
        if (highlight != null) resolvedText = resolvedText.copy(color = highlight)
    }
    val indicatorColor = when {
        disabled -> textColor
        pressed && activeStyle != null -> when (type) {
            ButtonType.Default -> theme.colorTextBase.hexAlpha(0x4D)
            ButtonType.Primary, ButtonType.Warning -> theme.colorTextBaseInverse.hexAlpha(0x4D)
            ButtonType.Ghost -> theme.ghostButtonFillTap
        }
        else -> textColor
    }

    val shape = RoundedCornerShape(theme.radiusMd)
    Box(
        modifier
            .semantics { role = Role.Button }
            .alpha(wrapperAlpha)
            .height(if (size == ButtonSize.Large) theme.buttonHeight else theme.buttonHeightSm)
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, border, shape)
            .padding(1.dp)
            .rnPressable(press, enabled = !disabled, onLongPress = onLongPress, onPress = onPress),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Box(
            Modifier
                .background(underlayBg)
                .padding(horizontal = if (size == ButtonSize.Large) theme.hSpacingLg else theme.hSpacingSm),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                Modifier.fillMaxHeight(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (loading) {
                    Spinner(indicatorColor, 20.dp, Modifier.padding(end = theme.hSpacingMd))
                }
                ProvideAntTextStyle(resolvedText) {
                    // Icon children inherit size from their own defaults, like RN.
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
    size: ButtonSize = ButtonSize.Large,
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
) = Button(
    onPress, modifier, type, size, loading, disabled, activeStyle, underlayColor,
    backgroundColor, borderColor, textStyle, onPressIn, onPressOut, onLongPress,
) { Text(text) }

object ButtonDefaults {
    /** Theme-driven highlight (RN default when `activeStyle` is not given). */
    val ActiveStyle = ButtonActiveStyle()
}
