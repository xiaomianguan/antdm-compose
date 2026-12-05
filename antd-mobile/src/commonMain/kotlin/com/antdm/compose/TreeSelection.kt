package com.antdm.compose

import androidx.compose.runtime.CompositionLocalProvider

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.foundation.layout.widthIn

import androidx.compose.ui.unit.Dp

import com.antdm.compose.locale.AntLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/** Dependent columns with a fixed depth. Selecting a branch clears its previous descendants. */
@Composable
fun <T : Any> TreeSelect(
    options: kotlin.collections.List<PickerOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    onChangeWithOptions: ((kotlin.collections.List<T>, kotlin.collections.List<PickerOption<T>>) -> Unit)? = null,
    onChange: (kotlin.collections.List<T>) -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    val selection = value ?: inner
    val theme = AntTheme.current
    val depth = remember(options) { treeDepth(options) }
    val path = mutableListOf<PickerOption<T>>()
    var choices = options
    val columns = List(depth) { index ->
        val column = choices
        val selected = column.firstOrNull { it.value == selection.getOrNull(index) }
        if (selected != null) path.add(selected)
        choices = selected?.children.orEmpty()
        column
    }
    Row(modifier.fillMaxWidth().heightIn(max = 300.dp).background(Color.White)) {
        columns.forEachIndexed { index, column ->
            val weight = if (depth == 2 && index == 1) 2f else 1f
            val surface = if (index < 2) theme.fillGrey else Color.White
            LazyColumn(Modifier.weight(weight).fillMaxHeight().background(surface)) {
                items(column, key = { it.value }) { option ->
                    val selected = option.value == path.getOrNull(index)?.value
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 50.dp)
                            .background(if (selected) Color.White else surface)
                            .selectable(selected = selected, role = Role.RadioButton) {
                                if (!selected) {
                                    val nextPath = path.take(index) + option
                                    val next = nextPath.map { it.value }
                                    if (value == null) inner = next
                                    onChange(next)
                                    onChangeWithOptions?.invoke(next, nextPath)
                                }
                            }.padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            option.label,
                            style = TextStyle(
                                fontSize = 13.sp,
                                color = if (selected) theme.brandPrimary else theme.colorTextBase,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            ),
                        )
                    }
                }
            }
        }
    }
}

private fun <T> treeDepth(options: kotlin.collections.List<PickerOption<T>>): Int =
    options.maxOfOrNull { 1 + treeDepth(it.children) } ?: 0

/**
 * A cascading selector that keeps its current level visible as dependent choices load.
 * [height] is the options area height (upstream `--height`): null sizes it to the options,
 * a fixed height scrolls them. [placeholder] defaults to the locale's Cascader placeholder.
 */
@Composable
fun <T : Any> CascaderView(
    options: kotlin.collections.List<PickerOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    placeholder: String = AntLocale.current.cascaderPlaceholder,
    height: Dp? = null,
    /** Upstream `loading`: shows the skeleton in place of the options. */
    loading: Boolean = false,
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
    // Upstream renders `<Tabs stretch={false}>` with one tab per level and only the active
    // level's options, so the view sizes to its content unless [height] is set.
    Column(modifier.fillMaxWidth()) {
        TabsStrip(
            navigation, selectedIndex = activeLevel, stretch = false,
            textStyle = TextStyle(fontSize = 14.sp),
            onSelect = { _, index -> level = index },
            renderTitle = { tab ->
                Text(tab.title, Modifier.widthIn(max = 84.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
        )
        val page = activeLevel
        val choices = if (loading) emptyList() else levels.getOrNull(page).orEmpty()
        if (choices.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().let { if (height != null) it.height(height) else it }.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                for (width in listOf(0.8f, 0.8f, 0.9f, 0.6f)) {
                    Skeleton(Modifier.fillMaxWidth(width).height(18.dp), radius = 2.dp)
                }
            }
        } else {
            val renderOption: @Composable (PickerOption<T>) -> Unit = { option ->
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
                    else Text(option.label, style = TextStyle(fontSize = 14.sp, lineHeight = 21.sp, color = if (selected) theme.brandPrimary else theme.colorTextBase))
                }
            }
            // `.adm-cascader-view-content > .adm-check-list`: no inner, top or bottom borders.
            if (height != null) {
                CompositionLocalProvider(LocalListItemBorders provides false) {
                    LazyColumn(Modifier.fillMaxWidth().height(height)) { items(choices) { renderOption(it) } }
                }
            } else {
                CompositionLocalProvider(LocalListItemBorders provides false) {
                    Column(Modifier.fillMaxWidth()) { choices.forEach { renderOption(it) } }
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
    placeholder: String = AntLocale.current.cascaderPlaceholder,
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
                options, value = selection, placeholder = placeholder, height = 310.dp,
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
    title: String = "",
    placeholder: String? = null,
    isDisabled: (PickerOption<T>) -> Boolean = { false },
    onResult: (kotlin.collections.List<T>?) -> Unit,
) {
    var visible by mutableStateOf(true)
    var result: kotlin.collections.List<T>? = null
    var key = -1
    key = Portal.add {
        Cascader(
            visible, options, onClose = { visible = false }, onConfirm = { result = it },
            title = title, placeholder = placeholder ?: AntLocale.current.cascaderPlaceholder, isDisabled = isDisabled,
            afterClose = {
                Portal.remove(key)
                onResult(result)
            },
        )
    }
}
