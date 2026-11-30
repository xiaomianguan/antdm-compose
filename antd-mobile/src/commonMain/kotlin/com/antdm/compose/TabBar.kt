package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

data class TabBarItem(
    val title: String,
    val selected: Boolean = false,
    val icon: (@Composable (Color) -> Unit)? = null,
    val selectedIcon: (@Composable (Color) -> Unit)? = null,
    val badge: Any? = null,
    val onPress: () -> Unit = {},
    val content: @Composable () -> Unit,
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
    unselectedTintColor: Color = Color(0xFF888888),
    pageContent: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val selected = items.indexOfLast { it.selected }.coerceAtLeast(0)
    Column(modifier.fillMaxSize().background(barTintColor)) {
        Box(Modifier.weight(1f).fillMaxWidth().background(theme.fillBase)) {
            if (pageContent != null) pageContent()
            else key(selected) { items.getOrNull(selected)?.content?.invoke() }
        }
        Row(
            Modifier.fillMaxWidth().height(theme.tabBarHeight)
                .sideBorders(theme.borderColorBase, top = theme.borderWidthMd).selectableGroup(),
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                val color = if (active) tintColor else unselectedTintColor
                val icon = if (active) item.selectedIcon ?: item.icon else item.icon
                Column(
                    Modifier.weight(1f).height(theme.tabBarHeight)
                        .selectable(active, interactionSource = null, indication = null, role = Role.Tab, onClick = item.onPress),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Box {
                        icon?.invoke(color)
                        val badge = item.badge
                        if (badge != null && badge != "" && !(badge is Number && badge.toDouble() == 0.0)) {
                            Box(
                                Modifier.align(Alignment.TopEnd).offset(x = 18.dp)
                                    .widthIn(min = 20.dp).height(20.dp)
                                    .background(theme.brandImportant, CircleShape).padding(horizontal = theme.hSpacingSm),
                                contentAlignment = Alignment.Center,
                            ) { Text(badge.toString(), style = TextStyle(color = Color.White)) }
                        }
                    }
                    Text(item.title, Modifier.padding(top = 2.dp), style = TextStyle(color = color, fontSize = theme.fontSizeIcontext))
                }
            }
        }
    }
}
