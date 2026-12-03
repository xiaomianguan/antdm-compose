package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.antdm.compose.theme.AntTheme

/** Inline cascading wheels. Branch selection controls the following columns. */
@Composable
fun <T> CascadePickerView(
    options: kotlin.collections.List<PickerOption<T>>,
    modifier: Modifier = Modifier,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    minimumColumns: Int = 1,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    itemStyle: TextStyle = TextStyle.Default,
    mouseWheel: Boolean = false,
    onChange: (PickerSelection<T>) -> Unit = {},
) {
    val data = remember(options, minimumColumns) { PickerData.Cascading(options, true, minimumColumns) }
    PickerView(
        data, modifier, value, defaultValue, itemHeight = itemHeight, itemStyle = itemStyle,
        mouseWheel = mouseWheel, onChange = onChange,
    )
}

/** Cascading wheels presented in a sheet. [onSelect] reports the live path before confirmation. */
@Composable
fun <T> CascadePicker(
    options: kotlin.collections.List<PickerOption<T>>,
    value: kotlin.collections.List<T>? = null,
    defaultValue: kotlin.collections.List<T> = emptyList(),
    visible: Boolean? = null,
    minimumColumns: Int = 1,
    title: String? = null,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    wheelModifier: Modifier = Modifier,
    onVisibleChange: (Boolean) -> Unit = {},
    onConfirm: (PickerSelection<T>) -> Unit = {},
    onSelect: (PickerSelection<T>) -> Unit = {},
    onClose: () -> Unit = {},
    mouseWheel: Boolean = false,
    trigger: (@Composable (label: String, open: () -> Unit) -> Unit)? = null,
) {
    val data = remember(options, minimumColumns) { PickerData.Cascading(options, true, minimumColumns) }
    Picker(
        data = data,
        value = value,
        defaultValue = defaultValue,
        visible = visible,
        title = title,
        itemHeight = itemHeight,
        wheelModifier = wheelModifier,
        onVisibleChange = onVisibleChange,
        onOk = onConfirm,
        onPickerChange = onSelect,
        onClose = onClose,
        mouseWheel = mouseWheel,
        trigger = trigger,
    )
}
