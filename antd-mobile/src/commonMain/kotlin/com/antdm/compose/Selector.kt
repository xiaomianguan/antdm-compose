package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

data class SelectorOption<T : Any>(
    val value: T,
    val label: String,
    val description: String? = null,
    val disabled: Boolean = false,
)

/** A single- or multiple-selection group with optional equal-width columns. */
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
    onChange: (kotlin.collections.List<T>) -> Unit = {},
) {
    var selection by remember { mutableStateOf(defaultValue) }
    val selected = value ?: selection
    val group = if (multiple) modifier else modifier.selectableGroup()
    val item: @Composable (SelectorOption<T>, Modifier) -> Unit = { option, itemModifier ->
        val active = option.value in selected
        SelectorTile(option, active, !disabled && !option.disabled, multiple, showCheckMark, itemModifier) {
            val next = when {
                active && multiple -> selected.filterNot { it == option.value }
                active -> emptyList()
                multiple -> selected + option.value
                else -> listOf(option.value)
            }
            if (value == null) selection = next
            onChange(next)
        }
    }

    if (columns == null || columns < 1) {
        Space(group, wrap = true, horizontalGap = 12.dp, verticalGap = 12.dp) {
            options.forEach { item(it, Modifier) }
        }
    } else {
        val columnCount = columns.coerceAtMost(options.size.coerceAtLeast(1))
        Column(group.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.chunked(columnCount).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item(it, Modifier.weight(1f)) }
                    repeat(columnCount - row.size) { Spacer(Modifier.weight(1f)) }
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
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val theme = AntTheme.current
    val textColor = if (active) theme.brandPrimary else theme.colorTextBase
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(2.dp))
            .background(if (active) theme.fillSelection else theme.fillGrey)
            .selectable(
                selected = active,
                enabled = enabled,
                role = if (multiple) Role.Checkbox else Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(option.label, style = TextStyle(color = textColor, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center))
            option.description?.let {
                Text(it, style = TextStyle(color = theme.colorTextCaption, textAlign = TextAlign.Center))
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
                val start = Offset(width * 0.55f, height * 0.68f)
                val center = Offset(width * 0.66f, height * 0.81f)
                val end = Offset(width * 0.88f, height * 0.49f)
                drawLine(theme.colorTextBaseInverse, start, center, 1.dp.toPx(), StrokeCap.Round)
                drawLine(theme.colorTextBaseInverse, center, end, 1.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}
