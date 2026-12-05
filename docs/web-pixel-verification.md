# Web pixel verification

The [deployed example sweep](web-example-sweep.md) tracks 168 reference examples across 77 component pages. Page coverage and pixel matching are separate counts. Picker and PickerView include DatePicker and DatePickerView examples on the website. Loading includes both DotLoading and SpinLoading.

## Paired measurements

These are comparisons of individual default states, inside the example rather than the surrounding showcase shell. The browser captures use a 1× pixel ratio. Android captures from the connected 420dpi phone were cropped in physical pixels and resized to 1×. Both crops were compared as 8-bit RGB on white. The Segmented web crop has white padding on the trailing edge so the size difference remains visible.

| State | Web size | Compose size at 1× | Pixels differing by more than 16 in any channel | Result |
| --- | --- | --- | --- | --- |
| [Segmented · first basic strip](https://ant-design-mobile.antgroup.com/~demos/segmented-demo1) | 244.48×32 CSS px | 256×32 | 1,795 of 8,192 | Mismatch. Height matches. Label widths, thumb shadow and raster edges differ. |
| [ProgressCircle · first 80% circle](https://ant-design-mobile.antgroup.com/~demos/progress-circle-demo1) | 50×50 CSS px | 50×50 | 948 of 2,500 | Mismatch. Dimensions match. Arc rendering differs in the captures. |

These measurements cover one state each. No complete deployed example is marked as a pixel pass. Other states, dark theme, and animation frames still need paired captures.

## Same-device Chrome sweep

On 2026-12-05 the first screen of every deployed component page (78 pages, `<component>-demo1`, plus `error-block-demo-basic`) was captured in Chrome on the A015 and paired with the matching Compose showcase page on the same phone, font and density. The pairs were reviewed side by side. Pages whose demos differ only by random sample data (IndexBar, PullToRefresh, AutoCenter, SafeArea), cycling state (Popover placement, Swiper autoplay) or animation phase (spinners) were treated as matching.

Differences found and fixed in this pass:

| Area | Difference | Fix |
| --- | --- | --- |
| Demo layout | ActionSheet, Calendar, CalendarPickerView, Cascader, CheckList, ConfigProvider, Dropdown, Ellipsis, ErrorBlock, NumberKeyboard and PasscodeInput used list-style headings instead of `DemoBlock` | Converted to `WebExampleBlock`, which now also paints the `#fafbfc` page color behind titles and gaps |
| Ellipsis | Lines broke one CJK character early | A leftover 12dp outer page padding narrowed every block; removed. Line breaks now match Chrome |
| Calendar | English `2026 - 12` title and weekdays, gray arrows, 5-week grids, rounded week edges | Rewritten from `calendar.tsx`: locale title and marks, link-colored SVG arrows (and link-colored custom nav labels), a fixed 6×7 grid with adjacent-month days, re-tap to clear, page-bounded navigation |
| Locales | Calendar and Cascader strings were hard-coded zh/en switches | `AntLocale.calendar` and `cascaderPlaceholder` carry upstream values for every bundled locale, including the untranslated English fallbacks |
| CalendarPickerView | White month headers | `--adm-color-box` headers |
| DatePicker | `2026年 12月 5日` labels | Web default: plain numbers, zero-padded time fields |
| CapsuleTabs | Compact pills centered in equal cells | `flex: auto` wrappers: intrinsic width plus an equal share of the free space, pill filling its wrapper |
| Card | Title pinned next to the icon | `space-between` header with an 8dp minimum gap, title centered between icon and extra |
| CascaderView | Fixed 324dp height, `Select` placeholder, separators, stretched tab, wrong demo | Auto height (`--height` applies to the options area, 310dp in the Cascader popup), locale placeholder, borderless 45dp rows, left-aligned non-stretched tab, `loading` skeleton, and the six upstream demo blocks |
| Form | Demo1 was hidden under the 11th tab; inline asterisk; help shown as text; centered labels | Tabs follow upstream documentation order; asterisk overlaid at −0.6em; `labelHelp` icon; #666 labels with 15sp vertical size; top-aligned horizontal rows |
| PickerView | `--item-height: 2.8rem` rendered as 28dp | 44.8dp (rem = 16px) |
| Smaller demo fixes | Picker and FloatingBubble descriptions were black, FloatingPanel background white, SwipeAction row missing its arrow, Segmented button wrapped, SafeArea paragraphs spaced | `DemoDescription` styling, `#fafbfc` background, default arrow, baseline flow row, single collapsed text run |

Measured after the fixes: CascaderView rows 120px vs 118px in Chrome; Rate's 32px character stars 56px tall in both; Segmented strip 635px vs 636px. Remaining known differences: the deployed site is a slightly different revision from the pinned source for the Cascader and VirtualInput demos, and Compose demo pages with several upstream demos use a segmented selector where the web shows one demo per page.

## Web font stack on Android

The A015's system sans-serif is Inter, but the web `--adm-font-family` stack names `roboto` before the generic fallback. Chrome on the same phone therefore renders antd-mobile in Roboto, while Compose used Inter, so every label was wider. `AntTheme.fontFamily` now defaults to the system Roboto file on Android, using its `wght` axis on Android 12+ and static weight files on older releases. iOS and Desktop keep the platform font, which is what the stack resolves to there. Set `fontFamily = FontFamily.Default` to use the OS font.

Rechecked on 2026-12-05 against the deployed demos in Chrome on the same A015:

| State | Chrome | Compose before | Compose after |
| --- | --- | --- | --- |
| Segmented · first basic strip | 636px | 672px | 635px |
| Segmented · Map/Transit/Satellite | 476px | — | 478px |
| Segmented · Load more options row | Button inline after the strip, x=521–871 | Button on the next line | Button inline, x=518–869, and wraps after loading more options |
| Slider · popover body while dragging | 107 × 109px | about 2dp wider than Firefox | 108 × 109px, same arrow profile |
| Button · semantic row | Warning wraps to a second line | — | Same wrap |

The dynamic Segmented example now uses a baseline-aligned flow row, matching the upstream inline-block layout. Earlier Firefox crops used a desktop font, so their label-width differences are not comparable with these results. The Sample Home SearchBar offset (x=326 vs 330) came only from the Cancel label width against a Firefox font and was not remeasured.

## Segmented shadow recheck

The selected thumb now uses three shadow layers based on the upstream CSS offsets, spreads, and opacities. On A015, tapping another segment and appending options worked. Against the saved browser crop, the same 256×32 comparison still had 1,795 pixels beyond the tolerance of 16. Mean absolute gray-level error dropped from 12.20 to 12.05. Label width and platform rasterization still differ.

## ProgressCircle geometry recheck

The updated showcase displayed all five reference groups on A015. To isolate ring rasterization, Firefox rendered the SVG circles with the dimensions, stroke widths, dash offsets, rotation, and colors from the pinned upstream component. The matching Compose shapes rendered in an offscreen desktop scene and on A015. The same per-channel tolerance of 16 applies.

| Ring or fixture | Comparison size | Pixels beyond tolerance |
| --- | ---: | ---: |
| 0% and 100% desktop rings | 50×50 each | 0 of 2,500 each |
| First 80% desktop ring | 50×50 | 6 of 2,500 |
| Desktop fixture with 14 ring renders | 320×220 | 86 of 70,400 |
| First 80% Android ring | 131×131 | 314 of 17,161 |

The desktop render of a 0% to 80% update showed intermediate fills and the final 80% state. Android used the unresized A015 crop and the SVG used a 2.62× view box scale to match its 131-pixel bounds. Typography rasterization, full example layout, and paired motion remain open.

## SpinLoading motion recheck

The seven reference spinners rendered on A015 across the default, color and size groups. Four successive Android captures showed changing arcs in all seven bounds. Color samples confirmed the gray, primary and text colors, and the 24dp, 32dp and 48dp sizes mapped to 63px, 84px and 126px on the phone.

A controlled desktop clock sampled nine timestamps from 0 to 2,416ms. At those same timestamps, Firefox rendered the pinned upstream SVG geometry with its 800ms rotation and 1,200ms alternating dash animation. The seven spinner renders in each frame used identical positions on a 696×144 canvas at 3×. Per-frame mismatches ranged from 21 to 134 pixels above the per-channel tolerance of 16, with 479 differing pixels across the nine canvases. Those counts include blank canvas pixels. The comparison covers the component shapes and phase, including the loop boundary. The deployed page layout and synchronized Android frame comparison remain open.

## DotLoading motion recheck

Five A015 captures covered the default, primary and white loaders, three inherited font sizes, and the two loaders that inherit their adjacent text color. All eight rendered three dots and changed vertical position. The 14sp, 18sp and 24sp dots increased in measured width, and the green and red dots used the same reference colors as their text.

Firefox rendered the upstream SVG animation with its native SMIL clock paused at nine timestamps, from 0 to 2,200ms. A controlled desktop Compose clock sampled the same times. The 4× fixture included all eight loaders on a common gray canvas to expose white and gray edges. Per-frame mismatches ranged from 26 to 28 pixels above the per-channel tolerance of 16, with 250 differences across 1,045,440 canvas pixels, including blank regions. This compares the SVG shapes and staggered phases. Full-page layout and synchronized Android motion remain open.

## WaterMark tile recheck

A015 captures confirmed that the single-line and multiline marks repeat every 378px horizontally and 294px vertically. The image mark repeats about every 431px horizontally and 336px vertically. The local example loaded the upstream photograph and left the area below the photo and description clear. Switching examples and pressing Back worked while the overlay was visible.

At 2.625×, Firefox rendered the upstream text tile Canvas settings. Compared with unresized A015 tiles, 3,271 of 111,132 pixels in the single-line tile and 7,146 of 111,132 in the multiline tile differed by more than 16 levels. Font rasterization and glyph placement differ.

Firefox also rendered the upstream SVG into a 430×336 Canvas tile at the source dimensions and rotation. Against the A015 image tile on white, 484 of 144,480 pixels exceeded the same RGB tolerance. The local photograph comparison used the same upstream JPEG with the reference repeating Canvas tile. The 1,016×677 crop had 23,344 of 687,832 pixels above tolerance. These crops leave complete deployed-page comparisons open.

## AutoCenter alignment recheck

The upstream example generates random Lorem ipsum on load. The Android showcase and a Firefox fixture using the upstream flex rules rendered the same fixed short and long text. Both captures used a 1,080px-wide surface with a 32px content inset.

| Example | Firefox visible text, horizontal extent | A015 visible text, horizontal extent | Pixels beyond tolerance |
| --- | ---: | ---: | ---: |
| Short text | x=402–680 | x=393–688 | 3,556 of 43,200 |
| Full-width paragraph | x=32–1015 | x=33–1042 | 169,696 of 567,000 |

The short text centered to within 1px on both, and the long paragraph began within 1px of the content inset. Equal-size crops start at the first ink row and use an RGB tolerance of 16. Firefox wrapped the paragraph to 12 lines and A015 to 13. Typography and the complete deployed-example comparison remain open.

## Avatar photo recheck

A015 and Firefox rendered the same upstream JPEGs at the reference CSS sizes using rounded 4dp or 4px corners and cover scaling. Crops were compared at the phone's physical scale with a per-channel tolerance of 16. The Firefox row retains fractional offsets where a 44px slot maps to 115.5 physical pixels.

| Photo state | Pixels beyond tolerance |
| --- | ---: |
| 44dp portraits 1–4 | 41, 2,123, 64, and 1,684 of 13,456 each |
| 32dp override | 51 of 7,056 |
| 48dp override | 27 of 15,876 |
| 64dp override | 35 of 28,224 |
| 44dp portrait in the list | 41 of 13,456 |

The phone also showed the reference fallback description and the gray fallback bitmap colors. Full-page layout, callbacks, and complete list-row pixels remain open.

## ScrollMask gradient recheck

A015 swipes verified the start, middle, end and restored start of the reference-shaped horizontal strip. The visible text at the unfaded edge reached the normal text gray level of 51. The minimum visible text gray level in the outer 22px of a faded edge was at least 199 in these captures.

A 240×60 desktop Compose fixture rendered the settled start, middle and end states over a uniform dark fill. The same fixture in Firefox used the upstream 30px CSS gradients at 2×. All 43,200 pixels matched across the three settled states. Controlled desktop captures also showed intermediate fade values before both endpoint changes settled. The deployed page text and paired transition timing remain open.

## SafeArea inset recheck

On A015, Android reported a 106px top status and cutout inset and a 63px bottom navigation inset. Pixel scans at x=4 in both apps found the reference blue through rows 0–105 and orange through rows 2,337–2,399, with neither color elsewhere in the scan. The showcase retained those same bounds and a fixed navbar while the text scrolled. The home screens returned to their ordinary backgrounds after navigating Back.

The native showcase places fixed bands against the system edges. The web fixture places its bands at the beginning and end of document content. Browser capture with nonzero safe insets and runtime checks of nondefault multipliers remain open.

## Mask backdrop recheck

A015 exercised all seven controls. The default, thin and thick black backdrops composited over white to RGB gray levels 115, 166 and 64. The opaque case rendered black. The white case lightened the title and the custom red case rendered RGB 237, 132, 132 over white. The 150dp content panel measured 394px across. A tap inside kept the panel open, and tapping outside dismissed it. The restored app content matched the opening capture.

Six isolated 120×80 fills over a uniform dark background matched the pinned upstream CSS colors in Firefox exactly, across 57,600 pixels. An offscreen Compose clock also showed intermediate fade values, preserved the same content instance across a retained close, disposed it when requested, and invoked the show and close callbacks after settling. The complete deployed page and matched spring timing remain open.

## Tag rendering recheck

A015 rendered all 17 tags and six headings. Pixel samples verified every group, including the pale green outline background, dark warning label, and gray border with red text. For the default tag, matching 80×48 physical-pixel crops at 2.625× contained 830 differences above the per-channel tolerance of 16. The Firefox crop used the upstream CSS and the same label. The solid surface measured 43 pixels high in Firefox and 45 on A015, with differences in text width and raster edges. Full-page pixels and click callback behavior remain open.

## TreeSelect column recheck

A015 exercised the preselected three-column branch and the independent two-column example. Tapping the active root kept its selected leaf. Tapping a different root cleared descendants and the previously filled third column stayed in place. Selecting B-1-2 emitted the values and option labels for the full selected path. The two-column long label wrapped.

The initial 1,080×473 crops used identical content and the global typography on each platform. Firefox recreated the pinned upstream CSS at physical scale. Color samples at column boundaries and in filled or empty rows matched. At a per-channel tolerance of 16, 10,074 pixels differed in the three-column crop and 7,828 in the two-column one, out of 510,840 each. Full deployed-page and post-selection pixel comparisons remain open.

## Steps indicator recheck

A015 rendered all five upstream groups. Pixel samples verified the finished and pending horizontal connectors, the error indicator, and the blue, blue and gray custom icons. The custom example also rendered the reference description and button.

A 1,016×63 crop of the first horizontal indicator strip was compared with the upstream CSS geometry recreated in Firefox at physical scale. Of 64,008 pixels, 848 differed beyond the per-channel tolerance of 16. The captured strip had the expected indicator and connector colors. Full-page typography, custom-icon pixel comparisons, and the remaining groups still need paired captures.

## Sample Home SearchBar

The Home variant shows Cancel while focused. On Android the initial bar hides Cancel, typing filters the catalog, the clear icon clears the query and retains focus, and tapping Cancel clears the query, restores the catalog and dismisses focus and the keyboard. Submitting with the Android Search key dismisses focus and the keyboard while retaining the query and filtered results. Home retains tap-to-focus on startup. The website preview autofocuses to make the focused example immediately visible. [Reference example](https://ant-design-mobile.antgroup.com/~demos/search-bar-demo1)

Both captures use a 411 × 32 crop at 1×. The web preview was resized to a 435 CSS pixel viewport to account for its 12px example padding on each side. Its preview text was set to the same English strings used in the sample. Android was cropped to the search row and resized from its physical 1080 × 84 pixels.

| Search state | Pixels differing by more than 16 in any RGB channel | Result |
| --- | --- | --- |
| Empty and unfocused | 844 of 13,152 | Mismatch |
| Empty and focused | 2,273 of 13,152 | Mismatch |
| Focused with the query Segmented | 2,589 of 13,152 | Mismatch |
| After pressing Cancel | 844 of 13,152 | Mismatch |

The 32px height and blue focus outline are present on both. Differences include text and icon rasterization, the input/suffix width split, and the sample's gray backing behind the transparent Cancel button. Those captures precede the white search row update. A015 later verified the white backing behind Cancel and at the rounded field corners, and the spacer below Icons search.

The updated Home captures were normalized from the current 1,080×84 physical-pixel strip using the same Mitchell resize and compared with the saved web crops at the same tolerance. Idle and cancelled stayed at 844 differing pixels each. Focused and empty changed from 2,273 to 2,299, and focused with the query changed from 2,589 to 2,671. The focused input's right border was around x=326 in Compose and x=330 in the browser crop. These four states still differ in field and suffix geometry, glyphs, and rasterization.

## Catalog coverage

The Compose showcases represent all 77 deployed component pages with 80 runnable entries. Loading has separate DotLoading and SpinLoading entries. Picker and PickerView have separate date variants. The new entries include implementations of the default cases. Their feature coverage varies, and the 168-example sweep continues to track the individual reference cases.

Android instrumentation opened all 80 entries in four batches on the connected phone. These checks cover app navigation and initial rendering.

## Switch track recheck

Firefox rendered isolated controls using the pinned upstream Switch CSS at 2.625×. The table compares those controls to unresized A015 track crops on white. A pixel differs when any RGB channel changes by more than 16 levels.

| State | Crop | Differing pixels |
| --- | ---: | ---: |
| Default off | 134×81 | 2 |
| Default on | 134×81 | 218 |
| Custom 60×36dp green | 158×95 | 496 |
| Disabled off | 134×81 | 0 |
| Disabled on | 134×81 | 45 |

The checked blue and custom green matched at the sampled solid track points. The async control showed the disabled-opacity spinner while pending and a solid blue track after settling. The handle now starts at the configured border inset. On the custom control, the difference count fell from 561 to 496 at the same crop origin.

A second Firefox fixture used the upstream icon paths and 15px labels. The equal-size A015 and Firefox crops include the track and handle as well as the label. The browser and Android used their platform font rendering.

| Label | Crop | Off differences | On differences |
| --- | ---: | ---: | ---: |
| Chinese | 149×81 | 548 | 884 |
| Outline icon | 157×81 | 306 | 449 |
| Numeric | 135×81 | 184 | 379 |

On A015, the first blue video frame showed the handle's left edge at x=6px in the crop. It passed through x=18px at 50ms and x=46px at 117ms, reaching the final x=58px by 184ms. The async recording contained 68 frames with the pending spinner over about 1.06 seconds. Frame timestamps are relative to the phone capture. The complete deployed examples, spinner pixels, and synchronized browser motion still need comparisons.

## TextArea rows and text

The A015 field boxes measured 134px for two rows, 201px for three rows and 335px for five rows at 2.625×. These dimensions match the 17px font and 1.5× line height, rounded to physical pixels. Entering seven lines grew the autosizing fixture from three to five visible rows and preserved its full value.

The initial crops compare A015 to a local Firefox fixture using the upstream TextArea geometry and colors. Each crop is 1,016px wide. A pixel differs when any RGB channel changes by more than 16 levels.

| Case | Crop height | Differing pixels |
| --- | ---: | ---: |
| Controlled placeholder | 134 | 2,351 |
| Fixed five rows | 335 | 2,351 |
| Autosize at minimum | 201 | 2,351 |
| Counter | 206 | 8,021 |
| Limit and counter | 206 | 9,197 |
| Disabled | 134 | 6,435 |
| Read-only | 134 | 7,103 |

The placeholder, enabled content, and disabled content matched the expected solid colors. The first line's ink began one pixel lower on Android in the placeholder and poem crops. Counter glyph position and rasterization also differed. These crops exclude the surrounding demo headings and do not verify deployed page pixels.

## Toast panel and placement

On A015, the top, center and bottom panel centers were at y=480, 1,200 and 1,920px of the 2,400px portal viewport. The multiline panel measured 536×184px, the three static icon panels 394×360px, and the loading panel 394×412px. Firefox rendered the pinned CSS and artwork at 2.625×. The multiline panel measured 536×182px in Firefox, the static icon panels 394×360px, and the short text panel 266×122px compared with 276×124px on A015.

These centered crops compare only pixels that were white in the underlying Android screen. A pixel differs when any RGB channel changes by more than 16 levels.

| Variant | Comparable pixels | Differing pixels |
| --- | ---: | ---: |
| Multiline | 98,325 | 9,186 |
| Success | 136,183 | 3,169 |
| Failure | 136,183 | 3,926 |
| Upload | 136,183 | 2,578 |
| Top | 34,224 | 4,370 |
| Bottom | 34,224 | 4,370 |

The A015 timing run found the top toast fully faded out by the 2.17-second sample after the tap command returned. The five-second countdown showed the four- and two-second labels before dismissing. The deployed example, loader pixels, and synchronized browser transitions remain open.

## VirtualInput field and caret

A015 and Firefox rendered four isolated field states at 2.625×. The phone crop widths were 1,016px. The Firefox fixture used the upstream colors, font sizes, letter spacing, and 1.5× line height. A pixel differs when any RGB channel changes by more than 16 levels.

| State | Crop height | Differing pixels |
| --- | ---: | ---: |
| Left-aligned placeholder | 67 | 3,658 |
| Disabled text | 67 | 10,290 |
| Right-aligned placeholder | 67 | 4,202 |
| Initial amount | 158 | 1,433 |

The right-aligned placeholder ended at the same physical pixel in both crops. The opaque gray caret matched all 165 pixels of the 3×55 crop, beginning 3px below the top of the field. The Android capture also showed off and intermediate opacity frames. The complete deployed page, keypad pixels, and paired motion remain open.

## JumboTabs header and centering

A015 and Firefox rendered the first three-tab header at 2.625×. The Firefox fixture used the upstream flex, spacing, text, and pill rules. In the 1,080×180 crop, 14,057 of 194,400 pixels differed by more than 16 levels in at least one RGB channel. The first active pill began at x=105px on both platforms. Its fully filled rows spanned y=96–144 on A015 and y=95–146 in Firefox, relative to the crop.

On A015, selecting Cappuccino in the overflowing fixture moved its center from x=701px to x=540px in a 1,080px viewport. The full deployed example and synchronized browser scroll timing remain open.

## Result status icons

The live Result example and the A015 used the same six SVG paths. The browser's viewport declared a 52px icon for each state. For the first three states, the browser crop excludes the desktop scrollbar, and the 137px Android icon crop is downsampled to 52px with a box filter. Both images are converted to the same sRGB profile before comparing RGB values.

| Icon | Pixels differing by more than 16 levels | Exact RGB differences |
| --- | ---: | ---: |
| Success | 114 / 2,704 | 1,806 |
| Waiting | 93 / 2,704 | 1,818 |
| Info | 92 / 2,704 | 1,813 |

These three crops still differ after color normalization. The other icon rasters and full Result sections remain open. [Upstream Result example](https://ant-design-mobile.antgroup.com/~demos/result-demo1)

## Grid cells and Empty artwork

The 411px browser viewport and A015 captures were converted to a common sRGB profile. Android crops were downsampled to the corresponding browser dimensions with a box filter. Crops were aligned to each declared cell or illustration rather than the app navigation bar.

| Paired case | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Grid, all ten cells across both layouts | 304 / 29,971 |
| Empty, default illustration | 0 / 2,624 |
| Empty, illustration with description | 0 / 2,624 |
| Empty, enlarged illustration | 115 / 10,496 |
| Empty, custom question icon | 310 / 2,304 |

The zero-difference counts use the 16-level threshold. The heading and description text outside the selected crops still need full-page comparison. [Grid example](https://ant-design-mobile.antgroup.com/~demos/grid-demo1) · [Empty example](https://ant-design-mobile.antgroup.com/~demos/empty-demo1)

## Radio marks

The 411px browser capture and A015 capture were converted to sRGB. Three default marks were cropped at their rendered bounds and the Android marks were downsampled to 22 × 22 pixels with a box filter.

| Mark | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Unchecked | 0 / 484 |
| Checked | 52 / 484 |
| Disabled unchecked | 0 / 484 |

The checked mark still differs. Custom glyphs and full sections need paired pixel comparisons. [Basic Radio example](https://ant-design-mobile.antgroup.com/~demos/radio-demo1) · [Custom Radio example](https://ant-design-mobile.antgroup.com/~demos/radio-demo2)

## Input text crops

A015 and 411px browser captures were normalized to sRGB and aligned by each field’s bounds. Android crops were downsampled to 160 × 26 with a box filter.

| Field | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Placeholder | 563 / 4,160 |
| Read-only value | 1,532 / 4,160 |
| Disabled value | 1,146 / 4,160 |

The browser computes a 25.5px field height and 40% disabled opacity. The paired text results remain open. The browser’s horizontal Form fields start at 131.6px, while the paired A015 horizontal credential fields start at about 77dp. [Input examples](https://ant-design-mobile.antgroup.com/~demos/input-demo1) · [Form layouts](https://ant-design-mobile.antgroup.com/~demos/input-demo2)

## Footer chips

The first chip in each row was cropped at its fill bounds in 411px browser and A015 captures and converted to sRGB. Android crops were downsampled to the 72 × 25 browser crops. The Android chip fill bounds measured about 71.6 × 25.5dp.

| Chip | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Plain | 158 / 1,800 |
| Linked | 281 / 1,800 |

The crops include the text and rounded edges. Full-row and label comparisons remain open. [Footer examples](https://ant-design-mobile.antgroup.com/~demos/footer-demo1)

## Divider strokes

Text-free portions of the A015 and 411px browser captures were cropped at the rule and converted to sRGB. Android crops were downsampled to 100 × 5 pixels with a box filter.

| Stroke | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Solid | 0 / 500 |
| Dashed | 76 / 500 |

The dash crop still differs after matching the 3:2 dash-to-gap ratio. Label text and vertical stroke crops remain open. [Divider example](https://ant-design-mobile.antgroup.com/~demos/divider-demo1)

## Checkbox marks

Three mark crops from the 411px browser and A015 were converted to sRGB and downsampled to 22 × 22 pixels with a box filter. Removing the duplicate paint around the filled circle kept the edge within tolerance. The remaining checked differences fall on the check glyph.

| Mark | Pixels differing by more than 16 RGB levels |
| --- | ---: |
| Unchecked | 0 / 484 |
| Checked | 20 / 484 |
| Mixed | 28 / 484 |

The other fixtures ran on the A015 and still need paired pixel measurements. [Checkbox examples](https://ant-design-mobile.antgroup.com/~demos/checkbox-demo1)

## Slider drag popover

Both captures show the value 60 while its thumb is held in a drag. The browser and A015 panels were aligned at the top and center, normalized to sRGB and downsampled at the original density ratio. The Android body was roughly 2dp wider than the browser body. In the 41 × 40 crop of the body and arrow, 228 of 1,640 pixels differed by more than 16 RGB levels. The A015 showed no hint before the drag or after release. [Slider example](https://ant-design-mobile.antgroup.com/~demos/slider-demo1)

## Segmented indicator motion

The live browser’s width and translation transitions were sampled at controlled timestamps. A Desktop Compose scene used the same times with a solid custom indicator color to identify the thumb bounds. Positions are normalized to the start and end of the move.

| Time | Browser travel | Compose travel | Compose width change |
| --- | ---: | ---: | ---: |
| 0ms | 0% | 0% | 0% |
| 75ms | 8.7% | 8.4% | 10% |
| 150ms | 51.7% | 52.1% | 50% |
| 225ms | 93.1% | 93.3% | 95% |
| 300ms | 100% | 100% | 100% |

A separate fresh A015 and 411px browser strip comparison found 1,084 of 8,192 pixels over the 16-level threshold after sRGB conversion. The browser strip measured about 244.5 × 32px and the A015 strip about 256 × 32dp. [Segmented reference](https://ant-design-mobile.antgroup.com/~demos/segmented-demo1)

## Swiper paging motion

The web manual-control example was advanced by one slide. The browser samples measure the original slide’s translation. The controlled Desktop samples measure how much of a 400px viewport the next slide fills.

| Time | Browser travel | Compose travel |
| --- | ---: | ---: |
| 50ms | 16.3% | 15.5% |
| 100ms | 41.3% | 40.0% |
| 200ms | 75.8% | 74.8% |
| 350ms | 94.4% | 94.0% |
| 550ms | 99.2% | 99.3% |

A015 video confirmed monotonic intermediate movement through the manual transition. The matched Desktop timestamps cover programmatic movement. Gesture release and full-page pixel pairs remain open. [Swiper reference](https://ant-design-mobile.antgroup.com/~demos/swiper-demo1)
