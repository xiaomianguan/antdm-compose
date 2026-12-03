package com.antdm.showcase

import androidx.compose.runtime.Composable
import com.antdm.showcase.demos.demo

class Demo(val title: String, val description: String, val content: @Composable () -> Unit)

/** Display categories follow the Ant Design Mobile web documentation. */
object Demos {
    val groups = listOf(
        "Common" to entries("Button" to "Actions and commands", "Icon" to "Interface symbols"),
        "Layout" to entries(
            "AutoCenter" to "Center short content", "Divider" to "Separate content",
            "Grid" to "Lay out items in columns", "SafeArea" to "Reserve system insets", "Space" to "Space between items",
        ),
        "Navigation" to entries(
            "IndexBar" to "Jump through indexed sections",
            "CapsuleTabs" to "Switch sections using pills",
            "JumboTabs" to "Switch sections with detail labels",
            "SideBar" to "Choose items in a side rail",
            "NavBar" to "Screen heading and back navigation",
            "TabBar" to "Switch main destinations",
            "Tabs" to "Switch content sections",
        ),
        "Data display" to entries(
            "FloatingPanel" to "Drag a panel between heights",
            "ImageViewer" to "Preview and zoom images",
            "WaterMark" to "Overlay a repeating label",
            "Ellipsis" to "Truncate and expand text",
            "Footer" to "Show footer links and labels",
            "Image" to "Load and scale images",
            "InfiniteScroll" to "Load the next page of a list",
            "Avatar" to "Represent a person with an image", "Card" to "Group related content", "Collapse" to "Expandable sections",
            "List" to "Display rows of related content", "PageIndicator" to "Position in a sequence",
            "Segmented" to "Switch between options in a segmented control",
            "Steps" to "Progress through a workflow", "Swiper" to "Swipe between slides",
            "Tag" to "Label content",
        ),
        "Data entry" to entries(
            "CheckList" to "Select rows from a list",
            "Cascader" to "Select dependent options",
            "CascaderView" to "Show dependent options inline",
            "CascadePicker" to "Select dependent options in a wheel sheet",
            "CascadePickerView" to "Show dependent wheel columns inline",
            "TreeSelect" to "Select a path through a tree",
            "Checkbox" to "Select multiple options", "DatePicker" to "Choose a date",
            "DatePickerView" to "Inline date selection", "Form" to "Collect and validate values",
            "Input" to "Enter text", "Picker" to "Choose from wheel columns",
            "PickerView" to "Inline wheel selection", "Radio" to "Select one option",
            "Rate" to "Give a rating", "SearchBar" to "Enter a search query",
            "Selector" to "Select from labeled options", "Slider" to "Select a value or range", "Stepper" to "Adjust a numeric value",
            "Switch" to "Toggle a setting", "TextArea" to "Enter multiline text",
        ),
        "Feedback" to entries(
            "ErrorBlock" to "Show an error or empty state",
            "PullToRefresh" to "Refresh a scrolling list",
            "Dialog" to "Confirm an action in a dialog",
            "ActionSheet" to "Choose an action", "DotLoading" to "Indicate ongoing work",
            "Empty" to "Show an empty state", "SpinLoading" to "Show a rotating loading arc",
            "Mask" to "Cover the screen with a backdrop",
            "Modal" to "Prompt for attention", "Popover" to "Show anchored content",
            "Popup" to "Reveal a panel from a screen edge",
            "CenterPopup" to "Show a centered overlay", "ProgressBar" to "Show completion",
            "ProgressCircle" to "Show completion in a circle",
            "Result" to "Show an outcome", "Skeleton" to "Preview loading content",
            "SwipeAction" to "Reveal row actions", "Toast" to "Show transient feedback",
        ),
        "Guidance" to entries("Badge" to "Indicate a count or status", "NoticeBar" to "Show a notice"),
        "Other" to entries("ConfigProvider" to "Configure theme and locale"),
        "Experimental" to entries(
            "Calendar" to "Browse and select dates",
            "CalendarPicker" to "Select a date or range in a sheet",
            "CalendarPickerView" to "Select dates inline",
            "Dropdown" to "Reveal filter controls",
            "FloatingBubble" to "Drag a floating action",
            "ImageUploader" to "Manage image uploads",
            "ResultPage" to "Show a full-page outcome",
            "ScrollMask" to "Fade scrollable edges",
            "NumberKeyboard" to "Enter numbers with a keypad",
            "PasscodeInput" to "Display passcode cells",
            "VirtualInput" to "Use a caller-provided keyboard",
        ),
    )
    val all = groups.flatMap { it.second }

    private fun entries(vararg items: Pair<String, String>) = items.map { (title, description) ->
        Demo(title, description, checkNotNull(demo(title)) { "Missing demo: $title" })
    }
}
