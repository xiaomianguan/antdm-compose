# Components

The public composables live in `com.antdm.compose`. Open the Android or desktop component showcase for interactive examples, or read the [sample source](../showcase/shared/src/commonMain/kotlin/com/antdm/showcase).

| Area | Components |
| --- | --- |
| Layout and navigation | `NavBar`, `Tabs`, `TabBarStrip`, `Space`, `Drawer`, `PageTransition`, `Flex`, `Grid`, `Divider`, `WhiteSpace`, `WingBlank` |
| Data display | `List`, `PageIndicator`, `Card`, `Badge`, `Tag`, `Icon`, `Carousel`, `Accordion`, `Collapse`, `Steps`, `Pagination` |
| Inputs | `Button`, `Input`, `TextArea`, `SearchBar`, `Form`, `Checkbox`, `Radio`, `Selector`, `Switch`, `Slider`, `RangeSlider`, `Stepper`, `Rate`, `Picker`, `PickerView`, `CascadePicker`, `CascadePickerView`, `DatePicker`, `DatePickerView` |
| Feedback and overlays | `DotLoading`, `Skeleton`, `ProgressBar`, `Popup`, `CenterPopup`, `Dialog`, `Result`, `NoticeBar`, `Marquee`, `Toast`, `Modal`, `ActionSheet`, `Popover`, `Tooltip`, `SwipeAction`, `Portal` |

## Own field state in your screen

Many controls can manage local state from a default value. Supply a current value and an update callback when the screen needs to read or persist it.

```kotlin
var query by rememberSaveable { mutableStateOf("") }
SearchBar(value = query, onChange = { query = it }, placeholder = "Search")
```

## Keep navigation above the scroller

Place `NavBar` before the scrolling content in a column. Set `safeArea = true` when the bar owns the top system inset. In an Android edge-to-edge screen this paints the bar color behind the status bar. Add the remaining insets at the screen boundary.

```kotlin
Column(Modifier.fillMaxSize()) {
    NavBar(title = "Settings", safeArea = true, onBack = onBack)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        List(renderHeader = "Preferences") {
            ListItem(text = "Notifications")
        }
    }
}
```

For long catalogs, use a Compose `LazyColumn` with `ListHeader` and `ListItem` as separate items. The sample uses this pattern while keeping list rows full width.

## Await a picker or modal result

Call these functions from a screen-owned coroutine under `AntProvider`. `Picker.prompt` returns the confirmed wheel selection or `null` on dismissal. `Modal.confirm` returns a Boolean, and `Modal.awaitAlert` resumes after the alert closes.

```kotlin
val scope = rememberCoroutineScope()
val options = remember {
    PickerData.Independent(
        listOf(listOf(PickerOption("Morning", "am"), PickerOption("Afternoon", "pm"))),
    )
}

Button("Choose a time", onPress = {
    scope.launch {
        val choice = Picker.prompt(options) ?: return@launch
        val label = choice.items.single().label
        if (Modal.confirm { Text("Schedule for $label?") }) {
            onSchedule(choice.values.single())
        }
    }
})
```

Use `CascadePickerView` for inline dependent wheels and `CascadePicker` for a sheet. Supply a tree of `PickerOption` values with `children` for each branch. The sheet reports live changes through `onSelect` and the confirmed path through `onConfirm`.

For dates, `DatePrecision.Quarter` shows year and quarter wheels. Set `tillNow = true` to offer a localized open-ended selection. Use `onTillNowChange` to keep that flag alongside the date, or pass `tillNowSelected` to own it in your screen.

## Platform behavior

The [web parity tracker](web-parity.md) covers the migration to the web reference. Some earlier APIs are still available for existing Compose consumers. Component parameters use Kotlin and Compose conventions. The Android showcases have runtime smoke tests, and shared code targets desktop JVM and iOS. Native sharing uses the Android chooser or the iOS share sheet. Desktop sharing reports that a system share sheet is unavailable.
