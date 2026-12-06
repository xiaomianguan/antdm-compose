package com.antdm.compose

import com.antdm.compose.theme.AntPalette
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt
import kotlin.math.abs
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

private const val INFINITE_PAGES = 10_000

// Ant Design Mobile uses a unit-mass spring with tension 200 and friction 30.
private val SwiperPageMotion = spring(dampingRatio = 1.0606602f, stiffness = 200f, visibilityThreshold = 0.5f)

private suspend fun PagerState.animatePage(target: Int, animation: AnimationSpec<Float>?) {
    if (animation == null) animateScrollToPage(target) else animateScrollToPage(target, animationSpec = animation)
}

/** Imperative handle of a [Carousel] (RN `ref.goTo`). */
@Stable
class CarouselState internal constructor(internal val initialIndex: Int) {
    internal var pager: PagerState? = null
    internal var scope: CoroutineScope? = null
    internal var count: Int = 0
    internal var infinite: Boolean = false
    internal var animation: AnimationSpec<Float>? = null

    /** Index of the selected page in `0 until count`. */
    val selectedIndex: Int
        get() = pager?.let { if (count > 0) it.currentPage % count else 0 } ?: initialIndex

    /** RN `goTo(index, animated)`. */
    fun goTo(index: Int, animated: Boolean = true) {
        val p = pager ?: return
        if (index < 0 || index >= count) return
        val target = if (infinite) {
            val inCycle = p.currentPage - (p.currentPage % count) + index
            listOf(inCycle, inCycle - count, inCycle + count)
                .filter { it in 0 until p.pageCount }
                .minBy { abs(it - p.currentPage) }
        } else index
        scope?.launch { if (animated) p.animatePage(target, animation) else p.scrollToPage(target) }
    }
}

@Composable
fun rememberCarouselState(selectedIndex: Int = 0): CarouselState = remember { CarouselState(selectedIndex) }

/** Slide and track dimensions as fractions of the viewport, plus space below the track. */
data class CarouselTrack(
    val slideFraction: Float = 1f,
    val offsetFraction: Float = 0f,
    val stuckAtBoundary: Boolean = true,
    val bottomPadding: Dp = 0.dp,
    val matchContentHeight: Boolean = false,
    val inactiveSlideScale: Float = 1f,
    val pageAnimation: AnimationSpec<Float>? = null,
    internal val reportTargetIndex: Boolean = false,
)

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
    track: CarouselTrack = CarouselTrack(),
    allowTouchMove: Boolean = true,
    pageContent: @Composable (index: Int) -> Unit,
) {
    val loop = infinite && count > 1
    val total = if (loop) INFINITE_PAGES else count
    val start = (if (count > 1) minOf(state.initialIndex, count - 1) else 0).coerceAtLeast(0)
    val initialPage = if (loop) (INFINITE_PAGES / 2) - (INFINITE_PAGES / 2) % count + start else start
    val pager = rememberPagerState(initialPage = initialPage) { total }
    val scope = rememberCoroutineScope()
    state.pager = pager
    state.scope = scope
    state.count = count
    state.infinite = loop
    state.animation = track.pageAnimation
    var previousCount by remember(pager) { mutableIntStateOf(count) }
    var previousLoop by remember(pager) { mutableStateOf(loop) }
    LaunchedEffect(pager, count, loop) {
        if (previousCount != count || previousLoop != loop) {
            val previousIndex = if (previousCount > 0) pager.settledPage % previousCount else 0
            val index = previousIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
            previousCount = count
            previousLoop = loop
            if (count > 0) {
                val target = if (loop) (INFINITE_PAGES / 2) - (INFINITE_PAGES / 2) % count + index else index
                pager.scrollToPage(target)
            }
        }
    }

    val dragged by pager.interactionSource.collectIsDraggedAsState()
    val onAfter by rememberUpdatedState(afterChange)
    var indicatorIndex by remember(pager, count) {
        mutableIntStateOf(if (count > 0) pager.currentPage % count else 0)
    }
    LaunchedEffect(pager, count, track.reportTargetIndex) {
        var last = -1
        snapshotFlow {
            if (track.reportTargetIndex) {
                if (dragged) null else pager.targetPage
            } else {
                if (pager.isScrollInProgress) null else pager.currentPage
            }
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { page ->
                val index = if (count > 0) page % count else 0
                indicatorIndex = index
                if (index != last) {
                    if (last != -1) onAfter?.invoke(index)
                    last = index
                }
            }
    }
    LaunchedEffect(autoplay, dragged, pager.settledPage, count, track.pageAnimation) {
        if (!autoplay || dragged || count < 2) return@LaunchedEffect
        delay(autoplayInterval)
        val next = pager.currentPage + 1
        if (next < total) pager.animatePage(next, track.pageAnimation) else if (!loop) Unit
    }

    BoxWithConstraints(modifier) {
        val fraction = track.slideFraction.takeIf(Float::isFinite)?.coerceIn(0.01f, 1f) ?: 1f
        val offset = track.offsetFraction.takeIf(Float::isFinite)?.coerceIn(0f, 1f - fraction) ?: 0f
        val trackModifier = Modifier.fillMaxSize().padding(bottom = track.bottomPadding)
        val extent = if (vertical) (maxHeight - track.bottomPadding).coerceAtLeast(0.dp) else maxWidth
        val padded = (!track.stuckAtBoundary || loop) && fraction < 1f
        val insetStart = if (padded) extent * offset else 0.dp
        val insetEnd = if (padded) extent * (1f - fraction - offset).coerceAtLeast(0f) else 0.dp
        val padding = if (vertical) PaddingValues(top = insetStart, bottom = insetEnd)
            else PaddingValues(start = insetStart, end = insetEnd)
        val pageSize = if (padded || fraction == 1f) PageSize.Fill else PageSize.Fixed(extent * fraction)
        val snap = remember(offset, padded, fraction) {
            if (padded || offset == 0f && fraction == 1f) SnapPosition.Start else object : SnapPosition {
                override fun position(
                    layoutSize: Int, itemSize: Int, beforeContentPadding: Int, afterContentPadding: Int,
                    itemIndex: Int, itemCount: Int,
                ): Int = when (itemIndex) {
                    0 -> 0
                    itemCount - 1 -> (layoutSize - itemSize).coerceAtLeast(0)
                    else -> (layoutSize * offset).roundToInt()
                }
            }
        }
        val inactiveScale = track.inactiveSlideScale.takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 1f
        val pageBody: @Composable (Int) -> Unit = { page ->
            val fill = if (track.matchContentHeight && !vertical) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
            val transform = if (inactiveScale < 1f) {
                val scale = animateFloatAsState(
                    if (page == pager.settledPage) 1f else inactiveScale,
                    tween(300, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)),
                    label = "Swiper slide scale",
                )
                Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
            } else Modifier
            Box(fill.then(transform)) { if (count > 0) pageContent(page % count) }
        }
        val fling = if (track.pageAnimation == null) PagerDefaults.flingBehavior(pager)
            else PagerDefaults.flingBehavior(pager, snapAnimationSpec = track.pageAnimation)
        if (vertical) {
            VerticalPager(
                pager, trackModifier, contentPadding = padding, beyondViewportPageCount = 1,
                pageSize = pageSize, snapPosition = snap, userScrollEnabled = allowTouchMove, flingBehavior = fling,
            ) { pageBody(it) }
        } else {
            // The web track is as tall as its tallest child when its height is automatic.
            val measuredPages = if (track.matchContentHeight && !loop) (count - 1).coerceAtLeast(0) else 1
            HorizontalPager(
                pager, trackModifier, contentPadding = padding, beyondViewportPageCount = measuredPages,
                pageSize = pageSize, snapPosition = snap, userScrollEnabled = allowTouchMove, flingBehavior = fling,
                verticalAlignment = if (track.matchContentHeight) Alignment.Top else Alignment.CenterVertically,
            ) { pageBody(it) }
        }
        if (dots && count > 0) {
            val current = if (track.reportTargetIndex) indicatorIndex else pager.settledPage % count
            if (pagination != null) {
                pagination(current, count)
            } else {
                CarouselDots(current, count, vertical, dotColor, dotActiveColor)
            }
        }
    }
}

/** Web-style pager with percentage-based slide sizing and an optional indicator slot. */
@Composable
fun Swiper(
    count: Int,
    modifier: Modifier = Modifier,
    state: CarouselState = rememberCarouselState(),
    loop: Boolean = false,
    autoplay: Boolean = false,
    autoplayInterval: Long = 3000,
    vertical: Boolean = false,
    slideSize: Float = 100f,
    trackOffset: Float = 0f,
    stuckAtBoundary: Boolean = true,
    trackBottomPadding: Dp = 0.dp,
    matchContentHeight: Boolean = false,
    inactiveSlideScale: Float = 1f,
    showIndicator: Boolean = true,
    whiteIndicator: Boolean = false,
    allowTouchMove: Boolean = true,
    onIndexChange: ((Int) -> Unit)? = null,
    indicator: (@Composable BoxScope.(total: Int, current: Int) -> Unit)? = null,
    content: @Composable (index: Int) -> Unit,
) {
    val theme = AntTheme.current
    Carousel(
        count, modifier, state, infinite = loop, dots = showIndicator, autoplay = autoplay,
        autoplayInterval = autoplayInterval, vertical = vertical, afterChange = onIndexChange,
        track = CarouselTrack(
            slideSize / 100f, trackOffset / 100f, stuckAtBoundary, trackBottomPadding,
            matchContentHeight, inactiveSlideScale, pageAnimation = SwiperPageMotion, reportTargetIndex = true,
        ),
        allowTouchMove = allowTouchMove,
        pagination = { current, total ->
            Box(Modifier.fillMaxSize()) {
                if (indicator != null) {
                    indicator(total, current)
                } else {
                    PageIndicator(
                        total, current,
                        Modifier.align(if (vertical) Alignment.CenterEnd else Alignment.BottomCenter)
                            .padding(end = if (vertical) 6.dp else 0.dp, bottom = if (vertical) 0.dp else 6.dp),
                        vertical = vertical,
                        activeDotColor = if (whiteIndicator) Color.White else theme.brandPrimary,
                        dotColor = if (whiteIndicator) Color.White.copy(alpha = 0.5f) else theme.colorIconBase,
                    )
                }
            }
        },
        pageContent = content,
    )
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
            .background(if (i == current) dotActiveColor ?: AntPalette.gray[6] else dotColor ?: theme.colorIconBase, CircleShape),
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
