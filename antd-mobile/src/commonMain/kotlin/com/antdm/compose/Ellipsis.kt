package com.antdm.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import com.antdm.compose.theme.AntTheme

enum class EllipsisDirection { Start, End, Middle }

private const val InlineAction = "ellipsis-action"
private const val InlineObject = "\uFFFC"

/** Clamps text to [rows], reserving inline room for the expansion action when supplied. */
@Composable
fun Ellipsis(
    text: String,
    modifier: Modifier = Modifier,
    rows: Int = 1,
    direction: EllipsisDirection = EllipsisDirection.End,
    expandText: String? = null,
    collapseText: String? = null,
    defaultExpanded: Boolean = false,
    style: TextStyle = TextStyle.Default,
    expandIcon: (@Composable () -> Unit)? = null,
    collapseIcon: (@Composable () -> Unit)? = null,
    onContentClick: (() -> Unit)? = null,
    onExpand: (Boolean) -> Unit = {},
) {
    var expanded by remember(text) { mutableStateOf(defaultExpanded) }
    val lines = rows.coerceAtLeast(1)
    val resolved = currentTextStyle(style)
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val boundaries = remember(text) { graphemeBoundaries(text) }
    val actionStyle = resolved.copy(color = AntTheme.current.brandPrimary)
    val actionLabel = if (expanded) collapseText else expandText
    val actionIcon = if (expanded) collapseIcon else expandIcon
    val canClick = if (onContentClick == null) Modifier else Modifier.clickable(onClick = onContentClick)

    BoxWithConstraints(modifier.then(canClick)) {
        val width = constraints.maxWidth
        fun placeholder(label: String?, withIcon: Boolean): Placeholder? {
            if (label.isNullOrEmpty() && !withIcon) return null
            val labelSize = measurer.measure(label.orEmpty(), style = actionStyle, maxLines = 1, softWrap = false).size
            val iconSize = with(density) { if (withIcon) resolved.fontSize.toPx() else 0f }
            return with(density) {
                Placeholder(
                    (labelSize.width + iconSize).coerceIn(1f, width.coerceAtLeast(1).toFloat()).toSp(),
                    maxOf(labelSize.height.toFloat(), iconSize, 1f).toSp(),
                    PlaceholderVerticalAlign.TextCenter,
                )
            }
        }

        val expandPlaceholder = remember(expandText, expandIcon != null, resolved, measurer, density, width) {
            placeholder(expandText, expandIcon != null)
        }
        val visiblePlaceholder = if (!expanded) expandPlaceholder else remember(
            collapseText, collapseIcon != null, resolved, measurer, density, width,
        ) { placeholder(collapseText, collapseIcon != null) }

        val collapsed = remember(text, width, lines, direction, measurer, resolved, expandPlaceholder) {
            fun fits(candidate: AnnotatedString, slot: Int?): Boolean =
                !measurer.measure(
                    candidate, style = resolved, maxLines = lines, constraints = Constraints(maxWidth = width),
                    placeholders = if (slot != null && expandPlaceholder != null) {
                        listOf(AnnotatedString.Range(expandPlaceholder, slot, slot + 1))
                    } else emptyList(),
                ).hasVisualOverflow

            val full = buildAnnotatedString {
                append(text)
                if (expandPlaceholder != null) appendInlineContent(InlineAction, InlineObject)
            }
            if (fits(full, if (expandPlaceholder != null) text.length else null)) null
            else {
                val count = boundaries.lastIndex
                fun candidate(kept: Int): Pair<AnnotatedString, Int?> {
                    var slot: Int? = null
                    val result = buildAnnotatedString {
                        val left = when (direction) {
                            EllipsisDirection.Start -> 0
                            EllipsisDirection.End -> kept
                            EllipsisDirection.Middle -> (kept + 1) / 2
                        }
                        append(text.substring(0, boundaries[left]))
                        if (direction != EllipsisDirection.Start || expandPlaceholder == null) append("...")
                        if (expandPlaceholder != null) {
                            slot = length
                            appendInlineContent(InlineAction, InlineObject)
                        }
                        if (direction == EllipsisDirection.Middle ||
                            direction == EllipsisDirection.Start && expandPlaceholder != null
                        ) append("...")
                        if (direction != EllipsisDirection.End) append(text.substring(boundaries[count - kept + left]))
                    }
                    return result to slot
                }

                var low = 0
                var high = count
                while (low < high) {
                    val middle = low + (high - low + 1) / 2
                    val (value, slot) = candidate(middle)
                    if (fits(value, slot)) low = middle else high = middle - 1
                }
                val (value, slot) = candidate(low)
                if (fits(value, slot)) value
                else if (expandPlaceholder != null) buildAnnotatedString { appendInlineContent(InlineAction, InlineObject) }
                else AnnotatedString("...")
            }
        }

        val output = if (!expanded && collapsed != null) collapsed else buildAnnotatedString {
            append(text)
            if (expanded && collapsed != null && visiblePlaceholder != null) appendInlineContent(InlineAction, InlineObject)
        }
        val inline = if (visiblePlaceholder == null) emptyMap() else mapOf(
            InlineAction to InlineTextContent(visiblePlaceholder) {
                Row(
                    Modifier.clickable(role = Role.Button, onClickLabel = actionLabel) {
                        expanded = !expanded
                        onExpand(expanded)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!actionLabel.isNullOrEmpty()) Text(actionLabel, style = actionStyle, maxLines = 1, softWrap = false)
                    if (actionIcon != null) {
                        val size = with(density) { resolved.fontSize.toDp() }
                        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
                            actionIcon()
                        }
                    }
                }
            },
        )
        Text(output, style = resolved, maxLines = if (expanded) Int.MAX_VALUE else lines, inlineContent = inline)
    }
}

/** UTF-16 boundaries for visible characters, including combining marks and joined emoji. */
internal fun graphemeBoundaries(value: String): IntArray {
    val result = mutableListOf(0)
    var i = 0
    var previous = -1
    var regionalCount = 0
    while (i < value.length) {
        val first = value[i]
        val paired = first.isHighSurrogate() && i + 1 < value.length && value[i + 1].isLowSurrogate()
        val point = if (paired) 0x10000 + ((first.code - 0xD800) shl 10) + value[i + 1].code - 0xDC00 else first.code
        val regional = point in 0x1F1E6..0x1F1FF
        val attached = previous == 0x200D || point == 0x200D || point in 0x1F3FB..0x1F3FF ||
            point in 0xE0020..0xE007F || point in 0xE0100..0xE01EF ||
            first.category in combiningCategories || regional && regionalCount % 2 == 1 ||
            previous == 13 && point == 10
        if (i > 0 && !attached) result.add(i)
        regionalCount = if (regional) regionalCount + 1 else 0
        previous = point
        i += if (paired) 2 else 1
    }
    if (i > 0) result.add(i)
    return result.toIntArray()
}

private val combiningCategories = setOf(
    CharCategory.NON_SPACING_MARK, CharCategory.COMBINING_SPACING_MARK, CharCategory.ENCLOSING_MARK,
)
