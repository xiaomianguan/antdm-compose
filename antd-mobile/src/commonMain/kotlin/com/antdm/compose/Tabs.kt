package com.antdm.compose

import androidx.compose.animation.core.FloatAnimationSpec
import androidx.compose.animation.core.FloatSpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class Tab(val title: String, val key: String? = null, val disabled: Boolean = false)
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
        if (tab != null && !tab.disabled) {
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
                        .alpha(if (tab.disabled) 0.5f else 1f)
                        .selectable(active, interactionSource = null, indication = null, enabled = !tab.disabled, role = Role.Tab) { state.select(index) },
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

// The reference ink and scroll springs use tension 300, friction 26, and stop on first arrival.
private object TabsInkMotion : FloatAnimationSpec {
    private const val Decay = 13.0
    private val frequency = sqrt(300.0 - Decay * Decay)
    private val spring = FloatSpringSpec(dampingRatio = (Decay / sqrt(300.0)).toFloat(), stiffness = 300f)

    override fun getDurationNanos(initialValue: Float, targetValue: Float, initialVelocity: Float): Long {
        val displacement = (initialValue - targetValue).toDouble()
        if (displacement == 0.0) return 0L
        val sine = (initialVelocity + Decay * displacement) / frequency
        val angle = atan2(-displacement, sine)
        val crossing = if (angle < 0.0) angle + PI else angle
        return (crossing / frequency * 1_000_000_000.0).toLong()
    }

    override fun getValueFromNanos(
        playTimeNanos: Long, initialValue: Float, targetValue: Float, initialVelocity: Float,
    ): Float =
        if (playTimeNanos >= getDurationNanos(initialValue, targetValue, initialVelocity)) targetValue
        else spring.getValueFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)

    override fun getVelocityFromNanos(
        playTimeNanos: Long, initialValue: Float, targetValue: Float, initialVelocity: Float,
    ): Float =
        if (playTimeNanos >= getDurationNanos(initialValue, targetValue, initialVelocity)) 0f
        else spring.getVelocityFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)
}

enum class TabsLineMode { Auto, Full, Fixed }

/**
 * Scrollable tab strip independent of page content. Use [selectedIndex] to control its selection.
 */
@Composable
fun TabsStrip(
    tabs: kotlin.collections.List<Tab>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    initialIndex: Int = 0,
    onSelect: (Tab, Int) -> Unit = { _, _ -> },
    lineMode: TabsLineMode = TabsLineMode.Auto,
    fixedLineWidth: Dp = 30.dp,
    stretch: Boolean = true,
    textStyle: TextStyle = TextStyle.Default,
    trailing: (@Composable () -> Unit)? = null,
    renderTitle: (@Composable (Tab) -> Unit)? = null,
) {
    if (tabs.isEmpty()) return
    var innerIndex by rememberSaveable { mutableIntStateOf(initialIndex) }
    val active = (selectedIndex ?: innerIndex).coerceIn(tabs.indices)
    val theme = AntTheme.current
    val style = currentTextStyle(TextStyle(fontSize = theme.tabsFontSizeHeading).merge(textStyle))
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val measurements = remember(tabs, style, measurer, density) {
        tabs.map { measurer.measure(it.title, style, softWrap = false, maxLines = 1).size }
    }
    val height = with(density) { (measurements.maxOf { it.height }).toDp() } + 18.dp

    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BoxWithConstraints(Modifier.weight(1f).scrollEdgeFade(scroll, theme.fillBase, 30.dp, Orientation.Horizontal)) {
                val titles = with(density) { measurements.map { it.width.toDp() } }
                val natural = titles.map { it + 24.dp }
                val total = natural.fold(0.dp) { sum, width -> sum + width }
                val spare = if (stretch) (maxWidth - total).coerceAtLeast(0.dp) / tabs.size else 0.dp
                val widths = natural.map { it + spare }
                val start = widths.take(active).fold(0.dp) { sum, width -> sum + width }
                val width = widths[active]
                val ink = when (lineMode) {
                    TabsLineMode.Auto -> titles[active]
                    TabsLineMode.Full -> width
                    TabsLineMode.Fixed -> fixedLineWidth.coerceAtLeast(0.dp)
                }
                val inkStart = start + (width - ink) / 2
                val position by animateFloatAsState(inkStart.value, TabsInkMotion, label = "Tab underline position")
                val inkWidth by animateFloatAsState(ink.value, TabsInkMotion, label = "Tab underline width")
                LaunchedEffect(active, start, width, maxWidth) {
                    val centered = with(density) { (start + (width - maxWidth) / 2).roundToPx() }
                    scroll.animateScrollTo(centered.coerceIn(0, scroll.maxValue), TabsInkMotion)
                }
                Box(Modifier.fillMaxWidth().horizontalScroll(scroll)) {
                    Row(Modifier.height(height).selectableGroup()) {
                        tabs.forEachIndexed { index, tab ->
                            val color = if (index == active) theme.brandPrimary else theme.colorTextBase
                            Box(
                                Modifier.width(widths[index]).height(height)
                                    .alpha(if (tab.disabled) 0.5f else 1f)
                                    .selectable(
                                        selected = index == active, enabled = !tab.disabled,
                                        interactionSource = null, indication = null, role = Role.Tab,
                                    ) {
                                        if (index != active) {
                                            if (selectedIndex == null) innerIndex = index
                                            onSelect(tab, index)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                ProvideAntTextStyle(style.copy(color = color)) {
                                    if (renderTitle == null) Text(tab.title, maxLines = 1, softWrap = false) else renderTitle(tab)
                                }
                            }
                        }
                    }
                    Box(
                        Modifier.align(Alignment.BottomStart).offset(x = position.dp).width(inkWidth.coerceAtLeast(0f).dp)
                            .height(2.dp).background(theme.brandPrimary, RoundedCornerShape(2.dp)),
                    )
                }
            }
            trailing?.invoke()
        }
        Divider(outerMargin = 0.dp)
    }
}
