# Web pixel verification

The [deployed example sweep](web-example-sweep.md) tracks 168 reference examples across 77 component pages. Page coverage and pixel matching are separate counts. Picker and PickerView include DatePicker and DatePickerView examples on the website. Loading includes both DotLoading and SpinLoading.

## Paired measurements

These are comparisons of individual default states, inside the example rather than the surrounding showcase shell. The browser captures use a 1× pixel ratio. Android captures from the connected 420dpi phone were cropped in physical pixels and resized to 1×. Both crops were compared as 8-bit RGB on white. The Segmented web crop has white padding on the trailing edge so the size difference remains visible.

| State | Web size | Compose size at 1× | Pixels differing by more than 16 in any channel | Result |
| --- | --- | --- | --- | --- |
| [Segmented · first basic strip](https://ant-design-mobile.antgroup.com/~demos/segmented-demo1) | 244.48×32 CSS px | 256×32 | 1,795 of 8,192 | Mismatch. Height matches. Label widths, thumb shadow and raster edges differ. |
| [ProgressCircle · first 80% circle](https://ant-design-mobile.antgroup.com/~demos/progress-circle-demo1) | 50×50 CSS px | 50×50 | 948 of 2,500 | Mismatch. Dimensions match. Arc rendering differs in the captures. |

These measurements cover one state each. No complete deployed example is marked as a pixel pass. Other states, dark theme, and animation frames still need paired captures.

## Sample Home SearchBar

The Home variant shows Cancel while focused. On Android the initial bar hides Cancel, typing filters the catalog, the clear icon clears the query and retains focus, and tapping Cancel clears the query, restores the catalog and dismisses focus and the keyboard. Submitting with the Android Search key dismisses focus and the keyboard while retaining the query and filtered results. Home retains tap-to-focus on startup. The website preview autofocuses to make the focused example immediately visible. [Reference example](https://ant-design-mobile.antgroup.com/~demos/search-bar-demo1)

Both captures use a 411 × 32 crop at 1×. The web preview was resized to a 435 CSS pixel viewport to account for its 12px example padding on each side. Its preview text was set to the same English strings used in the sample. Android was cropped to the search row and resized from its physical 1080 × 84 pixels.

| Search state | Pixels differing by more than 16 in any RGB channel | Result |
| --- | --- | --- |
| Empty and unfocused | 844 of 13,152 | Mismatch |
| Empty and focused | 2,273 of 13,152 | Mismatch |
| Focused with the query Segmented | 2,589 of 13,152 | Mismatch |
| After pressing Cancel | 844 of 13,152 | Mismatch |

The 32px height and blue focus outline are present on both. Differences include text and icon rasterization, the input/suffix width split, and the sample's gray backing behind the transparent Cancel button.

## Catalog coverage

The Compose showcases represent all 77 deployed component pages with 80 runnable entries. Loading has separate DotLoading and SpinLoading entries. Picker and PickerView have separate date variants. The new entries include implementations of the default cases. Their feature coverage varies, and the 168-example sweep continues to track the individual reference cases.

Android instrumentation opened all 80 entries in four batches on the connected phone. These checks cover app navigation and initial rendering.
