package com.antdm.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

data class SegmentedOption<T : Any>(
    val value: T,
    val label: String? = value.toString(),
    val disabled: Boolean = false,
    val icon: (@Composable (Color) -> Unit)? = null,
    val labelContent: (@Composable () -> Unit)? = null,
)

/** The strip and item colors exposed by the web Segmented component. */
data class SegmentedColors(
    val background: Color? = null,
    val item: Color? = null,
    val selectedBackground: Color? = null,
    val selectedItem: Color? = null,
    val disabledItem: Color? = null,
)

private val SegmentedEasing = CubicBezierEasing(0.645f, 0.045f, 0.355f, 1f)
private val SegmentedShape = RoundedCornerShape(2.dp)
private val SegmentedShadow = Modifier
    .dropShadow(SegmentedShape, Shadow(radius = 4.dp, spread = (-2).dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = 0.05f)))
    .dropShadow(SegmentedShape, Shadow(radius = 2.dp, spread = (-1).dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = 0.07f)))
    .dropShadow(SegmentedShape, Shadow(radius = 0.5.dp, color = Color.Black.copy(alpha = 0.08f)))

/** A single-selection strip with a sliding indicator. Supply [value] to own its selection. */
@Composable
fun <T : Any> Segmented(
    options: kotlin.collections.List<SegmentedOption<T>>,
    modifier: Modifier = Modifier,
    value: T? = null,
    defaultValue: T? = null,
    block: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    colors: SegmentedColors = SegmentedColors(),
    onChange: (T) -> Unit = {},
) {
    val theme = AntTheme.current
    var selection by remember { mutableStateOf(defaultValue ?: options.firstOrNull()?.value) }
    val selected = value ?: selection?.takeIf { old -> options.any { it.value == old } } ?: options.firstOrNull()?.value
    val bounds = remember { mutableStateMapOf<T, IntOffset>() }
    val optionKeys = options.mapTo(mutableSetOf()) { it.value }
    SideEffect { bounds.keys.retainAll(optionKeys) }
    val target = bounds[selected]
    val density = LocalDensity.current
    Box(
        modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)
            .background(colors.background ?: theme.fillGrey, SegmentedShape).padding(2.dp).selectableGroup(),
    ) {
        if (target != null) {
            val x by animateDpAsState(with(density) { target.x.toDp() }, tween(300, easing = SegmentedEasing), label = "Segment offset")
            val width by animateDpAsState(with(density) { target.y.toDp() }, tween(300, easing = SegmentedEasing), label = "Segment width")
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier.absoluteOffset { IntOffset(x.roundToPx(), 0) }.width(width)
                        .fillMaxHeight().then(SegmentedShadow)
                        .background(colors.selectedBackground ?: theme.fillBase, SegmentedShape),
                )
            }
        }
        Row(Modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)) {
            for (option in options) key(option.value) {
                val active = option.value == selected
                val enabled = !disabled && !option.disabled
                val color by animateColorAsState(
                    when {
                        !enabled -> colors.disabledItem ?: theme.colorTextCaption
                        active -> colors.selectedItem ?: theme.colorTextBase
                        else -> colors.item ?: theme.colorTextParagraph
                    },
                    tween(300, easing = SegmentedEasing),
                    label = "Segment text",
                )
                val label = option.label
                val style = TextStyle(
                    color = color, fontSize = theme.fontSizeBase, lineHeight = 28.sp,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                )
                Row(
                    Modifier.then(if (block) Modifier.weight(1f) else Modifier)
                        .onGloballyPositioned { coordinates ->
                            val measured = IntOffset(coordinates.positionInParent().x.roundToInt(), coordinates.size.width)
                            if (bounds[option.value] != measured) bounds[option.value] = measured
                        }
                        .selectable(active, enabled = enabled, role = Role.RadioButton, interactionSource = null, indication = null) {
                            if (!active) {
                                if (value == null) selection = option.value
                                onChange(option.value)
                            }
                        }
                        .then(if (label == null && option.labelContent == null) {
                            Modifier.semantics { contentDescription = option.value.toString() }
                        } else Modifier)
                        .heightIn(min = 28.dp).padding(horizontal = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    option.icon?.invoke(color)
                    if (option.labelContent != null) {
                        ProvideAntTextStyle(style) { option.labelContent.invoke() }
                    } else if (label != null) {
                        Text(label, style = style, maxLines = 1)
                    }
                }
            }
        }
    }
}
