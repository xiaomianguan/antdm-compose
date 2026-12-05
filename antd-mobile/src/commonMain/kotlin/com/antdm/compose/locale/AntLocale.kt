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
    val calendar: CalendarLocale = calendarLocaleFor(locale),
    /** Web `locale.Cascader.placeholder`. */
    val cascaderPlaceholder: String = cascaderPlaceholderFor(locale),
) {
    companion object {
        val current: AntLocale
            @Composable @ReadOnlyComposable get() = LocalAntLocale.current
    }
}

/** Components fall back to zh_CN when no locale is provided, exactly like the RN library. */
val LocalAntLocale = staticCompositionLocalOf { zhCN }

/** Web `locale.Calendar` strings used by [com.antdm.compose.Calendar] and the calendar pickers. */
@Immutable
data class CalendarLocale(
    /** Weekday marks starting on Monday (upstream order). */
    val markItems: kotlin.collections.List<String>,
    /** Title template with `${'$'}{year}` and `${'$'}{month}` placeholders. */
    val yearAndMonth: String,
    val title: String = "Date selection",
    val confirm: String = "Confirm",
    val start: String = "start",
    val end: String = "end",
    val startAndEnd: String = "start/end",
    val today: String = "today",
) {
    fun title(year: Int, month: Int): String =
        yearAndMonth.replace("\${year}", year.toString()).replace("\${month}", month.toString())

    /** Marks ordered for the given first weekday. */
    fun marks(mondayFirst: Boolean): kotlin.collections.List<String> =
        if (mondayFirst) markItems else listOf(markItems.last()) + markItems.dropLast(1)
}

private val ChineseMarks = listOf("一", "二", "三", "四", "五", "六", "日")

/**
 * Upstream `src/locales` Calendar values, keyed by [AntLocale.locale]. Locales that upstream
 * leaves partially translated inherit the English base strings, as they do on the web.
 */
internal fun calendarLocaleFor(code: String): CalendarLocale {
    val normalized = code.replace('-', '_')
    return when {
        normalized == "zh_CN" || normalized == "zh" -> CalendarLocale(
            ChineseMarks, "\${year}年\${month}月", "日期选择", "确认", "开始", "结束", "开始/结束", "今日",
        )
        normalized.startsWith("zh") -> CalendarLocale(ChineseMarks, "\${year}年\${month}月")
        normalized.startsWith("ru") -> CalendarLocale(
            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"), "\${year}/\${month}",
            "Выбор даты", "Подтвердить", "начало", "конец", "начало/конец", "сегодня",
        )
        normalized.startsWith("es") -> CalendarLocale(listOf("Lun", "Mar", "Mie", "Jue", "Vie", "Sab", "Dom"), "\${year}/\${month}")
        normalized.startsWith("pt") -> CalendarLocale(listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"), "\${month}/\${year}")
        normalized.startsWith("fa") -> CalendarLocale(
            listOf("شنبه", "یک‌شنبه", "دو‌شنبه", "سه‌شنبه", "چهار‌شنبه", "پنج‌نشبه", "جمعه"), "\${year}/\${month}",
        )
        normalized.startsWith("ko") -> CalendarLocale(listOf("월", "화", "수", "목", "금", "토", "일"), "\${year}년 \${month}월")
        else -> CalendarLocale(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), "\${year}/\${month}")
    }
}

/** Upstream `src/locales` Cascader placeholders, keyed by [AntLocale.locale]. */
internal fun cascaderPlaceholderFor(code: String): String {
    val c = code.replace('-', '_')
    return when {
        c == "zh_CN" || c == "zh" -> "请选择"
        c.startsWith("zh") -> "請選擇"
        c.startsWith("ru") -> "Выбор"
        c.startsWith("es") -> "Seleccionando"
        c.startsWith("pt") -> "Selecionando"
        c.startsWith("fa") -> "انتخاب کنید"
        c.startsWith("ko") -> "선택됨"
        else -> "Selecting"
    }
}
