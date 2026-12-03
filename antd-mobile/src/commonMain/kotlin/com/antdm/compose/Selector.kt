package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

data class SelectorOption<T : Any>(
    val value: T,
    val label: String,
    val description: String? = null,
    val disabled: Boolean = false,
)

data class SelectorStyle(
    val radius: Dp = 2.dp,
    val padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    val border: BorderStroke? = null,
    val checkedBorder: BorderStroke? = null,
    val background: Color? = null,
    val checkedBackground: Color? = null,
    val textColor: Color? = null,
    val checkedTextColor: Color? = null,
    val horizontalGap: Dp? = null,
    val verticalGap: Dp? = null,
)

/**
 * A single- or multiple-selection group with optional equal-width columns.
 * [onChangeWithOptions] receives the selected options in their original display order.
 */
@Composable
fun <T : Any> Selector(
    options: kotlin.collections.List<SelectorOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    multiple: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    columns: Int? = null,
    showCheckMark: Boolean = true,
    style: SelectorStyle = SelectorStyle(),
    onChangeWithOptions: ((kotlin.collections.List<T>, kotlin.collections.List<SelectorOption<T>>) -> Unit)? = null,
    onChange: (kotlin.collections.List<T>) -> Unit = {},
) {
    var selection by remember { mutableStateOf(defaultValue) }
    val selected = value ?: selection
    val group = if (multiple) modifier else modifier.selectableGroup()
    val item: @Composable (SelectorOption<T>, Modifier) -> Unit = { option, itemModifier ->
        val active = option.value in selected
        SelectorTile(option, active, !disabled && !option.disabled, multiple, showCheckMark, style, itemModifier) {
            val next = when {
                active && multiple -> selected.filterNot { it == option.value }
                active -> emptyList()
                multiple -> selected + option.value
                else -> listOf(option.value)
            }
            if (value == null) selection = next
            onChange(next)
            onChangeWithOptions?.invoke(next, options.filter { it.value in next })
        }
    }

    if (columns == null || columns < 1) {
        Space(group, wrap = true, horizontalGap = 12.dp, verticalGap = 12.dp) {
            options.forEach { item(it, Modifier) }
        }
    } else {
        val horizontal = style.horizontalGap ?: 8.dp
        val vertical = style.verticalGap ?: 8.dp
        BoxWithConstraints(group.fillMaxWidth()) {
            val width = ((maxWidth - horizontal * (columns - 1)) / columns).coerceAtLeast(0.dp)
            Column(verticalArrangement = Arrangement.spacedBy(vertical)) {
                options.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(horizontal)) {
                        row.forEach { item(it, Modifier.width(width)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorTile(
    option: SelectorOption<*>,
    active: Boolean,
    enabled: Boolean,
    multiple: Boolean,
    showCheckMark: Boolean,
    style: SelectorStyle,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val theme = AntTheme.current
    val textColor = if (active) style.checkedTextColor ?: theme.brandPrimary else style.textColor ?: theme.colorTextBase
    val background = if (active) style.checkedBackground ?: theme.fillSelection else style.background ?: theme.fillGrey
    val border = if (active) style.checkedBorder else style.border
    val shape = RoundedCornerShape(style.radius)
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(background)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .selectable(
                selected = active,
                enabled = enabled,
                role = if (multiple) Role.Checkbox else Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.padding(border?.width ?: 0.dp).padding(style.padding), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                option.label,
                style = TextStyle(
                    color = textColor, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                ),
            )
            option.description?.let {
                Text(it, style = TextStyle(color = theme.colorTextCaption, fontSize = 13.sp, lineHeight = 18.2.sp, textAlign = TextAlign.Center,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)))
            }
        }
        if (active && showCheckMark) {
            Canvas(Modifier.align(Alignment.BottomEnd).size(width = 20.dp, height = 16.dp)) {
                val (width, height) = size
                drawPath(
                    Path().apply {
                        moveTo(width, 0f)
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    },
                    theme.brandPrimary,
                )
                val x = width / 20
                val y = height / 16
                val start = Offset(11.08f * x, 11.40f * y)
                val center = Offset(12.83f * x, 13.15f * y)
                val end = Offset(17.21f * x, 8.78f * y)
                drawLine(theme.colorTextBaseInverse, start, center, 1.38.dp.toPx(), StrokeCap.Round)
                drawLine(theme.colorTextBaseInverse, center, end, 1.38.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}
