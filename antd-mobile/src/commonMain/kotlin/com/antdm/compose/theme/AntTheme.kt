package com.antdm.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrandPrimary = Color(0xFF108EE9)
private val BrandPrimaryTap = Color(0xFF1284D6)

/**
 * Design tokens, a 1:1 port of `components/style/themes/default.tsx` from
 * ant-design-mobile-rn. Token names are the camelCase form of the RN keys
 * (`color_text_base` → [colorTextBase]).
 *
 * As in RN, derived tokens (e.g. [primaryButtonFill]) are resolved from their
 * defaults, so overriding [brandPrimary] alone does not recolor buttons.
 */
@Immutable
data class AntTheme(
    // text colors
    val colorTextBase: Color = Color(0xFF000000),
    val colorTextBaseInverse: Color = Color(0xFFFFFFFF),
    val colorTextPlaceholder: Color = Color(0xFFBBBBBB),
    val colorTextDisabled: Color = Color(0xFFBBBBBB),
    val colorTextCaption: Color = Color(0xFF888888),
    val colorTextParagraph: Color = Color(0xFF333333),
    val colorLink: Color = BrandPrimary,
    val colorIconBase: Color = Color(0xFFCCCCCC),

    // fills
    val fillBody: Color = Color(0xFFF5F5F9),
    val fillBase: Color = Color(0xFFFFFFFF),
    val fillTap: Color = Color(0xFFDDDDDD),
    val fillDisabled: Color = Color(0xFFDDDDDD),
    val fillMask: Color = Color(0f, 0f, 0f, 0.4f),
    val fillGrey: Color = Color(0xFFF7F7F7),
    val fillDivider: Color = Color(0xFFC6C6C6),

    // brand
    val brandPrimary: Color = BrandPrimary,
    val brandPrimaryTap: Color = BrandPrimaryTap,
    val brandSuccess: Color = Color(0xFF6ABF47),
    val brandWarning: Color = Color(0xFFFAAD14),
    val brandError: Color = Color(0xFFF4333C),
    val brandImportant: Color = Color(0xFFFF5B05),

    // borders
    val borderColorBase: Color = Color(0xFFDDDDDD),
    val borderColorThin: Color = Color(0xFFEEEEEE),

    // font sizes
    val fontSizeIcontext: TextUnit = 10.sp,
    val fontSizeCaptionSm: TextUnit = 12.sp,
    val fontSizeBase: TextUnit = 14.sp,
    val fontSizeSubhead: TextUnit = 15.sp,
    val fontSizeCaption: TextUnit = 16.sp,
    val fontSizeHeading: TextUnit = 17.sp,

    // radius
    val radiusXs: Dp = 2.dp,
    val radiusSm: Dp = 3.dp,
    val radiusMd: Dp = 5.dp,
    val radiusLg: Dp = 7.dp,

    // border widths
    val borderWidthSm: Dp = 0.5.dp,
    val borderWidthMd: Dp = 1.dp,
    val borderWidthLg: Dp = 2.dp,

    // horizontal spacing
    val hSpacingSm: Dp = 5.dp,
    val hSpacingMd: Dp = 8.dp,
    val hSpacingLg: Dp = 15.dp,

    // vertical spacing
    val vSpacingXs: Dp = 3.dp,
    val vSpacingSm: Dp = 6.dp,
    val vSpacingMd: Dp = 9.dp,
    val vSpacingLg: Dp = 15.dp,
    val vSpacingXl: Dp = 21.dp,

    // icon sizes
    val iconSizeXxs: Dp = 15.dp,
    val iconSizeXs: Dp = 18.dp,
    val iconSizeSm: Dp = 21.dp,
    val iconSizeMd: Dp = 22.dp,
    val iconSizeLg: Dp = 36.dp,

    // action-sheet
    val actionsheetItemHeight: Dp = 50.dp,
    val actionsheetItemFontSize: TextUnit = 18.sp,

    // button
    val buttonHeight: Dp = 47.dp,
    val buttonFontSize: TextUnit = 18.sp,
    val buttonHeightSm: Dp = 23.dp,
    val buttonFontSizeSm: TextUnit = 12.sp,
    val primaryButtonFill: Color = BrandPrimary,
    val primaryButtonFillTap: Color = BrandPrimaryTap,
    val ghostButtonColor: Color = BrandPrimary,
    val ghostButtonFillTap: Color = BrandPrimary.copy(alpha = 0x99 / 255f),
    val warningButtonFill: Color = Color(0xFFE94F4F),
    val warningButtonFillTap: Color = Color(0xFFD24747),
    val linkButtonFontSize: TextUnit = 16.sp,

    // modal
    val modalFontSizeHeading: TextUnit = 18.sp,
    val modalButtonFontSize: TextUnit = 18.sp,
    val modalButtonHeight: Dp = 50.dp,

    // list
    val listItemHeightSm: Dp = 35.dp,
    val listItemHeight: Dp = 44.dp,

    // tabs
    val tabsHeight: Dp = 42.dp,
    val tabsFontSizeHeading: TextUnit = 15.sp,

    // tab bar
    val tabBarFill: Color = Color(0xFFEBEEEF),
    val tabBarHeight: Dp = 50.dp,

    // toast
    val toastFill: Color = Color(0f, 0f, 0f, 0.8f),

    // search bar
    val searchBarFill: Color = Color(0xFFEFEFF4),
    val searchBarHeight: Dp = 44.dp,
    val searchBarInputHeight: Dp = 28.dp,
    val searchBarFontSize: TextUnit = 15.sp,
    val searchColorIcon: Color = Color(0xFFBBBBBB),

    // notice bar
    val noticeBarFill: Color = Color(0xFFFFFADA),
    val noticeBarHeight: Dp = 36.dp,

    // checkbox
    val checkboxFillDisabled: Color = Color(0xFFF5F5F5),
    val checkboxBorder: Color = Color(0xFFD9D9D9),
    val checkboxBorderDisabled: Color = Color(0xFFB9B9B9),

    // switch
    val switchUnchecked: Color = Color(0xFFCCCCCC),
    val switchUncheckedDisabled: Color = Color(0x66CCCCCC),

    // tag
    val tagHeight: Dp = 25.dp,
    val tagSmallHeight: Dp = 15.dp,

    // picker
    val pickerHeaderHeight: Dp = 44.dp,
    val pickerItemHeight: Dp = 34.dp,

    // form
    val prefixWidth: Dp = 65.dp,
    val prefixPadding: Dp = 6.dp,
    /** Fraction of the row width (RN: `'70%'`). */
    val extraMaxWidth: Float = 0.7f,

    // tooltip
    val tooltipDark: Color = Color(0f, 0f, 0f, 0.9f),
    val tooltipBorderRadius: Dp = 8.dp,
    val tooltipArrowSize: Dp = 8.dp,

    // skeleton
    val skeletonBackgroundColor: Color = Color(190 / 255f, 190 / 255f, 190 / 255f, 0.2f),

    // rate
    val rateIconSize: Dp = 32.dp,
    val colorRateFull: Color = Color(0xFFFF9F18),
    val colorRateEmpty: Color = Color(0xFFE5E5E5),
) {
    companion object {
        val current: AntTheme
            @Composable @ReadOnlyComposable get() = LocalAntTheme.current
    }
}

val LocalAntTheme = staticCompositionLocalOf { AntTheme() }

/** RN-style `${color}XX` alpha suffix helper: `color.hexAlpha(0x4D)`. */
fun Color.hexAlpha(alpha: Int): Color = copy(alpha = alpha / 255f)
