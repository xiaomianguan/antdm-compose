package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

data class PickerOption<T>(
    val label: String,
    val value: T,
    val children: kotlin.collections.List<PickerOption<T>> = emptyList(),
)

sealed interface PickerData<T> {
    data class Independent<T>(val columns: kotlin.collections.List<kotlin.collections.List<PickerOption<T>>>) : PickerData<T>
    data class Cascading<T>(
        val options: kotlin.collections.List<PickerOption<T>>,
        val preserveColumnCount: Boolean = false,
        val minimumColumns: Int = 1,
    ) : PickerData<T>
}

internal class DependentPickerData<T>(
    val preserveColumnCount: Boolean = false,
    val options: (prefix: kotlin.collections.List<T>) -> kotlin.collections.List<PickerOption<T>>,
) : PickerData<T>

data class PickerSelection<T>(
    val values: kotlin.collections.List<T>,
    val items: kotlin.collections.List<PickerOption<T>>,
    val columns: kotlin.collections.List<kotlin.collections.List<PickerOption<T>>>,
)

private fun <T> PickerData<T>.resolve(values: kotlin.collections.List<T>, cols: Int): PickerSelection<T> {
    val columns = when (this) {
        is PickerData.Independent -> columns.take(cols.coerceAtLeast(0)).takeWhile { it.isNotEmpty() }
        is DependentPickerData -> buildList {
            val prefix = mutableListOf<T>()
            while (size < cols) {
                val column = options(prefix)
                if (column.isEmpty()) break
                add(column)
                val requested = values.getOrNull(prefix.size)
                prefix.add((column.firstOrNull { it.value == requested } ?: column.first()).value)
            }
            if (preserveColumnCount && isNotEmpty()) {
                repeat(cols - size) { add(emptyList()) }
            }
        }
        is PickerData.Cascading -> buildList {
            var current = options
            while (current.isNotEmpty() && size < cols) {
                val requested = values.getOrNull(size)
                add(current)
                val selected = current.firstOrNull { it.value == requested } ?: current.first()
                current = selected.children
            }
            if (preserveColumnCount && options.isNotEmpty()) {
                val depth = maxOf(options.cascadeDepth(), minimumColumns).coerceAtMost(cols).coerceAtLeast(size)
                repeat(depth - size) { add(emptyList()) }
            }
        }
    }
    val items = columns.mapIndexedNotNull { index, column ->
        column.firstOrNull { it.value == values.getOrNull(index) } ?: column.firstOrNull()
    }
    return PickerSelection(items.map { it.value }, items, columns)
}

private fun kotlin.collections.List<PickerOption<*>>.cascadeDepth(): Int =
    if (isEmpty()) 0 else 1 + maxOf { it.children.cascadeDepth() }

/** Inline wheel picker for independent columns or cascading choices. */
@Composable
fun <T> PickerView(
    data: PickerData<T>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    cols: Int = Int.MAX_VALUE,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    itemStyle: TextStyle = TextStyle.Default,
    activeItemStyle: TextStyle = TextStyle.Default,
    numberOfLines: Int = 1,
    loading: Boolean? = null,
    loadingContent: (@Composable () -> Unit)? = null,
    renderLabel: (@Composable (PickerOption<T>, Int, Int) -> Unit)? = null,
    renderMask: (@Composable (Boolean) -> Unit)? = null,
    onChange: (PickerSelection<T>) -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    val actual = data.resolve(value ?: inner, cols)
    PickerWheels(
        actual, modifier, itemHeight, itemStyle, activeItemStyle, numberOfLines,
        loading, loadingContent, renderLabel, renderMask,
    ) { index, selected ->
        val nextValues = actual.values.toMutableList().apply { this[index] = selected }
        val next = data.resolve(nextValues, cols)
        if (value == null) inner = next.values
        onChange(next)
    }
}

@Composable
fun <T> Picker(
    data: PickerData<T>,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    cols: Int = Int.MAX_VALUE,
    visible: Boolean? = null,
    title: String? = null,
    extra: String? = null,
    okText: String? = null,
    dismissText: String? = null,
    disabled: Boolean = LocalAntDisabled.current,
    loading: Boolean? = null,
    modalType: ModalType = ModalType.Portal,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    wheelModifier: Modifier = Modifier,
    renderLabel: (@Composable (PickerOption<T>, Int, Int) -> Unit)? = null,
    format: (kotlin.collections.List<String>) -> String = { it.joinToString(",") },
    onChange: (PickerSelection<T>) -> Unit = {},
    onPickerChange: (PickerSelection<T>) -> Unit = {},
    onVisibleChange: (Boolean) -> Unit = {},
    onOk: (PickerSelection<T>) -> Unit = {},
    onDismiss: () -> Unit = {},
    onClose: () -> Unit = {},
    trigger: (@Composable (extra: String, open: () -> Unit) -> Unit)? = null,
) {
    val theme = AntTheme.current
    val locale = AntLocale.current.picker
    val focus = LocalFocusManager.current
    var internalVisible by remember { mutableStateOf(false) }
    var internalValue by remember { mutableStateOf(defaultValue) }
    val committed = value ?: internalValue
    val isVisible = visible ?: internalVisible
    var working by remember { mutableStateOf(committed) }
    LaunchedEffect(isVisible, committed) {
        if (isVisible) working = committed
    }
    val selection = data.resolve(working, cols)

    fun setVisible(next: Boolean) {
        if (next) working = committed
        if (visible == null) internalVisible = next
        onVisibleChange(next)
        if (!next) onClose()
    }
    fun dismiss() {
        onDismiss()
        setVisible(false)
    }

    LaunchedEffect(isVisible) {
        if (isVisible) focus.clearFocus()
    }
    val displayValue = if (committed.isEmpty()) "" else data.resolve(committed, cols).items.let { format(it.map { option -> option.label }) }
    trigger?.invoke(displayValue.ifEmpty { extra ?: locale.extra }) {
        if (!disabled) setVisible(true)
    }
    Modal(
        visible = isVisible,
        onClose = { setVisible(false) },
        popup = true,
        maskClosable = true,
        modalType = modalType,
        animation = ModalAnimation.SlideUp,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().height(theme.pickerHeaderHeight)
                    .sideBorders(theme.borderColorThin, bottom = hairlineWidth()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val actionStyle = TextStyle(color = theme.brandPrimary, fontSize = theme.fontSizeHeading)
                Box(
                    Modifier.weight(1f).height(theme.pickerHeaderHeight)
                        .clickable(role = Role.Button, onClick = ::dismiss),
                    contentAlignment = Alignment.Center,
                ) { Text(dismissText ?: locale.dismissText, style = actionStyle) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    title?.let { Text(it, style = TextStyle(color = theme.colorTextCaption, fontSize = theme.fontSizeHeading)) }
                }
                Box(
                    Modifier.weight(1f).height(theme.pickerHeaderHeight).clickable(
                        enabled = loading != true && selection.items.isNotEmpty(),
                        role = Role.Button,
                    ) {
                        if (value == null) internalValue = selection.values
                        onOk(selection)
                        onChange(selection)
                        setVisible(false)
                    },
                    contentAlignment = Alignment.Center,
                ) { Text(okText ?: locale.okText, style = actionStyle) }
            }
            PickerWheels(
                selection, wheelModifier, itemHeight, TextStyle.Default, TextStyle.Default,
                1, loading, null, renderLabel, null,
            ) { index, item ->
                val next = data.resolve(selection.values.toMutableList().apply { this[index] = item }, cols)
                working = next.values
                onPickerChange(next)
            }
        }
    }
}

@Composable
private fun <T> PickerWheels(
    selection: PickerSelection<T>,
    modifier: Modifier,
    itemHeight: Dp,
    itemStyle: TextStyle,
    activeItemStyle: TextStyle,
    numberOfLines: Int,
    loading: Boolean?,
    loadingContent: (@Composable () -> Unit)?,
    renderLabel: (@Composable (PickerOption<T>, Int, Int) -> Unit)?,
    renderMask: (@Composable (Boolean) -> Unit)?,
    onSelect: (Int, T) -> Unit,
) {
    val theme = AntTheme.current
    val line = hairlineWidth()
    val haptics = LocalAntHaptics.current
    val height = itemHeight.coerceAtLeast(1.dp)
    BoxWithConstraints(modifier.fillMaxWidth().height(240.dp).background(theme.fillBase)) {
        if (loading ?: selection.columns.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (loadingContent != null) loadingContent() else ActivityIndicator()
            }
        } else {
            val padding = ((maxHeight - height) / 2).coerceAtLeast(0.dp)
            Row(Modifier.fillMaxSize()) {
                selection.columns.forEachIndexed { columnIndex, items ->
                    if (items.isEmpty()) {
                        Spacer(Modifier.weight(1f))
                        return@forEachIndexed
                    }
                    PickerWheel(
                        items, selection.items[columnIndex], height, padding, Modifier.weight(1f),
                        itemStyle, activeItemStyle, numberOfLines,
                        renderLabel?.let { renderer -> { item, index -> renderer(item, index, columnIndex) } },
                    ) { chosen ->
                        onSelect(columnIndex, chosen)
                        haptics?.invoke(HapticsComponent.Picker)
                    }
                }
            }
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    if (renderMask != null) renderMask(true)
                    else Box(Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(theme.fillBase, theme.fillBase.copy(alpha = 0.6f))),
                    ))
                }
                Box(Modifier.fillMaxWidth().height(height).sideBorders(theme.borderColorThin, top = line, bottom = line))
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    if (renderMask != null) renderMask(false)
                    else Box(Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(theme.fillBase.copy(alpha = 0.6f), theme.fillBase)),
                    ))
                }
            }
        }
    }
}

@Composable
private fun <T> PickerWheel(
    items: kotlin.collections.List<PickerOption<T>>,
    selected: PickerOption<T>,
    itemHeight: Dp,
    verticalPadding: Dp,
    modifier: Modifier,
    itemStyle: TextStyle,
    activeStyle: TextStyle,
    numberOfLines: Int,
    renderLabel: (@Composable (PickerOption<T>, Int) -> Unit)?,
    onSelect: (T) -> Unit,
) {
    val theme = AntTheme.current
    val index = items.indexOf(selected).coerceAtLeast(0)
    val pager = rememberPagerState(initialPage = index) { items.size }
    val scope = rememberCoroutineScope()
    val latestItems by rememberUpdatedState(items)
    val latestSelected by rememberUpdatedState(selected.value)
    val latestOnSelect by rememberUpdatedState(onSelect)

    LaunchedEffect(index, items) {
        if (pager.settledPage != index) pager.scrollToPage(index)
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { settled ->
            val item = latestItems.getOrNull(settled)
            if (item != null && item.value != latestSelected) latestOnSelect(item.value)
        }
    }
    VerticalPager(
        state = pager,
        modifier = modifier.fillMaxSize(),
        pageSize = PageSize.Fixed(itemHeight),
        contentPadding = PaddingValues(vertical = verticalPadding),
    ) { page ->
        val item = items[page]
        Box(
            Modifier.fillMaxSize()
                .clickable { scope.launch { pager.animateScrollToPage(page) } }
                .semantics { this.selected = item == selected }
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (renderLabel != null) renderLabel(item, page)
            else {
                val base = TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeCaption, textAlign = TextAlign.Center).merge(itemStyle)
                Text(
                    item.label,
                    style = if (item == selected) base.merge(activeStyle) else base,
                    maxLines = numberOfLines.coerceAtLeast(1),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
