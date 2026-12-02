package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/** Two or more dependent columns. Branch selection clears its previous descendants. */
@Composable
fun <T : Any> TreeSelect(
    options: kotlin.collections.List<PickerOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    onChange: (kotlin.collections.List<T>) -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    val selection = value ?: inner
    val theme = AntTheme.current
    val columns = buildList {
        var next = options
        while (next.isNotEmpty()) {
            val current = next.firstOrNull { it.value == selection.getOrNull(size) }
            add(next)
            next = current?.children.orEmpty()
        }
    }
    Row(modifier.fillMaxWidth().heightIn(max = 300.dp)) {
        columns.forEachIndexed { index, column ->
            Column(Modifier.weight(1f).fillMaxHeight().background(theme.fillBase).verticalScroll(rememberScrollState())) {
                column.forEach { option ->
                    ListItem(
                        arrow = if (option.children.isEmpty()) null else ListArrow.Horizontal,
                        backgroundColor = if (option.value == selection.getOrNull(index)) theme.fillSelection else theme.fillBase,
                        onPress = {
                            val next = selection.take(index) + option.value
                            if (value == null) inner = next
                            onChange(next)
                        },
                    ) { Text(option.label) }
                }
            }
        }
    }
}

/** A cascading selector that keeps its current level visible as dependent choices load. */
@Composable
fun <T : Any> CascaderView(
    options: kotlin.collections.List<PickerOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    placeholder: String = "Select",
    isDisabled: (PickerOption<T>) -> Boolean = { false },
    isLoading: (kotlin.collections.List<T>) -> Boolean = { false },
    optionContent: (@Composable (PickerOption<T>) -> Unit)? = null,
    onChange: (kotlin.collections.List<T>) -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    val selection = value ?: inner
    val levels = buildList {
        var current = options
        while (current.isNotEmpty()) {
            val index = size
            add(current)
            current = current.find { it.value == selection.getOrNull(index) }?.children.orEmpty()
        }
        if (isLoading(selection)) add(emptyList())
    }
    if (levels.isEmpty()) return
    var level by remember { mutableIntStateOf(0) }
    val activeLevel = level.coerceIn(levels.indices)
    val navigation = levels.mapIndexed { index, choices ->
        Tab(choices.find { it.value == selection.getOrNull(index) }?.label ?: placeholder, index.toString())
    }
    val theme = AntTheme.current
    Tabs(
        navigation, modifier.fillMaxWidth().height(324.dp), page = activeLevel,
        swipeable = false, tabBarTextStyle = TextStyle(fontSize = 14.sp),
        onTabClick = { _, index -> level = index },
    ) { _, page ->
        val choices = levels.getOrNull(page).orEmpty()
        if (choices.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                for (width in listOf(0.8f, 0.8f, 0.9f, 0.6f)) {
                    Skeleton(Modifier.fillMaxWidth(width).height(18.dp), radius = 2.dp)
                }
            }
        } else {
            LazyColumn {
                items(choices) { option ->
                    val selected = option.value == selection.getOrNull(page)
                    ListItem(
                        disabled = isDisabled(option),
                        arrow = null,
                        onPress = {
                            val next = selection.take(page) + option.value
                            if (value == null) inner = next
                            onChange(next)
                            if (option.children.isNotEmpty() || isLoading(next)) level = page + 1
                        },
                        extra = {
                            if (selected) Icon(MobileIcon.CheckOutline, size = 18.sp, color = theme.brandPrimary)
                        },
                    ) {
                        if (optionContent != null) optionContent(option)
                        else Text(option.label, style = TextStyle(fontSize = 14.sp, color = if (selected) theme.brandPrimary else theme.colorTextBase))
                    }
                }
            }
        }
    }
}

@Composable
fun <T : Any> Cascader(
    visible: Boolean,
    options: kotlin.collections.List<PickerOption<T>>,
    onClose: () -> Unit,
    onConfirm: (kotlin.collections.List<T>) -> Unit,
    value: kotlin.collections.List<T> = emptyList(),
    title: String = "Select",
    placeholder: String = "Select",
    cancelText: String = "Cancel",
    confirmText: String = "Confirm",
    isDisabled: (PickerOption<T>) -> Boolean = { false },
    isLoading: (kotlin.collections.List<T>) -> Boolean = { false },
    optionContent: (@Composable (PickerOption<T>) -> Unit)? = null,
    afterClose: () -> Unit = {},
    onSelect: (kotlin.collections.List<T>) -> Unit = {},
) {
    var selection by remember(value) { mutableStateOf(value) }
    LaunchedEffect(visible, value) { if (visible) selection = value }
    Popup(visible, onClose, closeOnMaskClick = true, afterClose = afterClose) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            NavBar(
                title,
                left = { Button(cancelText, size = ButtonSize.Small, fill = ButtonFill.None, onPress = onClose) },
                right = { Button(confirmText, size = ButtonSize.Small, fill = ButtonFill.None, onPress = {
                    onConfirm(selection)
                    onClose()
                }) },
            )
            CascaderView(
                options, value = selection, placeholder = placeholder,
                isDisabled = isDisabled, isLoading = isLoading, optionContent = optionContent,
                onChange = {
                    selection = it
                    onSelect(it)
                },
            )
        }
    }
}

/** Opens a Cascader from an event callback and reports null on cancellation. */
fun <T : Any> showCascader(
    options: kotlin.collections.List<PickerOption<T>>,
    title: String = "Select",
    placeholder: String = "Select",
    isDisabled: (PickerOption<T>) -> Boolean = { false },
    onResult: (kotlin.collections.List<T>?) -> Unit,
) {
    var visible by mutableStateOf(true)
    var result: kotlin.collections.List<T>? = null
    var key = -1
    key = Portal.add {
        Cascader(
            visible, options, onClose = { visible = false }, onConfirm = { result = it },
            title = title, placeholder = placeholder, isDisabled = isDisabled,
            afterClose = {
                Portal.remove(key)
                onResult(result)
            },
        )
    }
}
