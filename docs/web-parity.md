# Web component parity

The implementation reference is [Ant Design Mobile](https://ant-design-mobile.antgroup.com) and its [component documentation](https://ant-design-mobile.antgroup.com/components). For source-level checks, use [upstream revision `fdbc281`](https://github.com/ant-design/ant-design-mobile/tree/fdbc28139cf305b96a61063eb2c15ebae6a50847). The earlier React Native-based port is available on [`legacy`](https://github.com/xiaomianguan/antdm-compose/tree/legacy).

## Components rebuilt against the web reference

| Area | Details |
| --- | --- |
| Theme | Light and dark colors, shared radius and typography defaults |
| Button | Five colors, three fills, four sizes, three shapes, full width, disabled and loading states, and automatic loading for suspend actions |
| List and Grid | Full-width and card lists, wrapping, item titles and descriptions, automatic and custom arrows, and an equal-track grid with column spans |
| SearchBar | Focus outline, clear and cancel controls, custom search icon and field geometry, submit behavior, and a focus, blur and clear handle |
| NavBar and TabBar | Web dimensions, sticky placement in the showcases, and a standalone tab strip |
| Switch | Web track and thumb dimensions, checked and loading states, 200 ms motion, and asynchronous approval before changing state |
| New composables | CenterPopup, DotLoading, PageIndicator, Popup, ProgressBar, Segmented, Selector, and Space |
| ActionSheet and Badge | Web action rows with descriptions, disabled and destructive states, cancellation and imperative dismissal. Standalone and anchored badges with border and positioning options |
| Calendar | Month state, navigation slots and bounds, date marks, custom date and cell rendering, and single and range selection |
| Result and Collapse | Web status artwork and Result layout, and a single rotating web chevron per Collapse header |

This is a work in progress. Existing demos in the web catalog can still use earlier implementations. Inclusion in the catalog does not establish API, motion, or visual parity. Compose state, modifiers, insets, and platform navigation cover some features that are DOM APIs upstream.

## Navigation and icon reference

NavBar uses the web component’s 45dp height, 12dp side insets, 18sp title, and intrinsic side and title widths. The sample includes labeled, icon-only, custom-icon, and custom-side variations. `MobileIcon` draws all 151 icons from the [upstream icon package](https://www.npmjs.com/package/antd-mobile-icons/v/0.3.0). The string-based icon overload still supports the earlier general-purpose glyph catalog.

## Changes to existing usage

- Buttons default to `ButtonSize.Middle`. Use `ButtonFill.Outline` with a color for outlined buttons.
- Clickable list items show a trailing arrow and wrap their text by default. Pass `arrow = ListArrow.Empty` to hide the arrow or `wrap = false` for one line.
- Search bars use the space supplied by the parent. Set `showCancelButton = true` to show Cancel while focused and `clearOnCancel = false` to keep the current query.
- Use `TabBarStrip` when you own the selected destination and place it outside the scrolling content. The existing `TabBar` also provides a page slot.

See the [verification verdicts for all 168 examples](web-parity-ledger.md). See [paired pixel measurements and catalog coverage](web-pixel-verification.md). See the [deployed example sweep](web-example-sweep.md) for all 168 reference examples and their Compose coverage.

## Remaining coverage

- Audit the existing implementations and demos against their individual web pages, especially forms, pickers, dialogs, sheets, toasts, tabs, steppers, swipers, and validation.
- Expand the initial implementations to cover remaining reference variants and interaction cases.
- Add a repeatable visual comparison across representative screen sizes and light and dark themes. Android smoke tests check behavior and navigation.

## Upstream component inventory

All 77 deployed pages now have a Compose showcase entry. Use the [example-by-example comparison](web-example-sweep.md#full-example-checklist) to find implementation details and remaining variant gaps.
