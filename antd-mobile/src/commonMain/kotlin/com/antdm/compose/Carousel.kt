package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

private const val INFINITE_PAGES = 10_000

/** Imperative handle of a [Carousel] (RN `ref.goTo`). */
@Stable
class CarouselState internal constructor(internal val initialIndex: Int) {
    internal var pager: PagerState? = null
    internal var scope: CoroutineScope? = null
    internal var count: Int = 0
    internal var infinite: Boolean = false

    /** Index of the selected page in `0 until count`. */
    val selectedIndex: Int
        get() = pager?.let { if (count > 0) it.currentPage % count else 0 } ?: initialIndex

    /** RN `goTo(index, animated)`. */
    fun goTo(index: Int, animated: Boolean = true) {
        val p = pager ?: return
        if (index < 0 || index >= count) return
        val target = if (infinite) p.currentPage - (p.currentPage % count) + index else index
        scope?.launch { if (animated) p.animateScrollToPage(target) else p.scrollToPage(target) }
    }
}

@Composable
fun rememberCarouselState(selectedIndex: Int = 0): CarouselState = remember { CarouselState(selectedIndex) }

/**
 * Port of RN `Carousel`: a paging scroll view with dots, optional [infinite] looping,
 * [autoplay] and [vertical] mode. Size the carousel with [modifier] (pages fill it).
 */
@Composable
fun Carousel(
    count: Int,
    modifier: Modifier = Modifier,
    state: CarouselState = rememberCarouselState(),
    infinite: Boolean = false,
    dots: Boolean = true,
    autoplay: Boolean = false,
    autoplayInterval: Long = 3000,
    vertical: Boolean = false,
    afterChange: ((Int) -> Unit)? = null,
    dotColor: Color? = null,
    dotActiveColor: Color? = null,
    pagination: (@Composable (current: Int, count: Int) -> Unit)? = null,
    pageContent: @Composable (index: Int) -> Unit,
) {
    val loop = infinite && count > 1
    val total = if (loop) INFINITE_PAGES else count
    val start = (if (count > 1) minOf(state.initialIndex, count - 1) else 0).coerceAtLeast(0)
    val initialPage = if (loop) (INFINITE_PAGES / 2) - (INFINITE_PAGES / 2) % count + start else start
    val pager = rememberPagerState(initialPage = initialPage) { total }
    val scope = rememberCoroutineScope()
    state.pager = pager; state.scope = scope; state.count = count; state.infinite = loop

    val dragged by pager.interactionSource.collectIsDraggedAsState()
    val onAfter by rememberUpdatedState(afterChange)
    LaunchedEffect(pager, count) {
        var last = -1
        snapshotFlow { pager.isScrollInProgress to pager.currentPage }
            .filter { !it.first }
            .distinctUntilChanged()
            .collect { (_, page) ->
                val idx = if (count > 0) page % count else 0
                if (idx != last) {
                    if (last != -1) onAfter?.invoke(idx)
                    last = idx
                }
            }
    }
    LaunchedEffect(autoplay, dragged, pager.settledPage, count) {
        if (!autoplay || dragged || count < 2) return@LaunchedEffect
        delay(autoplayInterval)
        val next = pager.currentPage + 1
        if (next < total) pager.animateScrollToPage(next) else if (!loop) Unit
    }

    Box(modifier) {
        if (vertical) {
            VerticalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
                Box(Modifier.fillMaxSize()) { if (count > 0) pageContent(page % count) }
            }
        } else {
            HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
                Box(Modifier.fillMaxSize()) { if (count > 0) pageContent(page % count) }
            }
        }
        if (dots && count > 0) {
            val current = state.selectedIndex.let { if (pager.isScrollInProgress) (pager.settledPage % count) else it }
            if (pagination != null) {
                pagination(current, count)
            } else {
                CarouselDots(current, count, vertical, dotColor, dotActiveColor)
            }
        }
    }
}

/** Convenience overload taking a list of page composables (RN children). */
@Composable
fun Carousel(
    pages: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    state: CarouselState = rememberCarouselState(),
    infinite: Boolean = false,
    dots: Boolean = true,
    autoplay: Boolean = false,
    autoplayInterval: Long = 3000,
    vertical: Boolean = false,
    afterChange: ((Int) -> Unit)? = null,
) = Carousel(pages.size, modifier, state, infinite, dots, autoplay, autoplayInterval, vertical, afterChange) { pages[it]() }

@Composable
private fun androidx.compose.foundation.layout.BoxScope.CarouselDots(
    current: Int,
    count: Int,
    vertical: Boolean,
    dotColor: Color?,
    dotActiveColor: Color?,
) {
    val theme = AntTheme.current
    @Composable
    fun dot(i: Int) = Box(
        Modifier
            .padding(horizontal = theme.hSpacingSm / 2, vertical = theme.vSpacingSm / 2)
            .size(8.dp)
            .background(if (i == current) dotActiveColor ?: Color(0xFF888888) else dotColor ?: theme.colorIconBase, CircleShape),
    )
    if (vertical) {
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) { repeat(count) { dot(it) } }
    } else {
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) { repeat(count) { dot(it) } }
    }
}
