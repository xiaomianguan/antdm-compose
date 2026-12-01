# Web component parity

The implementation reference is [Ant Design Mobile](https://ant-design-mobile.antgroup.com) and its [component documentation](https://ant-design-mobile.antgroup.com/components). For source-level checks, use [upstream revision `fdbc281`](https://github.com/ant-design/ant-design-mobile/tree/fdbc28139cf305b96a61063eb2c15ebae6a50847). The earlier React Native-based port is available on [`legacy`](https://github.com/xiaomianguan/antdm-compose/tree/legacy).

## Components rebuilt against the web reference

| Area | Details |
| --- | --- |
| Theme | Light and dark colors, shared radius and typography defaults |
| Button | Five colors, three fills, four sizes, three shapes, full width, disabled and loading states, and automatic loading for suspend actions |
| List | Full-width and card modes, web spacing and colors, wrapping by default and automatic arrows for clickable rows |
| SearchBar | Focus outline, clear control, optional cancel visibility, and submit behavior |
| NavBar and TabBar | Web dimensions, sticky placement in the showcases, and a standalone tab strip |
| Switch | Web track and thumb dimensions, checked and loading states, and 200 ms motion |
| New composables | DotLoading, PageIndicator, Popup, ProgressBar, Selector, and Space |

This is a work in progress. Existing demos in the web catalog can still use earlier implementations. Inclusion in the catalog does not establish API, motion, or visual parity. Compose state, modifiers, insets, and platform navigation cover some features that are DOM APIs upstream.

## Changes to existing usage

- Buttons default to `ButtonSize.Middle`. Use `ButtonFill.Outline` with a color for outlined buttons.
- Clickable list items show a trailing arrow and wrap their text by default. Pass `arrow = ListArrow.Empty` to hide the arrow or `wrap = false` for one line.
- Search bars use the space supplied by the parent. Set `showCancelButton = true` to show Cancel while focused and `clearOnCancel = false` to keep the current query.
- Use `TabBarStrip` when you own the selected destination and place it outside the scrolling content. The existing `TabBar` also provides a page slot.

## Remaining coverage

- Audit the existing implementations and demos against their individual web pages, especially forms, pickers, dialogs, sheets, toasts, tabs, steppers, swipers, and validation.
- Port missing navigation, display, entry, and feedback controls, including side bars, capsule and jumbo tabs, segmented controls, calendars, image viewer and uploader, and pull-to-refresh.
- Add a repeatable visual comparison across representative screen sizes and light and dark themes. Android smoke tests check behavior and navigation.

## Upstream component inventory

“Rebuilt” identifies components covered by this migration. “Inherited” identifies an existing Compose API that still needs a web audit. “Partial” identifies a narrower API or demo.

| Documentation group | Rebuilt | Inherited | Partial | Pending |
| --- | --- | --- | --- | --- |
| Common | [Button](https://ant-design-mobile.antgroup.com/components/button) | [Icon](https://ant-design-mobile.antgroup.com/components/icon) | — | — |
| Layout | [Space](https://ant-design-mobile.antgroup.com/components/space) | [Divider](https://ant-design-mobile.antgroup.com/components/divider), [Grid](https://ant-design-mobile.antgroup.com/components/grid) | — | [AutoCenter](https://ant-design-mobile.antgroup.com/components/auto-center), [SafeArea](https://ant-design-mobile.antgroup.com/components/safe-area) |
| Navigation | [NavBar](https://ant-design-mobile.antgroup.com/components/nav-bar), [TabBar](https://ant-design-mobile.antgroup.com/components/tab-bar) | [Tabs](https://ant-design-mobile.antgroup.com/components/tabs) | — | [CapsuleTabs](https://ant-design-mobile.antgroup.com/components/capsule-tabs), [IndexBar](https://ant-design-mobile.antgroup.com/components/index-bar), [JumboTabs](https://ant-design-mobile.antgroup.com/components/jumbo-tabs), [SideBar](https://ant-design-mobile.antgroup.com/components/side-bar) |
| Data display | [List](https://ant-design-mobile.antgroup.com/components/list), [PageIndicator](https://ant-design-mobile.antgroup.com/components/page-indicator) | [Card](https://ant-design-mobile.antgroup.com/components/card), [Collapse](https://ant-design-mobile.antgroup.com/components/collapse), [Steps](https://ant-design-mobile.antgroup.com/components/steps), [Tag](https://ant-design-mobile.antgroup.com/components/tag) | [Image](https://ant-design-mobile.antgroup.com/components/image), [Swiper](https://ant-design-mobile.antgroup.com/components/swiper) | [Avatar](https://ant-design-mobile.antgroup.com/components/avatar), [Ellipsis](https://ant-design-mobile.antgroup.com/components/ellipsis), [FloatingPanel](https://ant-design-mobile.antgroup.com/components/floating-panel), [ImageViewer](https://ant-design-mobile.antgroup.com/components/image-viewer), [InfiniteScroll](https://ant-design-mobile.antgroup.com/components/infinite-scroll), [Segmented](https://ant-design-mobile.antgroup.com/components/segmented), [WaterMark](https://ant-design-mobile.antgroup.com/components/water-mark), [Footer](https://ant-design-mobile.antgroup.com/components/footer) |
| Data entry | [SearchBar](https://ant-design-mobile.antgroup.com/components/search-bar), [Selector](https://ant-design-mobile.antgroup.com/components/selector), [Switch](https://ant-design-mobile.antgroup.com/components/switch) | [Checkbox](https://ant-design-mobile.antgroup.com/components/checkbox), [Form](https://ant-design-mobile.antgroup.com/components/form), [Input](https://ant-design-mobile.antgroup.com/components/input), [Picker](https://ant-design-mobile.antgroup.com/components/picker), [PickerView](https://ant-design-mobile.antgroup.com/components/picker-view), [Radio](https://ant-design-mobile.antgroup.com/components/radio), [Rate](https://ant-design-mobile.antgroup.com/components/rate), [Slider](https://ant-design-mobile.antgroup.com/components/slider), [Stepper](https://ant-design-mobile.antgroup.com/components/stepper), [TextArea](https://ant-design-mobile.antgroup.com/components/text-area), [DatePicker](https://ant-design-mobile.antgroup.com/components/date-picker), [DatePickerView](https://ant-design-mobile.antgroup.com/components/date-picker-view) | — | [Cascader](https://ant-design-mobile.antgroup.com/components/cascader), [CascaderView](https://ant-design-mobile.antgroup.com/components/cascader-view), [CheckList](https://ant-design-mobile.antgroup.com/components/check-list) |
| Feedback | [Popup](https://ant-design-mobile.antgroup.com/components/popup), [ProgressBar](https://ant-design-mobile.antgroup.com/components/progress-bar) | [ActionSheet](https://ant-design-mobile.antgroup.com/components/action-sheet), [Modal](https://ant-design-mobile.antgroup.com/components/modal), [Popover](https://ant-design-mobile.antgroup.com/components/popover), [Result](https://ant-design-mobile.antgroup.com/components/result), [Skeleton](https://ant-design-mobile.antgroup.com/components/skeleton), [SwipeAction](https://ant-design-mobile.antgroup.com/components/swipe-action), [Toast](https://ant-design-mobile.antgroup.com/components/toast) | [Loading](https://ant-design-mobile.antgroup.com/components/loading) | [Dialog](https://ant-design-mobile.antgroup.com/components/dialog), [Empty](https://ant-design-mobile.antgroup.com/components/empty), [ErrorBlock](https://ant-design-mobile.antgroup.com/components/error-block), [Mask](https://ant-design-mobile.antgroup.com/components/mask), [ProgressCircle](https://ant-design-mobile.antgroup.com/components/progress-circle), [PullToRefresh](https://ant-design-mobile.antgroup.com/components/pull-to-refresh) |
| Guidance | — | [Badge](https://ant-design-mobile.antgroup.com/components/badge), [NoticeBar](https://ant-design-mobile.antgroup.com/components/notice-bar) | — | — |
| Other | — | — | [ConfigProvider](https://ant-design-mobile.antgroup.com/components/config-provider) | — |
| Experimental | — | — | — | [Calendar](https://ant-design-mobile.antgroup.com/components/calendar), [CalendarPicker](https://ant-design-mobile.antgroup.com/components/calendar-picker), [CalendarPickerView](https://ant-design-mobile.antgroup.com/components/calendar-picker-view), [Dropdown](https://ant-design-mobile.antgroup.com/components/dropdown), [FloatingBubble](https://ant-design-mobile.antgroup.com/components/floating-bubble), [ImageUploader](https://ant-design-mobile.antgroup.com/components/image-uploader), [NumberKeyboard](https://ant-design-mobile.antgroup.com/components/number-keyboard), [PasscodeInput](https://ant-design-mobile.antgroup.com/components/passcode-input), [ResultPage](https://ant-design-mobile.antgroup.com/components/result-page), [TreeSelect](https://ant-design-mobile.antgroup.com/components/tree-select), [VirtualInput](https://ant-design-mobile.antgroup.com/components/virtual-input) |
