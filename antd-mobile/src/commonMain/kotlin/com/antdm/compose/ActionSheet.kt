package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.PlatformShare
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

data class ActionSheetOptions(
    val options: kotlin.collections.List<String>,
    val title: String? = null,
    val message: String? = null,
    val cancelButtonIndex: Int? = null,
    val destructiveButtonIndices: Set<Int> = emptySet(),
)

data class ActionSheetAction(
    val key: String,
    val text: String,
    val description: String? = null,
    val disabled: Boolean = false,
    val danger: Boolean = false,
    val bold: Boolean = false,
    val onClick: () -> Unit = {},
)

interface ActionSheetHandle {
    fun close()
}

data class ShareActionSheetOptions(
    val message: String? = null,
    val title: String? = null,
    val url: String? = null,
    val excludedActivityTypes: kotlin.collections.List<String> = emptyList(),
)

/** Imperative action and native share sheets. */
object ActionSheet {
    private var active: (() -> Unit)? = null

    fun show(
        actions: kotlin.collections.List<ActionSheetAction>,
        extra: String? = null,
        cancelText: String? = null,
        closeOnAction: Boolean = false,
        onAction: (ActionSheetAction) -> Unit = {},
        onClose: () -> Unit = {},
        afterClose: () -> Unit = {},
    ): ActionSheetHandle {
        var visible by mutableStateOf(true)
        val handle = object : ActionSheetHandle {
            override fun close() {
                if (!visible) return
                visible = false
                onClose()
            }
        }
        var key = -1
        key = Portal.add {
            ActionSheet(
                visible = visible,
                actions = actions,
                onClose = handle::close,
                extra = extra,
                cancelText = cancelText,
                closeOnAction = closeOnAction,
                onAction = onAction,
                afterClose = {
                    Portal.remove(key)
                    afterClose()
                },
            )
        }
        return handle
    }

    fun showActionSheetWithOptions(config: ActionSheetOptions, callback: (Int) -> Unit): Int {
        close()
        var key = -1
        var shown by mutableStateOf(true)
        val dismiss: () -> Unit = { shown = false }
        active = dismiss
        key = Portal.add {
            ActionSheet(shown, config, onAnimationEnd = { visible ->
                if (!visible) {
                    if (active === dismiss) active = null
                    Portal.remove(key)
                }
            }, onSelect = { index ->
                dismiss()
                callback(index)
            })
        }
        return key
    }

    fun close() { active?.invoke(); active = null }

    fun showShareActionSheetWithOptions(
        config: ShareActionSheetOptions,
        onFailure: (Throwable) -> Unit = {},
        onResult: (shared: Boolean, activityType: String?) -> Unit = { _, _ -> },
    ) {
        var key = -1
        key = Portal.add {
            PlatformShare(config, onFailure = {
                Portal.remove(key)
                onFailure(it)
            }, onResult = { shared, type ->
                Portal.remove(key)
                onResult(shared, type)
            })
        }
    }
}

@Composable
fun ActionSheet(
    visible: Boolean,
    config: ActionSheetOptions,
    onAnimationEnd: (Boolean) -> Unit = {},
    onSelect: (Int) -> Unit,
) {
    val theme = AntTheme.current
    val cancel = { onSelect(config.cancelButtonIndex ?: -1) }
    Modal(
        visible, cancel, popup = true, maskClosable = true, modalType = ModalType.View,
        animation = ModalAnimation.SlideUp, animationDurationMillis = 200, onAnimationEnd = onAnimationEnd,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            config.title?.let {
                Box(Modifier.fillMaxWidth().padding(vertical = theme.hSpacingLg), contentAlignment = Alignment.Center) {
                    Text(it, style = TextStyle(color = theme.colorTextBase, fontWeight = FontWeight.Medium))
                }
            }
            config.message?.let {
                Text(it, Modifier.fillMaxWidth().padding(bottom = theme.hSpacingLg), style = TextStyle(textAlign = TextAlign.Center))
            }
            config.options.forEachIndexed { index, label ->
                if (index == config.cancelButtonIndex) {
                    Box(Modifier.fillMaxWidth().height(theme.vSpacingMd).background(theme.fillGrey)
                        .sideBorders(theme.borderColorBase, top = 1.dp))
                }
                val press = rememberPressState()
                Box(
                    Modifier.fillMaxWidth().height(theme.actionsheetItemHeight)
                        .background(if (press.pressed) theme.fillTap else theme.fillBase)
                        .sideBorders(theme.borderColorBase, top = 1.dp)
                        .rnPressable(press, onPress = { onSelect(index) }),
                    contentAlignment = Alignment.Center,
                ) {
                    val destructive = index in config.destructiveButtonIndices
                    Text(label, style = if (destructive) {
                        TextStyle(color = theme.brandError, fontSize = theme.actionsheetItemFontSize)
                    } else TextStyle(color = theme.colorTextBase))
                }
            }
        }
    }
}


/** Controlled action sheet using the web component's rows and bottom sheet. */
@Composable
fun ActionSheet(
    visible: Boolean,
    actions: kotlin.collections.List<ActionSheetAction>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    extra: String? = null,
    cancelText: String? = null,
    closeOnAction: Boolean = false,
    closeOnMaskClick: Boolean = true,
    safeArea: Boolean = true,
    onAction: (ActionSheetAction) -> Unit = {},
    afterClose: () -> Unit = {},
) {
    val theme = AntTheme.current
    Popup(
        visible,
        onClose,
        modifier.clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
        closeOnMaskClick = closeOnMaskClick,
        afterClose = afterClose,
    ) {
        Column(
            (if (safeArea) Modifier.navigationBarsPadding() else Modifier)
                .fillMaxWidth().verticalScroll(rememberScrollState()),
        ) {
            if (extra != null) {
                Text(
                    extra,
                    Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, bottom = 1.dp)
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    style = TextStyle(color = theme.colorTextCaption, fontSize = 15.sp, textAlign = TextAlign.Center),
                )
            }
            for (action in actions) {
                WebActionSheetRow(action) {
                    action.onClick()
                    onAction(action)
                    if (closeOnAction) onClose()
                }
            }
            if (!cancelText.isNullOrEmpty()) {
                Box(Modifier.fillMaxWidth().height(8.dp).background(theme.fillGrey))
                WebActionSheetRow(ActionSheetAction("cancel", cancelText), onPress = onClose)
            }
        }
    }
}

@Composable
private fun WebActionSheetRow(action: ActionSheetAction, onPress: () -> Unit) {
    val theme = AntTheme.current
    val press = rememberPressState()
    Column(
        Modifier.fillMaxWidth()
            .background(if (press.pressed) theme.borderColorBase else theme.fillBase)
            .sideBorders(theme.borderColorBase, bottom = 1.dp)
            .alpha(if (action.disabled) 0.4f else 1f)
            .rnPressable(press, enabled = !action.disabled, onPress = onPress)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            action.text,
            style = TextStyle(
                color = if (action.danger) theme.brandError else theme.colorTextBase,
                fontSize = 18.sp,
                fontWeight = if (action.bold) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
            ),
        )
        action.description?.let {
            Text(
                it,
                Modifier.padding(top = 4.dp),
                style = TextStyle(color = theme.colorTextCaption, fontSize = 14.sp, textAlign = TextAlign.Center),
            )
        }
    }
}
