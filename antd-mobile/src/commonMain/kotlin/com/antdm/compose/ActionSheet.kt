package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

data class ShareActionSheetOptions(
    val message: String? = null,
    val title: String? = null,
    val url: String? = null,
    val excludedActivityTypes: kotlin.collections.List<String> = emptyList(),
)

/** Imperative action and native share sheets. */
object ActionSheet {
    private var active: (() -> Unit)? = null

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
