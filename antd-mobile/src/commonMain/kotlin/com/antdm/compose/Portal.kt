package com.antdm.compose

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex

/**
 * State of a `Portal.Host`: an ordered stack of overlay layers rendered above the host's content.
 * Port of `portal-host.tsx` / `portal-manager.tsx`.
 */
@Stable
class PortalHostState {
    internal class Entry(
        val key: Int,
        content: @Composable () -> Unit,
        context: CompositionLocalContext?,
        layer: Float,
    ) {
        var content by mutableStateOf(content)
        var context by mutableStateOf(context)
        var layer by mutableStateOf(layer)
    }

    internal val entries = mutableStateListOf<Entry>()
    internal val tapObservers = mutableSetOf<(Offset) -> Unit>()

    /** Mounts [content] above everything; returns the key needed by [remove]. */
    fun add(content: @Composable () -> Unit): Int = mount(content, null)

    internal fun mount(content: @Composable () -> Unit, context: CompositionLocalContext?, layer: Float = 1000f): Int {
        val k = Portal.allocateKey()
        entries.add(Entry(k, content, context, layer))
        return k
    }

    fun update(key: Int, content: @Composable () -> Unit) {
        entries.firstOrNull { it.key == key }?.content = content
    }

    internal fun update(key: Int, content: @Composable () -> Unit, context: CompositionLocalContext?, layer: Float) {
        entries.firstOrNull { it.key == key }?.let { entry ->
            entry.content = content
            entry.context = context
            entry.layer = layer
        }
    }

    internal fun bringToFront(key: Int) {
        val index = entries.indexOfFirst { it.key == key }
        if (index >= 0 && index < entries.lastIndex) entries.add(entries.removeAt(index))
    }

    fun remove(key: Int) {
        entries.removeAll { it.key == key }
    }
}

val LocalPortalHost = staticCompositionLocalOf<PortalHostState?> { null }

/**
 * Imperative portal API, equivalent to RN's `Portal.add` / `Portal.remove`: it targets the
 * most recently attached [PortalHost] (every [AntProvider] installs one).
 */
object Portal {
    private val hosts = mutableListOf<PortalHostState>()
    private var nextKey = 0

    internal fun allocateKey(): Int = nextKey++

    internal fun attach(host: PortalHostState) { hosts.add(host) }
    internal fun detach(host: PortalHostState) { hosts.remove(host) }

    private val active: PortalHostState
        get() = hosts.lastOrNull() ?: error(
            "Looks like you forgot to wrap your root component with `AntProvider` from antd-mobile compose.",
        )

    fun add(content: @Composable () -> Unit): Int = active.add(content)
    fun remove(key: Int) { hosts.forEach { it.remove(key) } }
}

/** `Portal.Host`: renders [content] and, on top of it, every mounted portal layer. */
@Composable
fun PortalHost(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = remember { PortalHostState() }
    DisposableEffect(state) {
        Portal.attach(state)
        onDispose { Portal.detach(state) }
    }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    CompositionLocalProvider(LocalPortalHost provides state) {
        Box(
            modifier.fillMaxSize()
                .onGloballyPositioned { coordinates = it }
                .pointerInput(state) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val observers = state.tapObservers.toList()
                        if (observers.isEmpty()) return@awaitEachGesture
                        var isTap = true
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val change = event.changes.find { it.id == down.id } ?: break
                            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop ||
                                event.changes.any { it.id != down.id && it.pressed }
                            ) isTap = false
                            if (!change.pressed) {
                                val host = coordinates
                                if (isTap && host?.isAttached == true) {
                                    val position = host.localToRoot(change.position)
                                    observers.forEach { if (it in state.tapObservers) it(position) }
                                }
                                break
                            }
                        }
                    }
                },
        ) {
            Box(Modifier.fillMaxSize()) { content() }
            state.entries.forEach { entry ->
                key(entry.key) {
                    Box(Modifier.fillMaxSize().zIndex(entry.layer)) {
                        val ctx = entry.context
                        if (ctx != null) {
                            CompositionLocalProvider(ctx) { entry.content() }
                        } else {
                            entry.content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Declarative `<Portal>`: renders [content] in the nearest [PortalHost] while this call is in
 * the composition. Composition locals (theme, locale, …) of the call site are preserved.
 */
@Composable
fun Portal(content: @Composable () -> Unit) = LayeredPortal(1000f, content = content)

@Composable
internal fun LayeredPortal(
    layer: Float,
    bringToFront: Boolean = false,
    content: @Composable () -> Unit,
) {
    val host = LocalPortalHost.current ?: error(
        "Looks like you forgot to wrap your root component with `AntProvider` from antd-mobile compose.",
    )
    val latest by rememberUpdatedState(content)
    val context = currentCompositionLocalContext
    val holder = remember { arrayOf(-1) }
    val stable: @Composable () -> Unit = remember { { latest() } }
    DisposableEffect(host) {
        holder[0] = host.mount(stable, context, layer)
        onDispose { host.remove(holder[0]) }
    }
    LaunchedEffect(host, bringToFront) {
        if (bringToFront) host.bringToFront(holder[0])
    }
    SideEffect { if (holder[0] >= 0) host.update(holder[0], stable, context, layer) }
}
