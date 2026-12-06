package com.antdm.compose

import com.antdm.compose.theme.AntPalette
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.ModalLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch

enum class ModalType { Portal, Native, View }
enum class ModalAnimation { None, Fade, SlideUp, SlideDown }
enum class ModalPromptType { Default, SecureText, LoginPassword }

/** A footer action. Return false from [onPress] to keep an imperative modal open. */
data class ModalAction(
    val text: String,
    val style: TextStyle = TextStyle.Default,
    val primary: Boolean = false,
    val danger: Boolean = false,
    val disabled: Boolean = false,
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
    header: (@Composable () -> Unit)? = null,
    image: (@Composable () -> Unit)? = null,
    closeOnAction: Boolean = false,
    maskColor: Color? = null,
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
    val centered = transparent && !popup && !operation
    val overlayColor = maskColor ?: if (centered || popup) Color.Black.copy(alpha = 0.55f) else theme.fillMask
    val duration = if (animation == ModalAnimation.None) 0 else animationDurationMillis.coerceAtLeast(0)
    val usesCenterSpring = centered && animation == ModalAnimation.Fade && animationDurationMillis == 300
    val slideDirection = when (animation) {
        ModalAnimation.SlideUp -> 1
        ModalAnimation.SlideDown -> -1
        else -> 0
    }
    val usesSheetSpring = popup && slideDirection != 0 && animationDurationMillis == 300
    val maskMotion = if (usesCenterSpring || usesSheetSpring) CenterPopupMaskMotion else tween(duration)
    val panel: @Composable () -> Unit = {
        AnimatedVisibility(state, enter = EnterTransition.None, exit = ExitTransition.None) {
            val panelScope = this
            BoxWithConstraints(Modifier.fillMaxSize().imePadding(), contentAlignment = when {
                popup && animation == ModalAnimation.SlideDown -> Alignment.TopCenter
                popup -> Alignment.BottomCenter
                else -> Alignment.Center
            }) {
                Box(
                    Modifier.fillMaxSize().then(with(panelScope) { Modifier.animateEnterExit(fadeIn(maskMotion), fadeOut(maskMotion)) })
                        .background(overlayColor).let {
                        if (maskClosable) it.clickable(onClick = onClose)
                        else it.pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
                    },
                )
                val travel = with(LocalDensity.current) { maxHeight.roundToPx() } * slideDirection
                val imageMaxHeight = maxHeight * 0.4f
                val motion = with(panelScope) {
                    Modifier.animateEnterExit(
                        enter = when (animation) {
                            ModalAnimation.Fade -> if (usesCenterSpring) {
                                scaleIn(CenterPopupMotion, initialScale = 0.8f) + fadeIn(CenterPopupMotion)
                            } else scaleIn(tween(duration), initialScale = 1.05f) + fadeIn(tween(duration))
                            ModalAnimation.None -> EnterTransition.None
                            else -> if (usesSheetSpring) slideInVertically(SheetSlideMotion) { it * slideDirection }
                                else slideInVertically(tween(duration)) { travel }
                        },
                        exit = when (animation) {
                            ModalAnimation.Fade -> if (usesCenterSpring) {
                                scaleOut(CenterPopupMotion, targetScale = 0.8f) + fadeOut(CenterPopupMotion)
                            } else scaleOut(tween(duration), targetScale = 1.05f) + fadeOut(tween(duration))
                            ModalAnimation.None -> ExitTransition.None
                            else -> if (usesSheetSpring) slideOutVertically(SheetSlideMotion) { it * slideDirection }
                                else slideOutVertically(tween(duration)) { travel }
                        },
                    )
                }
                val fullScreen = !transparent && !popup
                val shape = RoundedCornerShape(when {
                    centered -> 8.dp
                    transparent && !popup -> theme.radiusMd
                    else -> 0.dp
                })
                val dimension = when {
                    fullScreen -> Modifier.fillMaxSize()
                    popup -> Modifier.fillMaxWidth()
                    centered -> Modifier.width(280.dp).heightIn(max = maxHeight * 0.7f)
                    else -> Modifier.width(286.dp)
                }
                Box(
                    dimension.then(modifier).then(motion).clip(shape).background(theme.fillBase)
                        .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
                ) {
                    if (centered) {
                        CenteredModalBody(title, titleSlot, header, image, imageMaxHeight, footer, closeOnAction, onClose, content)
                    } else Column(Modifier.fillMaxWidth()) {
                        if (title != null || titleSlot != null) {
                            Box(Modifier.fillMaxWidth().padding(horizontal = theme.hSpacingLg), contentAlignment = Alignment.Center) {
                                titleSlot?.invoke() ?: Text(
                                    title.orEmpty(),
                                    style = TextStyle(color = theme.colorTextBase, fontSize = theme.modalFontSizeHeading, textAlign = TextAlign.Center),
                                )
                            }
                        }
                        Box(Modifier.fillMaxWidth()) { content() }
                        ModalFooter(footer, operation)
                    }
                    if (closable && centered) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp)
                                .semantics { contentDescription = "Close" }
                                .clickable(role = Role.Button, onClick = onClose),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(MobileIcon.CloseOutline, size = 18.sp, color = theme.colorTextCaption)
                        }
                    } else if (closable) {
                        Text(
                            "×",
                            Modifier.align(Alignment.TopStart).clickable(role = Role.Button, onClick = onClose)
                                .padding(horizontal = theme.hSpacingLg, vertical = theme.vSpacingMd),
                            style = TextStyle(fontSize = theme.modalFontSizeHeading * 2, color = AntPalette.gray[5]),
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
private fun CenteredModalBody(
    title: String?,
    titleSlot: (@Composable () -> Unit)?,
    header: (@Composable () -> Unit)?,
    image: (@Composable () -> Unit)?,
    imageMaxHeight: Dp,
    actions: kotlin.collections.List<ModalAction>,
    closeOnAction: Boolean,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val theme = AntTheme.current
    Column(Modifier.fillMaxWidth().padding(top = if (image == null) 20.dp else 0.dp)) {
        if (image != null) {
            Box(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Box(Modifier.heightIn(max = imageMaxHeight).verticalScroll(rememberScrollState())) { image() }
            }
        }
        if (header != null) {
            AutoCenter(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp), header)
        }
        if (title != null || titleSlot != null) {
            Box(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                titleSlot?.invoke() ?: Text(
                    title.orEmpty(),
                    style = TextStyle(
                        color = theme.colorTextBase, fontSize = 18.sp, lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    ),
                )
            }
        }
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        ) {
            ProvideAntTextStyle(
                TextStyle(color = theme.colorTextBase, fontSize = 15.sp, lineHeight = 21.sp),
                content,
            )
        }
        if (actions.isEmpty()) {
            Spacer(Modifier.height(8.dp))
        } else {
            Column(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                actions.forEach { action ->
                    // Link-style actions are a 25 dp text line, without the button's own vertical padding.
                    androidx.compose.runtime.CompositionLocalProvider(LocalButtonVerticalPadding provides if (action.primary) null else 0.dp) {
                        Button(
                            action.text,
                            type = if (action.danger) ButtonType.Danger else ButtonType.Primary,
                            size = if (action.primary) ButtonSize.Large else ButtonSize.Middle,
                            fill = if (action.primary) ButtonFill.Solid else ButtonFill.None,
                            block = true,
                            disabled = action.disabled,
                            textStyle = TextStyle(fontSize = 18.sp, lineHeight = 25.sp).merge(action.style),
                            modifier = Modifier.height(if (action.primary) 49.dp else 25.dp),
                            onPressAsync = { if (action.onPress() && closeOnAction) onClose() },
                        )
                    }
                }
            }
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
    ): Int = showWithDefaultAction(title, actions) { Text(message, Modifier.fillMaxWidth(), style = TextStyle(textAlign = TextAlign.Center)) }

    fun operation(actions: kotlin.collections.List<ModalAction>, onBack: (() -> Boolean)? = null): Int =
        showWithDefaultAction(title = null, actions = actions, operation = true, onBack = onBack) {}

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

    /** Display content with an optional action list. */
    fun show(
        title: String? = null,
        footer: kotlin.collections.List<ModalAction> = emptyList(),
        closeOnAction: Boolean = false,
        maskClosable: Boolean = false,
        content: @Composable () -> Unit,
    ): Int {
        var key = -1
        key = Portal.add {
            var visible by remember { mutableStateOf(true) }
            Modal(
                visible = visible,
                onClose = { visible = false },
                title = title,
                footer = footer,
                closeOnAction = closeOnAction,
                maskClosable = maskClosable,
                modalType = ModalType.View,
                onAnimationEnd = { if (!it) Portal.remove(key) },
                content = content,
            )
        }
        return key
    }

    /** Show an alert and suspend until it closes. Returning false keeps it open. */
    suspend fun awaitAlert(
        title: String? = null,
        header: (@Composable () -> Unit)? = null,
        image: (@Composable () -> Unit)? = null,
        maskClosable: Boolean = false,
        closable: Boolean = false,
        onConfirm: suspend () -> Boolean = { true },
        content: @Composable () -> Unit,
    ) {
        awaitResult(title, header, image, maskClosable, closable, content) { locale, resolve ->
            listOf(ModalAction(locale.acknowledgeText, primary = true) {
                val accepted = onConfirm()
                if (accepted) resolve(true)
                accepted
            })
        }
    }

    /** Return true after confirming, or false after cancellation and dismissal. */
    suspend fun confirm(
        title: String? = null,
        onConfirm: suspend () -> Boolean = { true },
        content: @Composable () -> Unit,
    ): Boolean = awaitResult(title, null, null, false, false, content) { locale, resolve ->
        listOf(
            ModalAction(locale.okText, primary = true) {
                val accepted = onConfirm()
                if (accepted) resolve(true)
                accepted
            },
            ModalAction(locale.cancelText) { resolve(false); true },
        )
    }

    private suspend fun awaitResult(
        title: String?,
        header: (@Composable () -> Unit)?,
        image: (@Composable () -> Unit)?,
        maskClosable: Boolean,
        closable: Boolean,
        content: @Composable () -> Unit,
        actions: (ModalLocale, (Boolean) -> Unit) -> kotlin.collections.List<ModalAction>,
    ): Boolean {
        val result = CompletableDeferred<Boolean>()
        val key = Portal.add {
            var visible by remember { mutableStateOf(true) }
            var accepted by remember { mutableStateOf(false) }
            Modal(
                visible = visible,
                onClose = { visible = false },
                title = title,
                footer = actions(AntLocale.current.modal) { accepted = it },
                maskClosable = maskClosable,
                closable = closable,
                modalType = ModalType.View,
                header = header,
                image = image,
                closeOnAction = true,
                onAnimationEnd = { if (!it) result.complete(accepted) },
                content = content,
            )
        }
        return try {
            result.await()
        } finally {
            Portal.remove(key)
        }
    }

    private fun showWithDefaultAction(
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
            val actual = actions.ifEmpty { listOf(ModalAction(AntLocale.current.modal.okText, primary = true)) }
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
