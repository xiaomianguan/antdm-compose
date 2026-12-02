package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay

enum class ToastType { Info, Success, Fail, Offline, Loading }
enum class ToastPosition { Top, Center, Bottom }

/**
 * Options of [Toast.show]/[Toast.info]… (RN `ToastShowProps`). [duration] is in seconds;
 * `0` keeps the toast until [Toast.remove]. [mask] blocks touches beneath the toast.
 */
class ToastOptions(
    val content: String? = null,
    val contentSlot: (@Composable () -> Unit)? = null,
    val icon: (@Composable () -> Unit)? = null,
    val iconType: ToastType? = null,
    val duration: Double? = null,
    val mask: Boolean? = null,
    val onClose: (() -> Unit)? = null,
    val position: ToastPosition = ToastPosition.Center,
    val stackable: Boolean? = null,
)

/**
 * Port of RN `Toast` (imperative API, rendered through the root [PortalHost]).
 * Durations are seconds, like RN. Each call returns a key usable with [remove].
 */
object Toast {
    const val SHORT = 3.0
    const val LONG = 8.0

    private data class Config(
        val duration: Double = SHORT,
        val onClose: () -> Unit = {},
        val mask: Boolean = true,
        val stackable: Boolean = true,
    )

    private var defaults = Config()
    private val keys = mutableSetOf<Int>()

    /** RN `Toast.config` — change global defaults. */
    fun config(duration: Double? = null, mask: Boolean? = null, stackable: Boolean? = null, onClose: (() -> Unit)? = null) {
        defaults = defaults.copy(
            duration = duration ?: defaults.duration,
            mask = mask ?: defaults.mask,
            stackable = stackable ?: defaults.stackable,
            onClose = onClose ?: defaults.onClose,
        )
    }

    /** Current global defaults (RN `Toast.getConfig()`). */
    data class ToastConfig(val duration: Double, val mask: Boolean, val stackable: Boolean)

    fun getConfig(): ToastConfig = ToastConfig(defaults.duration, defaults.mask, defaults.stackable)

    fun remove(key: Int) { Portal.remove(key); keys.remove(key) }
    fun removeAll() { keys.toList().forEach { Portal.remove(it) }; keys.clear() }

    private fun notice(
        type: ToastType,
        options: ToastOptions,
        duration: Double?,
        onClose: (() -> Unit)?,
        mask: Boolean?,
    ): Int {
        val d = options.duration ?: duration ?: defaults.duration
        val m = options.mask ?: mask ?: defaults.mask
        val close = options.onClose ?: onClose ?: defaults.onClose
        val stackable = options.stackable ?: defaults.stackable
        if (!stackable) removeAll()
        var key = -1
        key = Portal.add {
            ToastContainer(type, options, d, m, close, onAnimationEnd = { remove(key) })
        }
        keys.add(key)
        return key
    }

    /** `Toast.show(content, duration = 1.5, mask = false)`. */
    fun show(content: String, duration: Double? = null, mask: Boolean? = null): Int =
        notice(ToastType.Info, ToastOptions(content), duration ?: 1.5, {}, mask ?: false)

    fun show(options: ToastOptions, duration: Double? = null, mask: Boolean? = null): Int =
        notice(ToastType.Info, options, duration ?: 1.5, {}, mask ?: false)

    fun info(content: String, duration: Double? = null, onClose: (() -> Unit)? = null, mask: Boolean? = null) =
        notice(ToastType.Info, ToastOptions(content), duration, onClose, mask)
    fun info(options: ToastOptions) = notice(ToastType.Info, options, null, null, null)

    fun success(content: String, duration: Double? = null, onClose: (() -> Unit)? = null, mask: Boolean? = null) =
        notice(ToastType.Success, ToastOptions(content), duration, onClose, mask)
    fun success(options: ToastOptions) = notice(ToastType.Success, options, null, null, null)

    fun fail(content: String, duration: Double? = null, onClose: (() -> Unit)? = null, mask: Boolean? = null) =
        notice(ToastType.Fail, ToastOptions(content), duration, onClose, mask)
    fun fail(options: ToastOptions) = notice(ToastType.Fail, options, null, null, null)

    fun offline(content: String, duration: Double? = null, onClose: (() -> Unit)? = null, mask: Boolean? = null) =
        notice(ToastType.Offline, ToastOptions(content), duration, onClose, mask)
    fun offline(options: ToastOptions) = notice(ToastType.Offline, options, null, null, null)

    fun loading(content: String, duration: Double? = null, onClose: (() -> Unit)? = null, mask: Boolean? = null) =
        notice(ToastType.Loading, ToastOptions(content), duration, onClose, mask)
    fun loading(options: ToastOptions) = notice(ToastType.Loading, options, null, null, null)
}

@Composable
private fun ToastContainer(
    type: ToastType,
    options: ToastOptions,
    duration: Double,
    mask: Boolean,
    onClose: () -> Unit,
    onAnimationEnd: () -> Unit,
) {
    val theme = AntTheme.current
    val alpha = remember { Animatable(0f) }
    val end by rememberUpdatedState(onAnimationEnd)
    val close by rememberUpdatedState(onClose)
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(200, easing = LinearEasing))
        delay((duration * 1000).toLong())
        if (duration > 0) {
            alpha.animateTo(0f, tween(200, easing = LinearEasing))
            end()
        }
    }
    DisposableEffect(Unit) { onDispose { close() } }

    val effectiveType = if (type == ToastType.Info && options.iconType != null) options.iconType else type
    val iconDom: (@Composable () -> Unit)? = when (effectiveType) {
        ToastType.Loading -> ({
            Box(Modifier.padding(theme.vSpacingMd), contentAlignment = Alignment.Center) {
                Spinner(Color.White, IndicatorSize.Large.dp)
            }
        })
        ToastType.Info -> options.icon
        else -> ({
            Icon(
                when (effectiveType) {
                    ToastType.Success -> MobileIcon.CheckOutline
                    ToastType.Fail -> MobileIcon.CloseOutline
                    else -> MobileIcon.FrownOutline
                },
                Modifier.padding(bottom = theme.vSpacingXs),
                size = 36.sp,
                color = Color.White,
            )
        })
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().let {
            if (mask) it.pointerInput(Unit) {
                awaitPointerEventScope { while (true) { awaitPointerEvent().changes.forEach { c -> c.consume() } } }
            } else it
        },
        contentAlignment = when (options.position) {
            ToastPosition.Top -> Alignment.TopCenter
            ToastPosition.Bottom -> Alignment.BottomCenter
            ToastPosition.Center -> Alignment.Center
        },
    ) {
        // RN percentage margins resolve against the container width.
        val margin = maxWidth * 0.2f
        val shape = RoundedCornerShape(if (iconDom != null) theme.radiusLg else theme.radiusSm)
        Column(
            Modifier
                .padding(
                    top = if (options.position == ToastPosition.Top) margin else 0.dp,
                    bottom = if (options.position == ToastPosition.Bottom) margin else 0.dp,
                )
                .graphicsLayer { this.alpha = alpha.value }
                .widthIn(min = 100.dp)
                .background(theme.toastFill, shape)
                .let {
                    if (iconDom != null) it.padding(theme.vSpacingLg)
                    else it.padding(vertical = theme.vSpacingMd, horizontal = theme.vSpacingLg)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            iconDom?.invoke()
            if (options.contentSlot != null) {
                options.contentSlot.invoke()
            } else {
                Text(
                    options.content ?: "",
                    style = TextStyle(color = theme.colorTextBaseInverse, fontSize = theme.fontSizeSubhead),
                )
            }
        }
    }
}
