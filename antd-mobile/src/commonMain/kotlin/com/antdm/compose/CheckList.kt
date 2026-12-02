package com.antdm.compose

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

data class CheckListOption<T : Any>(
    val value: T,
    val title: String,
    val disabled: Boolean = false,
    val readOnly: Boolean = false,
)

@Composable
fun <T : Any> CheckList(
    options: kotlin.collections.List<CheckListOption<T>>,
    modifier: Modifier = Modifier,
    value: Set<T>? = null,
    defaultValue: Set<T> = emptySet(),
    multiple: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    readOnly: Boolean = false,
    activeIcon: @Composable () -> Unit = LocalAntIcons.current.checkListActive ?: {
        Icon(MobileIcon.CheckOutline, size = 18.sp, color = AntTheme.current.brandPrimary)
    },
    extra: (@Composable (CheckListOption<T>) -> Unit)? = null,
    trailingContent: (@Composable (CheckListOption<T>, Boolean) -> Unit)? = null,
    onChange: (Set<T>) -> Unit = {},
) {
    var selection by remember { mutableStateOf(defaultValue) }
    val selected = value ?: selection
    List(modifier) {
        options.forEach { item ->
            val active = item.value in selected
            val change: (() -> Unit)? = if (readOnly || item.readOnly) null else ({
                val updated = when {
                    active -> selected - item.value
                    multiple -> selected + item.value
                    else -> setOf(item.value)
                }
                if (value == null) selection = updated
                onChange(updated)
            })
            ListItem(
                modifier = Modifier.semantics { this.selected = active },
                onPress = change,
                disabled = disabled || item.disabled,
                arrow = null,
                extra = {
                    if (trailingContent != null) trailingContent(item, active)
                    else {
                        extra?.invoke(item)
                        if (active) activeIcon()
                    }
                },
            ) { Text(item.title) }
        }
    }
}
