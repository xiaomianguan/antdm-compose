package com.antdm.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

data class DialogAction(
    val text: String,
    val bold: Boolean = false,
    val danger: Boolean = false,
    val disabled: Boolean = false,
    val style: TextStyle = TextStyle.Default,
    val onPress: suspend () -> Boolean = { true },
)

/** A centered dialog. Returning false from an action keeps the dialog open. */
@Composable
fun Dialog(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    actions: kotlin.collections.List<ModalAction> = emptyList(),
    closeOnMaskClick: Boolean = false,
    actionRows: kotlin.collections.List<kotlin.collections.List<DialogAction>> = emptyList(),
    header: (@Composable () -> Unit)? = null,
    imageUrl: String? = null,
    closeOnAction: Boolean = true,
    afterClose: () -> Unit = {},
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    CenterPopup(visible, onClose, modifier, closeOnMaskClick, afterClose = afterClose) {
        BoxWithConstraints(Modifier.width(280.dp)) {
            val availableHeight = maxHeight
            Column(Modifier.fillMaxWidth().heightIn(max = availableHeight * 0.7f)) {
                if (imageUrl == null) Spacer(Modifier.height(20.dp))
                else Image(imageUrl, Modifier.fillMaxWidth().heightIn(max = availableHeight * 0.4f).padding(bottom = 12.dp))
                if (header != null) {
                    Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
                        header()
                    }
                }
                if (title != null) {
                    Text(
                        title, Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                        style = TextStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    )
                }
                if (content == null) Spacer(Modifier.height(12.dp))
                else Box(
                    Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, bottom = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ProvideAntTextStyle(
                        TextStyle(color = theme.colorTextBase, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center),
                    ) { content() }
                }
                val rows = actionRows.ifEmpty {
                    val mapped = actions.map { DialogAction(it.text, style = it.style, onPress = it.onPress) }
                    when {
                        mapped.isEmpty() -> emptyList()
                        mapped.size <= 2 -> listOf(mapped)
                        else -> mapped.map(::listOf)
                    }
                }
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, top = 0.5.dp)) {
                        row.forEachIndexed { index, action ->
                            val scope = rememberCoroutineScope()
                            var pending by remember { mutableStateOf(false) }
                            Box(
                                Modifier.weight(1f)
                                    .then(if (index < row.lastIndex) Modifier.sideBorders(theme.borderColorBase, end = 0.5.dp) else Modifier)
                                    .semantics { if (pending) stateDescription = "Loading" }
                                    .clickable(enabled = visible && !action.disabled && !pending, role = Role.Button) {
                                        if (pending) return@clickable
                                        pending = true
                                        scope.launch {
                                            try {
                                                if (action.onPress() && closeOnAction) onClose()
                                            } finally {
                                                pending = false
                                            }
                                        }
                                    }.padding(10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val color = when {
                                    action.disabled -> theme.colorTextDisabled
                                    action.danger -> theme.brandError
                                    else -> theme.brandPrimary
                                }
                                if (pending) DotLoading(color = color, height = 25.dp)
                                else Text(
                                    action.text,
                                    style = TextStyle(
                                        color = color, fontSize = 18.sp, lineHeight = 25.sp,
                                        fontWeight = if (action.bold) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                    ).merge(action.style),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

interface DialogHandle {
    fun close()
}

private val openDialogs = mutableSetOf<DialogHandle>()

/** Shows a dialog from an event callback and returns its dismissal handle. */
fun showDialog(
    title: String? = null,
    actionRows: kotlin.collections.List<kotlin.collections.List<DialogAction>> = emptyList(),
    header: (@Composable () -> Unit)? = null,
    imageUrl: String? = null,
    closeOnAction: Boolean = false,
    closeOnMaskClick: Boolean = false,
    afterClose: () -> Unit = {},
    content: (@Composable () -> Unit)? = null,
): DialogHandle {
    var visible by mutableStateOf(true)
    var key = -1
    var mounted = false
    val handle = object : DialogHandle {
        override fun close() {
            if (!visible) return
            visible = false
            if (!mounted) {
                openDialogs.remove(this)
                Portal.remove(key)
                afterClose()
            }
        }
    }
    key = Portal.add {
        DisposableEffect(Unit) {
            mounted = true
            onDispose { openDialogs.remove(handle) }
        }
        val defaults = getDefaultConfig()
        AntProvider(theme = defaults.theme, locale = defaults.locale, isRTL = defaults.isRTL, icons = defaults.icons) {
            Dialog(
                visible, handle::close, title = title, actionRows = actionRows,
                header = header, imageUrl = imageUrl, closeOnAction = closeOnAction,
                closeOnMaskClick = closeOnMaskClick,
                afterClose = {
                    Portal.remove(key)
                    afterClose()
                },
                content = content,
            )
        }
    }
    openDialogs.add(handle)
    return handle
}

/** Shows a localized single-action alert. */
fun showAlertDialog(
    title: String? = null,
    confirmText: String = getDefaultConfig().locale.dialogOkText,
    closeOnMaskClick: Boolean = false,
    afterClose: () -> Unit = {},
    onConfirm: suspend () -> Boolean = { true },
    content: @Composable () -> Unit,
): DialogHandle = showDialog(
    title = title,
    actionRows = listOf(listOf(DialogAction(confirmText, onPress = onConfirm))),
    closeOnAction = true,
    closeOnMaskClick = closeOnMaskClick,
    afterClose = afterClose,
    content = content,
)

/** Reports whether an imperative dialog was confirmed, once dismissal is complete. */
fun showConfirmDialog(
    title: String? = null,
    confirmText: String = getDefaultConfig().locale.confirmText,
    cancelText: String = getDefaultConfig().locale.cancelText,
    closeOnMaskClick: Boolean = false,
    onConfirm: suspend () -> Boolean = { true },
    onResult: (Boolean) -> Unit = {},
    content: @Composable () -> Unit,
): DialogHandle {
    var confirmed = false
    return showDialog(
        title = title,
        actionRows = listOf(listOf(
            DialogAction(cancelText),
            DialogAction(confirmText, bold = true) {
                val accepted = onConfirm()
                if (accepted) confirmed = true
                accepted
            },
        )),
        closeOnAction = true,
        closeOnMaskClick = closeOnMaskClick,
        afterClose = { onResult(confirmed) },
        content = content,
    )
}

fun clearDialogs() {
    openDialogs.toList().forEach(DialogHandle::close)
}
