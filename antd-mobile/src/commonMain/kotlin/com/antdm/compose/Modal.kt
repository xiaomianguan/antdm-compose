package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

enum class ModalType { Portal, Native, View }
enum class ModalAnimation { None, Fade, SlideUp, SlideDown }
enum class ModalPromptType { Default, SecureText, LoginPassword }

/** A footer action. Return false from [onPress] to keep an imperative modal open. */
data class ModalAction(
    val text: String,
    val style: TextStyle = TextStyle.Default,
    val onPress: suspend () -> Boolean = { true },
)

@Composable
fun Modal(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleSlot: (@Composable () -> Unit)? = null,
    footer: kotlin.collections.List<ModalAction> = emptyList(),
    transparent: Boolean = true,
    popup: Boolean = false,
    closable: Boolean = false,
    maskClosable: Boolean = false,
    operation: Boolean = false,
    modalType: ModalType = ModalType.Portal,
    animation: ModalAnimation = ModalAnimation.Fade,
    animationDurationMillis: Int = 300,
    onBack: (() -> Unit)? = onClose,
    onAnimationEnd: (Boolean) -> Unit = {},
    animateAppear: Boolean = true,
    content: @Composable () -> Unit = {},
) {
    val state = remember { MutableTransitionState(visible && !animateAppear) }
    state.targetState = visible
    val animationFinished by rememberUpdatedState(onAnimationEnd)
    var requestedOpen by remember { mutableStateOf(visible) }
    var lastFinished by remember { mutableStateOf<Boolean?>(null) }
    SideEffect { if (visible) requestedOpen = true }
    LaunchedEffect(visible, state.currentState, state.isIdle, requestedOpen) {
        if (requestedOpen && state.isIdle && state.currentState == visible && lastFinished != visible) {
            lastFinished = visible
            animationFinished(visible)
        }
    }
    if (!state.currentState && !state.targetState && state.isIdle) return

    val theme = AntTheme.current
    val duration = if (animation == ModalAnimation.None) 0 else animationDurationMillis.coerceAtLeast(0)
    val slideDirection = when (animation) {
        ModalAnimation.SlideUp -> 1
        ModalAnimation.SlideDown -> -1
        else -> 0
    }
    val panel: @Composable () -> Unit = {
        AnimatedVisibility(state, enter = EnterTransition.None, exit = ExitTransition.None) {
            val panelScope = this
            BoxWithConstraints(Modifier.fillMaxSize().imePadding(), contentAlignment = when {
                popup && animation == ModalAnimation.SlideDown -> Alignment.TopCenter
                popup -> Alignment.BottomCenter
                else -> Alignment.Center
            }) {
                Box(
                    Modifier.fillMaxSize().then(with(panelScope) { Modifier.animateEnterExit(fadeIn(tween(duration)), fadeOut(tween(duration))) })
                        .background(theme.fillMask).let {
                        if (maskClosable) it.clickable(onClick = onClose)
                        else it.pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
                    },
                )
                val travel = with(LocalDensity.current) { maxHeight.roundToPx() } * slideDirection
                val motion = with(panelScope) {
                    Modifier.animateEnterExit(
                        enter = when (animation) {
                            ModalAnimation.Fade -> scaleIn(tween(duration), initialScale = 1.05f) + fadeIn(tween(duration))
                            ModalAnimation.None -> EnterTransition.None
                            else -> slideInVertically(tween(duration)) { travel }
                        },
                        exit = when (animation) {
                            ModalAnimation.Fade -> scaleOut(tween(duration), targetScale = 1.05f) + fadeOut(tween(duration))
                            ModalAnimation.None -> ExitTransition.None
                            else -> slideOutVertically(tween(duration)) { travel }
                        },
                    )
                }
                val fullScreen = !transparent && !popup
                val shape = RoundedCornerShape(if (transparent && !popup) theme.radiusMd else 0.dp)
                val dimension = when {
                    fullScreen -> Modifier.fillMaxSize()
                    popup -> Modifier.fillMaxWidth()
                    else -> Modifier.width(286.dp)
                }
                Box(
                    dimension.then(modifier).then(motion).clip(shape).background(theme.fillBase)
                        .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
                ) {
                    Column(Modifier.fillMaxWidth().padding(top = if (transparent && !popup && !operation) theme.vSpacingXl else 0.dp)) {
                        if (title != null || titleSlot != null) {
                            Box(Modifier.fillMaxWidth().padding(horizontal = theme.hSpacingLg), contentAlignment = Alignment.Center) {
                                titleSlot?.invoke() ?: Text(
                                    title.orEmpty(),
                                    style = TextStyle(color = theme.colorTextBase, fontSize = theme.modalFontSizeHeading, textAlign = TextAlign.Center),
                                )
                            }
                        }
                        val body = if (transparent && !popup && !operation) {
                            Modifier.padding(start = theme.hSpacingLg, end = theme.hSpacingLg, bottom = theme.vSpacingLg)
                        } else Modifier
                        Box(Modifier.fillMaxWidth().then(body)) { content() }
                        ModalFooter(footer, operation)
                    }
                    if (closable) {
                        Text(
                            "×",
                            Modifier.align(Alignment.TopStart).clickable(role = Role.Button, onClick = onClose)
                                .padding(horizontal = theme.hSpacingLg, vertical = theme.vSpacingMd),
                            style = TextStyle(fontSize = theme.modalFontSizeHeading * 2, color = Color(0xFFBCBCBC)),
                        )
                    }
                }
            }
        }
    }
    when (modalType) {
        ModalType.Native -> Dialog(
            onDismissRequest = { onBack?.invoke() },
            properties = DialogProperties(dismissOnBackPress = onBack != null, dismissOnClickOutside = false, usePlatformDefaultWidth = false),
            content = panel,
        )
        ModalType.Portal -> Portal {
            PlatformBack(onBack != null) { onBack?.invoke() }
            panel()
        }
        ModalType.View -> {
            PlatformBack(onBack != null) { onBack?.invoke() }
            panel()
        }
    }
}

@Composable
private fun ModalFooter(actions: kotlin.collections.List<ModalAction>, operation: Boolean) {
    val theme = AntTheme.current
    val scope = rememberCoroutineScope()
    val hairline = hairlineWidth()
    var pending by remember { mutableStateOf(false) }

    @Composable
    fun actionButton(action: ModalAction, modifier: Modifier) {
        Box(
            modifier.heightIn(min = theme.modalButtonHeight)
                .clickable(enabled = !pending, role = Role.Button) {
                    pending = true
                    scope.launch {
                        try {
                            action.onPress()
                        } finally {
                            pending = false
                        }
                    }
                }
                .padding(horizontal = theme.hSpacingLg),
            contentAlignment = if (operation) Alignment.CenterStart else Alignment.Center,
        ) {
            Text(action.text, style = TextStyle(
                color = if (operation) theme.colorTextBase else theme.colorLink,
                fontSize = theme.modalButtonFontSize,
                textAlign = if (operation) TextAlign.Start else TextAlign.Center,
            ).merge(action.style))
        }
    }

    if (operation || actions.size > 2) {
        Column { actions.forEach { actionButton(it, Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, top = hairline)) } }
    } else {
        Row {
            actions.forEachIndexed { index, action ->
                actionButton(action, Modifier.weight(1f).sideBorders(
                    theme.borderColorBase, top = hairline, end = if (index < actions.lastIndex) hairline else 0.dp,
                ))
            }
        }
    }
}

object Modal {
    fun alert(
        title: String,
        message: String,
        actions: kotlin.collections.List<ModalAction> = emptyList(),
    ): Int = show(title, actions) { Text(message, Modifier.fillMaxWidth(), style = TextStyle(textAlign = TextAlign.Center)) }

    fun operation(actions: kotlin.collections.List<ModalAction>, onBack: (() -> Boolean)? = null): Int =
        show(title = null, actions = actions, operation = true, onBack = onBack) {}

    fun prompt(
        title: String,
        message: String,
        type: ModalPromptType = ModalPromptType.Default,
        defaultValue: String = "",
        placeholders: kotlin.collections.List<String> = emptyList(),
        onConfirm: suspend (String, String?) -> Boolean,
    ): Int {
        var key = -1
        key = Portal.add {
            var value by remember { mutableStateOf(defaultValue) }
            var password by remember { mutableStateOf("") }
            val locale = AntLocale.current.modal
            var shown by remember { mutableStateOf(true) }
            val close: () -> Unit = { shown = false }
            Modal(shown, close, title = title, footer = listOf(
                ModalAction(locale.cancelText) { close(); true },
                ModalAction(locale.okText) {
                    val confirmed = onConfirm(value, password.takeIf { type == ModalPromptType.LoginPassword })
                    if (confirmed) close()
                    confirmed
                },
            ), modalType = ModalType.View, onAnimationEnd = { if (!it) Portal.remove(key) }) {
                Column {
                    Text(message, Modifier.fillMaxWidth(), style = TextStyle(textAlign = TextAlign.Center))
                    Input(value = value, onChangeText = { value = it }, placeholder = placeholders.getOrNull(0).orEmpty(),
                        type = if (type == ModalPromptType.SecureText) InputType.Password else InputType.Text,
                        autoFocus = true,
                    )
                    if (type == ModalPromptType.LoginPassword) {
                        Input(value = password, onChangeText = { password = it }, placeholder = placeholders.getOrNull(1).orEmpty(), type = InputType.Password)
                    }
                }
            }
        }
        return key
    }

    private fun show(
        title: String?,
        actions: kotlin.collections.List<ModalAction>,
        operation: Boolean = false,
        onBack: (() -> Boolean)? = null,
        content: @Composable () -> Unit,
    ): Int {
        var key = -1
        key = Portal.add {
            var shown by remember { mutableStateOf(true) }
            val close: () -> Unit = { shown = false }
            val actual = actions.ifEmpty { listOf(ModalAction(AntLocale.current.modal.okText)) }
            val footer = actual.map { action ->
                action.copy(onPress = {
                    val done = action.onPress()
                    if (done) close()
                    done
                })
            }
            Modal(
                shown, close, title = title, footer = footer, operation = operation,
                onAnimationEnd = { if (!it) Portal.remove(key) },
                modalType = ModalType.View, onBack = { if (onBack?.invoke() != true) close() }, content = content,
            )
        }
        return key
    }
}
