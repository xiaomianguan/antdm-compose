package com.antdm.compose.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class DateLabels(
    val year: String,
    val month: String,
    val day: String,
    val hour: String,
    val minute: String,
    val second: String,
    val am: String,
    val pm: String,
    val tillNow: String = "Till Now",
)

@Immutable
data class DatePickerLocale(val okText: String, val dismissText: String, val extra: String, val labels: DateLabels)

@Immutable
data class InputItemLocale(val confirmLabel: String, val backspaceLabel: String, val cancelKeyboardLabel: String)

@Immutable
data class ModalLocale(
    val okText: String,
    val cancelText: String,
    val buttonText: String,
    val acknowledgeText: String = okText,
)

@Immutable
data class PaginationLocale(val prevText: String, val nextText: String)

@Immutable
data class PickerLocale(val okText: String, val dismissText: String, val extra: String)

@Immutable
data class SearchBarLocale(val cancelText: String)

@Immutable
data class ListViewLocale(
    val done: String,
    val loading: String,
    val refreshableTitlePull: String,
    val refreshableTitleRelease: String,
    val refreshableTitleRefreshing: String,
    val noData: String,
)

/** Form strings; [validateMessages] keys are rc-field-form message paths such as `string.min`. */
@Immutable
data class FormLocale(val optional: String, val validateMessages: Map<String, String>, val required: String = "(required)")

/** Port of the `Locale` interface from `locale-provider/index.tsx`. */
@Immutable
data class AntLocale(
    val locale: String,
    val datePicker: DatePickerLocale,
    val datePickerView: DateLabels,
    val inputItem: InputItemLocale,
    val modal: ModalLocale,
    val pagination: PaginationLocale,
    val picker: PickerLocale,
    val searchBar: SearchBarLocale,
    val listView: ListViewLocale,
    val form: FormLocale,
    val errorBlock: ErrorBlockLocale = enUSErrorBlock,
    val dialogOkText: String = "OK",
    val confirmText: String = "Confirm",
    val cancelText: String = "Cancel",
) {
    companion object {
        val current: AntLocale
            @Composable @ReadOnlyComposable get() = LocalAntLocale.current
    }
}

/** Components fall back to zh_CN when no locale is provided, exactly like the RN library. */
val LocalAntLocale = staticCompositionLocalOf { zhCN }
