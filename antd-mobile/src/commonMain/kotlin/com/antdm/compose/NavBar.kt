package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

/** Ant Design Mobile's centered top bar. Place it above the scrolling content to pin it. */
@Composable
fun NavBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backgroundColor: Color = AntTheme.current.fillBase,
    safeArea: Boolean = false,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    left: (@Composable () -> Unit)? = null,
    right: (@Composable () -> Unit)? = null,
    showBackIcon: Boolean = true,
    backIcon: (@Composable () -> Unit)? = null,
    height: Dp = 45.dp,
    borderBottom: Dp = 0.dp,
    borderColor: Color = AntTheme.current.borderColorBase,
) {
    val theme = AntTheme.current
    val lineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    val sideStyle = TextStyle(color = theme.colorTextBase, fontSize = 15.sp)
    Layout(
        modifier = modifier.fillMaxWidth().background(backgroundColor)
            .then(if (safeArea) Modifier.statusBarsPadding() else Modifier)
            .height(height)
            .sideBorders(borderColor, bottom = borderBottom)
            .padding(horizontal = 12.dp),
        content = {
            Row(Modifier.clipToBounds(), verticalAlignment = Alignment.CenterVertically) {
                ProvideAntTextStyle(sideStyle) {
                    if (onBack != null || backLabel != null || backIcon != null) {
                        val action = if (onBack != null) {
                            Modifier.clickable(role = Role.Button, onClickLabel = "Back", onClick = onBack)
                        } else Modifier
                        Row(
                            Modifier.padding(end = 16.dp).then(action).padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (showBackIcon) {
                                Box(Modifier.padding(end = 4.dp).offset(y = (-0.5).dp)) {
                                    (backIcon ?: LocalAntIcons.current.navBarBack)?.invoke() ?: Icon(MobileIcon.LeftOutline)
                                }
                            }
                            backLabel?.let { Text(it, maxLines = 1) }
                        }
                    }
                    left?.invoke()
                }
            }
            Column(
                Modifier.padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    title, Modifier.semantics { heading() },
                    style = TextStyle(
                        color = theme.colorTextBase, fontSize = 18.sp, lineHeight = 26.sp,
                        lineHeightStyle = lineHeight, textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
                subtitle?.let {
                    Text(
                        it,
                        style = TextStyle(
                            color = theme.colorTextBase, fontSize = 12.sp, lineHeight = 17.sp,
                            lineHeightStyle = lineHeight,
                        ),
                        maxLines = 1,
                    )
                }
            }
            Box(Modifier.clipToBounds(), contentAlignment = Alignment.CenterEnd) {
                ProvideAntTextStyle(TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeBase)) {
                    right?.invoke()
                }
            }
        },
    ) { (leftSlot, titleSlot, rightSlot), constraints ->
        val heightPx = constraints.maxHeight
        val leftNatural = leftSlot.maxIntrinsicWidth(heightPx)
        val rightNatural = rightSlot.maxIntrinsicWidth(heightPx)
        val titleNatural = titleSlot.maxIntrinsicWidth(heightPx)
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else
            (leftNatural + titleNatural + rightNatural).coerceAtLeast(constraints.minWidth)
        // The title takes its intrinsic width. The two flex sides split the remainder,
        // with each side retaining enough space for its own controls where possible.
        val leftMin = leftNatural.coerceAtMost(width)
        val rightMin = rightNatural.coerceAtMost(width - leftMin)
        val titleWidth = titleNatural.coerceAtMost(width - leftMin - rightMin)
        val remaining = width - titleWidth
        val leftWidth = (remaining / 2).coerceIn(leftMin, remaining - rightMin)
        val rightWidth = remaining - leftWidth
        fun measure(slot: androidx.compose.ui.layout.Measurable, slotWidth: Int) =
            slot.measure(Constraints(minWidth = slotWidth, maxWidth = slotWidth, maxHeight = heightPx))
        val leftPlaceable = measure(leftSlot, leftWidth)
        val titlePlaceable = measure(titleSlot, titleWidth)
        val rightPlaceable = measure(rightSlot, rightWidth)
        layout(width, heightPx) {
            leftPlaceable.placeRelative(0, (heightPx - leftPlaceable.height) / 2)
            titlePlaceable.placeRelative(leftWidth, (heightPx - titlePlaceable.height) / 2)
            rightPlaceable.placeRelative(leftWidth + titleWidth, (heightPx - rightPlaceable.height) / 2)
        }
    }
}
