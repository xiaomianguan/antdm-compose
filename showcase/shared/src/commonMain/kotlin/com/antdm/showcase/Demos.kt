package com.antdm.showcase

import androidx.compose.runtime.Composable
import com.antdm.showcase.demos.demo

class Demo(val title: String, val description: String, val content: @Composable () -> Unit)

/** Display categories follow the Ant Design Mobile web documentation. */
object Demos {
    val groups = listOf(
        "Common" to entries("Button" to "Actions and commands", "Icon" to "Interface symbols"),
        "Layout" to entries("Divider" to "Separate content", "Space" to "Space between items"),
        "Navigation" to entries(
            "NavBar" to "Screen heading and back navigation",
            "TabBar" to "Switch main destinations",
            "Tabs" to "Switch content sections",
        ),
        "Data display" to entries(
            "Card" to "Group related content", "Collapse" to "Expandable sections",
            "List" to "Display rows of related content", "PageIndicator" to "Position in a sequence",
            "Steps" to "Progress through a workflow", "Swiper" to "Swipe between slides",
            "Tag" to "Label content",
        ),
        "Data entry" to entries(
            "Checkbox" to "Select multiple options", "DatePicker" to "Choose a date",
            "DatePickerView" to "Inline date selection", "Form" to "Collect and validate values",
            "Input" to "Enter text", "Picker" to "Choose from wheel columns",
            "PickerView" to "Inline wheel selection", "Radio" to "Select one option",
            "Rate" to "Give a rating", "SearchBar" to "Enter a search query",
            "Selector" to "Select from labeled options", "Slider" to "Select a value or range", "Stepper" to "Adjust a numeric value",
            "Switch" to "Toggle a setting", "TextArea" to "Enter multiline text",
        ),
        "Feedback" to entries(
            "ActionSheet" to "Choose an action", "DotLoading" to "Indicate ongoing work",
            "Modal" to "Prompt for attention", "Popover" to "Show anchored content",
            "Popup" to "Reveal a panel from a screen edge", "ProgressBar" to "Show completion",
            "Result" to "Show an outcome", "Skeleton" to "Preview loading content",
            "SwipeAction" to "Reveal row actions", "Toast" to "Show transient feedback",
        ),
        "Guidance" to entries("Badge" to "Indicate a count or status", "NoticeBar" to "Show a notice"),
        "Other" to entries("ConfigProvider" to "Configure theme and locale"),
    )
    val all = groups.flatMap { it.second }

    private fun entries(vararg items: Pair<String, String>) = items.map { (title, description) ->
        Demo(title, description, checkNotNull(demo(title)) { "Missing demo: $title" })
    }
}
