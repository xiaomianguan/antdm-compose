package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/** A 10dp dot badge for a tab. */
object TabBarBadgeDot

data class TabBarItem(
    val title: String,
    val selected: Boolean = false,
    val icon: (@Composable (Color) -> Unit)? = null,
    val selectedIcon: (@Composable (Color) -> Unit)? = null,
    val badge: Any? = null,
    val onPress: () -> Unit = {},
    val accessibilityLabel: String? = null,
    val content: @Composable () -> Unit = {},
)

/** Bottom navigation with one visible page. The last selected item determines the page.
 * Supply [pageContent] when the app manages its own page state and rendering.
 */
@Composable
fun TabBar(
    items: kotlin.collections.List<TabBarItem>,
    modifier: Modifier = Modifier,
    barTintColor: Color = AntTheme.current.fillBase,
    tintColor: Color = AntTheme.current.brandPrimary,
    unselectedTintColor: Color = AntTheme.current.colorTextParagraph,
    safeArea: Boolean = false,
    pageContent: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val selected = items.indexOfLast { it.selected }.coerceAtLeast(0)
    Column(modifier.fillMaxSize().background(barTintColor)) {
        Box(Modifier.weight(1f).fillMaxWidth().background(theme.fillBase)) {
            if (pageContent != null) pageContent()
            else key(selected) { items.getOrNull(selected)?.content?.invoke() }
        }
        TabBarStrip(items, barTintColor = barTintColor, tintColor = tintColor, unselectedTintColor = unselectedTintColor, safeArea = safeArea)
    }
}

/** Navigation strip for apps that manage the destination separately. */
@Composable
fun TabBarStrip(
    items: kotlin.collections.List<TabBarItem>,
    modifier: Modifier = Modifier,
    barTintColor: Color = AntTheme.current.fillBase,
    tintColor: Color = AntTheme.current.brandPrimary,
    unselectedTintColor: Color = AntTheme.current.colorTextParagraph,
    safeArea: Boolean = false,
) {
    val theme = AntTheme.current
    val selected = items.indexOfLast { it.selected }.coerceAtLeast(0)
    val rowHeight = if (items.any { it.title.isNotEmpty() && (it.icon != null || it.selectedIcon != null) }) {
        maxOf(theme.tabBarHeight, 49.dp)
    } else theme.tabBarHeight
    Column(modifier.fillMaxWidth().background(barTintColor)) {
        Row(Modifier.fillMaxWidth().height(rowHeight).selectableGroup()) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                val color = if (active) tintColor else unselectedTintColor
                val icon = if (active) item.selectedIcon ?: item.icon else item.icon
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .then(item.accessibilityLabel?.let { label ->
                            Modifier.semantics { contentDescription = label }
                        } ?: Modifier)
                        .selectable(active, interactionSource = null, indication = null, role = Role.Tab, onClick = item.onPress)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    if (icon != null) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            ProvideAntTextStyle(TextStyle(color = color, fontSize = 24.sp)) { icon(color) }
                            TabBadge(item.badge, Modifier.align(Alignment.TopEnd), top = 6.dp)
                        }
                    }
                    if (item.title.isNotEmpty()) {
                        Box(Modifier.padding(top = if (icon == null) 0.dp else 2.dp)) {
                            Text(
                                item.title,
                                style = TextStyle(
                                    color = color, fontSize = 10.sp, lineHeight = 15.sp,
                                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                                ),
                                maxLines = 1,
                            )
                            if (icon == null) TabBadge(item.badge, Modifier.align(Alignment.TopEnd), top = (-2).dp, right = (-2).dp)
                        }
                    }
                }
            }
        }
        if (safeArea) SafeArea(SafeAreaPosition.Bottom)
    }
}

@Composable
private fun TabBadge(
    badge: Any?,
    modifier: Modifier,
    top: Dp,
    right: Dp = 0.dp,
) {
    if (badge == null || badge == "" || badge == false) return
    val theme = AntTheme.current
    val dot = badge === TabBarBadgeDot
    Box(
        modifier.wrapContentSize(unbounded = true, align = Alignment.TopEnd)
            .layout { measurable, constraints ->
                val mark = measurable.measure(constraints)
                layout(0, 0) {
                    mark.placeRelative(-mark.width / 2 - right.roundToPx(), top.roundToPx() - mark.height / 2)
                }
            }
            .then(if (dot) Modifier.size(10.dp) else Modifier.heightIn(min = 14.dp).widthIn(min = 8.dp))
            .background(theme.brandError, CircleShape)
            .then(if (dot) Modifier else Modifier.padding(horizontal = 4.dp, vertical = 1.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (!dot) Text(
            badge.toString(),
            style = TextStyle(
                color = theme.colorTextBaseInverse, fontSize = 9.sp, lineHeight = 12.sp,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
            ),
            maxLines = 1,
        )
    }
}
