package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class Tab(val title: String, val key: String? = null)
enum class TabsBarPosition { Top, Bottom }
enum class TabsDirection { Horizontal, Vertical }

class TabsBarState internal constructor(
    val tabs: kotlin.collections.List<Tab>,
    val activeTab: Int,
    val select: (Int) -> Unit,
)

/** Paged content with a scrollable or custom tab strip. [page] is a zero-based controlled index. */
@Composable
fun Tabs(
    tabs: kotlin.collections.List<Tab>,
    modifier: Modifier = Modifier,
    page: Int? = null,
    initialPage: Int = 0,
    tabBarPosition: TabsBarPosition = TabsBarPosition.Top,
    direction: TabsDirection = TabsDirection.Horizontal,
    swipeable: Boolean = true,
    animated: Boolean = true,
    prerenderingSiblingsNumber: Int = 1,
    destroyInactiveTab: Boolean = false,
    showTabBar: Boolean = true,
    tabBarPageSize: Int = 5,
    tabBarBackgroundColor: Color = AntTheme.current.fillBase,
    tabBarActiveTextColor: Color = AntTheme.current.brandPrimary,
    tabBarInactiveTextColor: Color = AntTheme.current.colorTextBase,
    tabBarTextStyle: TextStyle = TextStyle.Default,
    renderTab: (@Composable (Tab) -> Unit)? = null,
    renderUnderline: (@Composable () -> Unit)? = null,
    renderTabBar: (@Composable (TabsBarState) -> Unit)? = null,
    onChange: (Tab, Int) -> Unit = { _, _ -> },
    onTabClick: (Tab, Int) -> Unit = { _, _ -> },
    content: @Composable (Tab, Int) -> Unit,
) {
    if (tabs.isEmpty()) return
    val controlled = page?.coerceIn(tabs.indices)
    val pager = rememberPagerState(initialPage = controlled ?: initialPage.coerceIn(tabs.indices)) { tabs.size }
    val scope = rememberCoroutineScope()
    val savedPages = rememberSaveableStateHolder()
    val latestTabs by rememberUpdatedState(tabs)
    val latestControlled by rememberUpdatedState(controlled)
    val latestChange by rememberUpdatedState(onChange)
    val latestAnimation by rememberUpdatedState(animated)
    val reported = remember(pager) { intArrayOf(pager.settledPage) }

    LaunchedEffect(controlled, animated) {
        if (controlled != null && pager.settledPage != controlled) {
            reported[0] = controlled
            if (animated) pager.animateScrollToPage(controlled) else pager.scrollToPage(controlled)
        }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.distinctUntilChanged().collect { settled ->
            if (reported[0] != settled) {
                reported[0] = settled
                latestTabs.getOrNull(settled)?.let { latestChange(it, settled) }
                val target = latestControlled
                if (target != null && target != settled) {
                    withFrameNanos { }
                    if (latestControlled == target) {
                        reported[0] = target
                        if (latestAnimation) pager.animateScrollToPage(target) else pager.scrollToPage(target)
                    }
                }
            }
        }
    }

    val active = (controlled ?: pager.currentPage).coerceIn(tabs.indices)
    val bar = TabsBarState(tabs, active) { requested ->
        val tab = tabs.getOrNull(requested)
        if (tab != null) {
            onTabClick(tab, requested)
            if (requested != active) {
                if (controlled != null) onChange(tab, requested)
                else scope.launch {
                    if (animated) pager.animateScrollToPage(requested) else pager.scrollToPage(requested)
                }
            }
        }
    }

    @Composable
    fun renderBar() {
        if (!showTabBar) return
        if (renderTabBar != null) renderTabBar(bar)
        else DefaultTabsBar(bar, tabBarPosition, tabBarPageSize, tabBarBackgroundColor, tabBarActiveTextColor,
            tabBarInactiveTextColor, tabBarTextStyle, renderTab, renderUnderline, animated,
            pagePosition = { pager.currentPage + pager.currentPageOffsetFraction })
    }

    val pageContent: @Composable (Int) -> Unit = { index ->
        val tab = tabs[index]
        Box(Modifier.fillMaxSize()) {
            if (destroyInactiveTab) {
                if (index == active) content(tab, index)
            } else {
                savedPages.SaveableStateProvider(tab.key ?: index) { content(tab, index) }
            }
        }
    }
    Column(modifier.fillMaxSize()) {
        if (tabBarPosition == TabsBarPosition.Top) renderBar()
        val pagerModifier = Modifier.fillMaxWidth().weight(1f)
        val extra = if (destroyInactiveTab) 0 else prerenderingSiblingsNumber.coerceIn(0, tabs.lastIndex)
        if (direction == TabsDirection.Horizontal) {
            HorizontalPager(
                state = pager, modifier = pagerModifier, userScrollEnabled = swipeable,
                beyondViewportPageCount = extra, key = { tabs[it].key ?: it },
            ) { pageContent(it) }
        } else {
            VerticalPager(
                state = pager, modifier = pagerModifier, userScrollEnabled = swipeable,
                beyondViewportPageCount = extra, key = { tabs[it].key ?: it },
            ) { pageContent(it) }
        }
        if (tabBarPosition == TabsBarPosition.Bottom) renderBar()
    }
}

@Composable
private fun DefaultTabsBar(
    state: TabsBarState,
    position: TabsBarPosition,
    visibleItems: Int,
    backgroundColor: Color,
    activeColor: Color,
    inactiveColor: Color,
    textStyle: TextStyle,
    renderTab: (@Composable (Tab) -> Unit)?,
    renderUnderline: (@Composable () -> Unit)?,
    animated: Boolean,
    pagePosition: () -> Float,
) {
    val theme = AntTheme.current
    val line = hairlineWidth()
    val scroll = rememberLazyListState()
    val perScreen = visibleItems.coerceIn(1, state.tabs.size)
    LaunchedEffect(state.activeTab, perScreen, animated) {
        if (state.tabs.size > perScreen) {
            val first = (state.activeTab - perScreen / 2).coerceIn(0, state.tabs.size - perScreen)
            if (animated) scroll.animateScrollToItem(first) else scroll.scrollToItem(first)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().clipToBounds()) {
        val tabWidth = maxWidth / perScreen
        LazyRow(
            state = scroll,
            modifier = Modifier.fillMaxWidth().background(backgroundColor)
                .sideBorders(
                    theme.borderColorBase,
                    top = if (position == TabsBarPosition.Bottom) line else 0.dp,
                    bottom = if (position == TabsBarPosition.Top) line else 0.dp,
                ).selectableGroup(),
        ) {
            itemsIndexed(state.tabs, key = { index, tab -> tab.key ?: index }) { index, tab ->
                val active = state.activeTab == index
                Box(
                    Modifier.width(tabWidth).height(theme.tabsHeight)
                        .selectable(active, interactionSource = null, indication = null, role = Role.Tab) { state.select(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    val color = if (active) activeColor else inactiveColor
                    val style = TextStyle(color = color, fontSize = theme.tabsFontSizeHeading).merge(textStyle)
                    if (renderTab != null) ProvideAntTextStyle(style) { renderTab(tab) }
                    else Text(tab.title, style = style, maxLines = 1)

                }
            }
        }
        Box(
            Modifier.align(if (position == TabsBarPosition.Top) Alignment.BottomStart else Alignment.TopStart)
                .offset {
                    val positionInStrip = if (animated) pagePosition() else state.activeTab.toFloat()
                    val tabWidthPx = tabWidth.roundToPx()
                    IntOffset(
                        ((positionInStrip - scroll.firstVisibleItemIndex) * tabWidthPx).roundToInt() -
                            scroll.firstVisibleItemScrollOffset,
                        0,
                    )
                }
                .width(tabWidth),
        ) {
            if (renderUnderline != null) renderUnderline()
            else Box(Modifier.fillMaxWidth().height(2.dp).background(activeColor))
        }
    }
}
