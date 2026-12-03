package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class ToastType { Info, Success, Fail, Offline, Loading }
enum class ToastPosition { Top, Center, Bottom }

/**
 * [duration] is measured in seconds. Zero keeps the toast visible until [Toast.remove].
 * [maskClickable] lets taps pass through the transparent overlay outside the toast.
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
    val maskClickable: Boolean? = null,
    val afterClose: (() -> Unit)? = null,
)

/**
 * Imperative toast API rendered through the root [PortalHost].
 * Each call returns a key usable with [remove].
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

    private class Notice(
        val type: ToastType,
        val options: ToastOptions,
        val duration: Double,
        val blocksBackground: Boolean,
        val afterClose: () -> Unit,
    )

    private class Entry(notice: Notice) {
        var notice by mutableStateOf(notice)
        var closing by mutableStateOf(false)
    }

    private var defaults = Config()
    private var showDuration = 2.0
    private var showBlocksBackground = false
    private var showStackable = false
    private var currentShow: Int? = null
    private val entries = mutableMapOf<Int, Entry>()

    /** RN `Toast.config` — change global defaults. */
    fun config(duration: Double? = null, mask: Boolean? = null, stackable: Boolean? = null, onClose: (() -> Unit)? = null) {
        if (duration != null) showDuration = duration
        if (mask != null) showBlocksBackground = mask
        if (stackable != null) showStackable = stackable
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

    fun remove(key: Int) {
        entries[key]?.closing = true
        if (currentShow == key) currentShow = null
    }

    fun clear() { currentShow?.let(::remove) }

    fun removeAll() { entries.keys.toList().forEach(::remove) }

    private fun notice(
        type: ToastType,
        options: ToastOptions,
        duration: Double?,
        onClose: (() -> Unit)?,
        mask: Boolean?,
        webShow: Boolean = false,
    ): Int {
        val notice = Notice(
            type,
            options,
            options.duration ?: duration ?: if (webShow) showDuration else defaults.duration,
            options.maskClickable?.not() ?: options.mask ?: mask
                ?: if (webShow) showBlocksBackground else defaults.mask,
            options.afterClose ?: options.onClose ?: onClose ?: defaults.onClose,
        )
        val stackable = options.stackable ?: if (webShow) showStackable else defaults.stackable
        if (!stackable) {
            val current = currentShow
            val existing = entries[current]
            if (webShow && current != null && existing != null && !existing.closing) {
                existing.notice = notice
                return current
            }
            removeAll()
        }
        val entry = Entry(notice)
        var key = -1
        key = Portal.add {
            val displayed = entry.notice
            val afterClose by rememberUpdatedState(displayed.afterClose)
            DisposableEffect(Unit) {
                onDispose {
                    entries.remove(key)
                    if (currentShow == key) currentShow = null
                    afterClose()
                }
            }
            LaunchedEffect(displayed) {
                if (displayed.duration > 0) {
                    delay((displayed.duration * 1000).toLong())
                    remove(key)
                }
            }
            ToastContainer(
                displayed.type, displayed.options, displayed.blocksBackground, entry.closing,
                onAnimationEnd = { Portal.remove(key) },
            )
        }
        entries[key] = entry
        if (webShow) currentShow = key
        return key
    }

    fun show(content: String, duration: Double? = null, mask: Boolean? = null): Int =
        show(ToastOptions(content), duration, mask)

    fun show(options: ToastOptions, duration: Double? = null, mask: Boolean? = null): Int =
        notice(ToastType.Info, options, duration, null, mask, webShow = true)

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
    mask: Boolean,
    closing: Boolean,
    onAnimationEnd: () -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    val end by rememberUpdatedState(onAnimationEnd)
    LaunchedEffect(closing) {
        alpha.animateTo(
            if (closing) 0f else 1f,
            spring(dampingRatio = 0.9486833f, stiffness = 250f, visibilityThreshold = 0.01f),
        )
        if (closing) end()
    }

    val effectiveType = options.iconType?.takeIf { type == ToastType.Info } ?: type
    val hasIcon = effectiveType != ToastType.Info || options.icon != null
    val shape = RoundedCornerShape(8.dp)
    val textStyle = TextStyle(
        color = Color.White,
        fontSize = 15.sp,
        lineHeight = 22.5.sp,
        lineBreak = LineBreak.Simple,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().then(if (mask) Modifier.pointerInput(Unit) { detectTapGestures {} } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        val verticalOffset = when (options.position) {
            ToastPosition.Top -> maxHeight * -0.3f
            ToastPosition.Bottom -> maxHeight * 0.3f
            ToastPosition.Center -> 0.dp
        }
        Column(
            Modifier
                .offset(y = verticalOffset)
                .graphicsLayer { this.alpha = alpha.value.coerceIn(0f, 1f) }
                .widthIn(min = if (hasIcon) 150.dp else 0.dp, max = 204.dp)
                .heightIn(max = maxHeight * 0.7f)
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.7f))
                .pointerInput(Unit) { detectTapGestures {} }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = if (hasIcon) 35.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (hasIcon) {
                Box(Modifier.padding(bottom = 8.dp)) {
                    when (effectiveType) {
                        ToastType.Loading -> SpinLoading(
                            Modifier.padding(bottom = 8.dp), color = Color.White, size = 48.dp,
                        )
                        ToastType.Info -> ProvideAntTextStyle(TextStyle(color = Color.White, fontSize = 36.sp)) {
                            options.icon?.invoke()
                        }
                        else -> Icon(
                            when (effectiveType) {
                                ToastType.Success -> MobileIcon.CheckOutline
                                ToastType.Fail -> MobileIcon.CloseOutline
                                else -> MobileIcon.FrownOutline
                            },
                            size = 36.sp,
                            color = Color.White,
                        )
                    }
                }
            }
            ProvideAntTextStyle(textStyle) {
                if (options.contentSlot != null) options.contentSlot.invoke()
                else Text(options.content.orEmpty(), style = TextStyle(textAlign = TextAlign.Start))
            }
        }
    }
}
