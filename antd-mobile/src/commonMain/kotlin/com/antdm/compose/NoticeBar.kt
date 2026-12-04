package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.antdm.compose.internal.sideBorders
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

enum class NoticeBarMode { Normal, Closable, Link }
enum class NoticeBarTone { Default, Success, Alert, Error, Info }
enum class NoticeBarShape { Rectangular, Neutral, Rounded }
enum class NoticeBarBorder { Block, All, None }

data class NoticeBarStyle(
    val tone: NoticeBarTone? = null,
    val shape: NoticeBarShape = NoticeBarShape.Rectangular,
    val border: NoticeBarBorder = NoticeBarBorder.Block,
    val wrap: Boolean = false,
)

private data class NoticeColors(val foreground: Color, val surface: Color, val border: Color)

@Composable
private fun noticeColors(tone: NoticeBarTone?, foreground: Color, surface: Color): NoticeColors {
    val theme = AntTheme.current
    return when (tone) {
        null -> NoticeColors(foreground, surface, surface)
        NoticeBarTone.Default -> NoticeColors(theme.colorTextBaseInverse, theme.colorTextCaption, theme.colorTextCaption)
        NoticeBarTone.Success -> NoticeColors(theme.brandSuccess, Color(0xFFD1FFF0), Color(0xFFA8F0D8))
        NoticeBarTone.Alert -> NoticeColors(theme.brandWarning, Color(0xFFFFF9ED), Color(0xFFFFF3E9))
        NoticeBarTone.Error -> NoticeColors(Color.White, theme.brandError, Color(0xFFD9281E))
        NoticeBarTone.Info -> NoticeColors(theme.brandPrimary, Color(0xFFD0E4FF), Color(0xFFBCD8FF))
    }
}

@Composable
private fun defaultNoticeMarquee() = MarqueeOptions(
    fps = 50f * LocalDensity.current.density, leadingMillis = 2000, trailingMillis = 0, loop = 0,
)
enum class MarqueeDirection { Left, Right, Up, Down }

data class MarqueeOptions(
    val autoFill: Boolean = false,
    val direction: MarqueeDirection = MarqueeDirection.Left,
    val fps: Float = 40f,
    val leadingMillis: Long = 500,
    val trailingMillis: Long = 800,
    /** Zero repeats indefinitely. */
    val loop: Int = 1,
    val play: Boolean = true,
    val spacing: Dp = 0.dp,
    val onCycleComplete: () -> Unit = {},
    val onFinish: () -> Unit = {},
)

@Stable
class MarqueeState {
    internal var playing by mutableStateOf<Boolean?>(null)
    internal var reset by mutableIntStateOf(0)

    fun play() { playing = true }
    fun pause() { playing = false }
    fun stop() { playing = false; reset++ }
}

@Composable
fun rememberMarqueeState(): MarqueeState = remember { MarqueeState() }

@Composable
fun NoticeBar(
    text: String,
    modifier: Modifier = Modifier,
    mode: NoticeBarMode = NoticeBarMode.Normal,
    color: Color = AntTheme.current.colorTextBaseInverse,
    backgroundColor: Color = AntTheme.current.colorTextCaption,
    icon: (@Composable () -> Unit)? = LocalAntIcons.current.noticeBarIcon ?: {
        Icon(MobileIcon.SoundOutline, size = 18.sp, color = currentTextStyle().color)
    },
    action: (@Composable () -> Unit)? = null,
    marquee: MarqueeOptions = defaultNoticeMarquee(),
    marqueeState: MarqueeState = rememberMarqueeState(),
    onClose: () -> Unit = {},
    onPress: (() -> Unit)? = null,
    style: NoticeBarStyle = NoticeBarStyle(),
) = NoticeBar(modifier, mode, color, backgroundColor, icon, action, marquee, marqueeState, onClose, onPress, style) {
    val vertical = marquee.direction == MarqueeDirection.Up || marquee.direction == MarqueeDirection.Down
    Text(text, maxLines = if (style.wrap || vertical) Int.MAX_VALUE else 1)
}

@Composable
fun NoticeBar(
    modifier: Modifier = Modifier,
    mode: NoticeBarMode = NoticeBarMode.Normal,
    color: Color = AntTheme.current.colorTextBaseInverse,
    backgroundColor: Color = AntTheme.current.colorTextCaption,
    icon: (@Composable () -> Unit)? = LocalAntIcons.current.noticeBarIcon ?: {
        Icon(MobileIcon.SoundOutline, size = 18.sp, color = currentTextStyle().color)
    },
    action: (@Composable () -> Unit)? = null,
    marquee: MarqueeOptions = defaultNoticeMarquee(),
    marqueeState: MarqueeState = rememberMarqueeState(),
    onClose: () -> Unit = {},
    onPress: (() -> Unit)? = null,
    style: NoticeBarStyle = NoticeBarStyle(),
    content: @Composable () -> Unit,
) {
    val colors = noticeColors(style.tone, color, backgroundColor)
    val shape = RoundedCornerShape(when (style.shape) {
        NoticeBarShape.Rectangular -> 0.dp
        NoticeBarShape.Neutral -> 4.dp
        NoticeBarShape.Rounded -> 1000.dp
    })
    val textStyle = TextStyle(
        color = colors.foreground, fontSize = 15.sp,
        lineHeight = if (style.wrap) 22.sp else androidx.compose.ui.unit.TextUnit.Unspecified,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    var showing by remember { mutableStateOf(true) }
    if (!showing) return
    Row(
        modifier.fillMaxWidth()
            .then(if (style.wrap) Modifier else Modifier.height(40.dp))
            .clip(shape).background(colors.surface)
            .then(when (style.border) {
                NoticeBarBorder.Block -> Modifier.sideBorders(colors.border, top = 1.dp, bottom = 1.dp)
                NoticeBarBorder.All -> Modifier.border(1.dp, colors.border, shape).padding(1.dp)
                NoticeBarBorder.None -> Modifier
            })
            .padding(horizontal = 12.dp, vertical = if (style.wrap) 8.dp else 0.dp)
            .let { if (mode != NoticeBarMode.Closable && onPress != null) it.clickable(onClick = onPress) else it },
        verticalAlignment = if (style.wrap) Alignment.Top else Alignment.CenterVertically,
    ) {
        if (icon != null) Box(Modifier.padding(end = 8.dp)) { ProvideAntTextStyle(textStyle, icon) }
        if (style.wrap) Box(Modifier.weight(1f)) {
            ProvideAntTextStyle(textStyle, content)
        } else MarqueeLayout(
            modifier = Modifier.weight(1f),
            options = marquee,
            state = marqueeState,
            roundCycleDuration = marquee.direction == MarqueeDirection.Left && !marquee.autoFill,
        ) {
            ProvideAntTextStyle(textStyle, content)
        }
        if (mode != NoticeBarMode.Normal || action != null) {
            Box(
                Modifier.let {
                    if (mode == NoticeBarMode.Closable) it.clickable(role = Role.Button) {
                        showing = false
                        onClose()
                    } else it
                }.padding(start = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (action != null) ProvideAntTextStyle(textStyle, action)
                else if (mode == NoticeBarMode.Link) Icon(MobileIcon.RightOutline, size = 14.sp, color = colors.foreground)
                else Box(Modifier.size(24.dp).semantics { contentDescription = "Close notice" }, contentAlignment = Alignment.Center) {
                    LocalAntIcons.current.noticeBarClose?.invoke() ?: Icon(MobileIcon.CloseOutline, size = 18.sp, color = colors.foreground)
                }
            }
        }
    }
}

/** Scrolls overflowing content and optionally repeats it across the full viewport. */
@Composable
fun Marquee(
    modifier: Modifier = Modifier,
    options: MarqueeOptions = MarqueeOptions(),
    state: MarqueeState = rememberMarqueeState(),
    content: @Composable () -> Unit,
) = MarqueeLayout(modifier, options, state, roundCycleDuration = false, content)

@Composable
private fun MarqueeLayout(
    modifier: Modifier,
    options: MarqueeOptions,
    state: MarqueeState,
    roundCycleDuration: Boolean,
    content: @Composable () -> Unit,
) {
    val vertical = options.direction == MarqueeDirection.Up || options.direction == MarqueeDirection.Down
    val forward = options.direction == MarqueeDirection.Left || options.direction == MarqueeDirection.Up
    val fill = vertical || options.autoFill
    var extent by remember { mutableIntStateOf(0) }
    var viewport by remember { mutableIntStateOf(0) }
    var offset by remember(extent, viewport, options.direction, fill, state.reset) { mutableFloatStateOf(0f) }
    var cycles by remember(extent, viewport, options.direction, fill, state.reset) { mutableIntStateOf(0) }
    val latest by rememberUpdatedState(options)
    val playing = state.playing ?: options.play
    LaunchedEffect(playing, extent, viewport, options.direction, fill, options.fps, options.loop, roundCycleDuration, state.reset) {
        if (!playing || extent <= 0 || viewport <= 0 || !options.fps.isFinite() || options.fps <= 0f ||
            (!fill && extent <= viewport)
        ) return@LaunchedEffect
        if (offset == 0f && cycles == 0) delay(options.leadingMillis.coerceAtLeast(0))
        while (options.loop == 0 || cycles < options.loop.coerceAtLeast(1)) {
            val pixelSpeed = if (roundCycleDuration) {
                val distance = extent.toFloat() + if (cycles > 0) viewport.toFloat() else 0f
                val seconds = (distance / options.fps).roundToInt()
                if (seconds == 0) {
                    offset = extent.toFloat()
                    return@LaunchedEffect
                }
                distance / (seconds * 1000f)
            } else options.fps / 1000f
            var last = withFrameNanos { it }
            while (offset < extent) {
                val current = withFrameNanos { it }
                offset = (offset + ((current - last) / 1_000_000f) * pixelSpeed).coerceAtMost(extent.toFloat())
                last = current
            }
            cycles++
            latest.onCycleComplete()
            if (options.loop > 0 && cycles >= options.loop) {
                offset = 0f
                latest.onFinish()
                break
            }
            offset = if (fill) 0f else -viewport.toFloat()
            delay(options.trailingMillis.coerceAtLeast(0))
        }
    }

    SubcomposeLayout(modifier.clipToBounds().onSizeChanged { viewport = if (vertical) it.height else it.width }) { constraints ->
        val itemConstraints = if (vertical) Constraints(maxWidth = constraints.maxWidth)
        else Constraints(maxHeight = constraints.maxHeight)
        val spacing = options.spacing.coerceAtLeast(0.dp)
        val itemModifier = Modifier.padding(end = if (vertical) 0.dp else spacing, bottom = if (vertical) spacing else 0.dp)
        val first = subcompose(0) {
            Box(itemModifier.onSizeChanged { extent = if (vertical) it.height else it.width }) { content() }
        }.single().measure(itemConstraints)
        val width = constraints.constrainWidth(if (constraints.hasBoundedWidth) constraints.maxWidth else first.width)
        val height = constraints.constrainHeight(first.height)
        val itemExtent = if (vertical) first.height else first.width
        val viewExtent = if (vertical) height else width
        val copies = if (fill && itemExtent > 0) (ceil(viewExtent.toFloat() / itemExtent).toInt() + 1).coerceAtMost(128) else 1
        val children = listOf(first) + (1 until copies).map { index ->
            subcompose(index) {
                Box(itemModifier.clearAndSetSemantics { hideFromAccessibility() }) { content() }
            }.single().measure(itemConstraints)
        }
        layout(width, height) {
            val shift = if (forward) -offset.roundToInt() else offset.roundToInt() - if (fill) itemExtent else 0
            children.forEachIndexed { index, child ->
                val main = index * itemExtent + shift
                if (vertical) child.place(0, main) else child.place(main, 0)
            }
        }
    }
}
