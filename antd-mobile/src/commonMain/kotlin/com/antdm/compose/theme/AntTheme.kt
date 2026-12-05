package com.antdm.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrandPrimary = Color(0xFF1677FF)
private val BrandPrimaryTap = Color(0xFF146DEC)

/** Shared design tokens based on Ant Design Mobile’s web theme. */
@Immutable
data class AntTheme(
    // text colors
    val colorTextBase: Color = Color(0xFF333333),
    val colorTextBaseInverse: Color = Color(0xFFFFFFFF),
    val colorTextPlaceholder: Color = Color(0xFF999999),
    val colorTextDisabled: Color = Color(0xFF999999),
    val colorTextCaption: Color = Color(0xFF999999),
    val colorTextParagraph: Color = Color(0xFF666666),
    val colorIconBase: Color = Color(0xFFCCCCCC),

    // fills
    val fillBody: Color = Color(0xFFF5F5F5),
    val fillBase: Color = Color(0xFFFFFFFF),
    val fillTap: Color = Color(0xFFEEEEEE),
    val fillDisabled: Color = Color(0xFFEEEEEE),
    val fillMask: Color = Color(0f, 0f, 0f, 0.4f),
    val fillGrey: Color = Color(0xFFF5F5F5),
    val fillDivider: Color = Color(0xFFEEEEEE),

    // brand
    val brandPrimary: Color = BrandPrimary,
    val brandPrimaryTap: Color = BrandPrimaryTap,
    val brandSuccess: Color = Color(0xFF00B578),
    val brandWarning: Color = Color(0xFFFF8F1F),
    val brandError: Color = Color(0xFFFF3141),
    val brandImportant: Color = Color(0xFFFF6430),

    val colorLink: Color = brandPrimary,

    // borders
    val borderColorBase: Color = Color(0xFFEEEEEE),
    val borderColorThin: Color = Color(0xFFEEEEEE),

    // font sizes
    /**
     * Text family. Null follows the web `--adm-font-family` stack: Roboto on Android (even when the
     * OEM system font differs) and the platform system font elsewhere. Use `FontFamily.Default` for
     * the OS font.
     */
    val fontFamily: FontFamily? = null,
    val fontSizeIcontext: TextUnit = 10.sp,
    val fontSizeCaptionSm: TextUnit = 12.sp,
    val fontSizeBase: TextUnit = 13.sp,
    val fontSizeSubhead: TextUnit = 15.sp,
    val fontSizeCaption: TextUnit = 16.sp,
    val fontSizeHeading: TextUnit = 17.sp,

    // radius
    val radiusXs: Dp = 2.dp,
    val radiusSm: Dp = 4.dp,
    val radiusMd: Dp = 8.dp,
    val radiusLg: Dp = 12.dp,

    // border widths
    val borderWidthSm: Dp = 0.5.dp,
    val borderWidthMd: Dp = 1.dp,
    val borderWidthLg: Dp = 2.dp,

    // horizontal spacing
    val hSpacingSm: Dp = 5.dp,
    val hSpacingMd: Dp = 8.dp,
    val hSpacingLg: Dp = 12.dp,

    // vertical spacing
    val vSpacingXs: Dp = 3.dp,
    val vSpacingSm: Dp = 8.dp,
    val vSpacingMd: Dp = 12.dp,
    val vSpacingLg: Dp = 16.dp,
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
    val primaryButtonFill: Color = brandPrimary,
    val primaryButtonFillTap: Color = brandPrimaryTap,
    val ghostButtonColor: Color = brandPrimary,
    val ghostButtonFillTap: Color = brandPrimary.copy(alpha = 0.6f),
    val warningButtonFill: Color = brandWarning,
    val warningButtonFillTap: Color = Color(0xFFEB831C),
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
    val tabsFontSizeHeading: TextUnit = 17.sp,

    // tab bar
    val tabBarFill: Color = Color(0xFFFFFFFF),
    val tabBarHeight: Dp = 48.dp,

    // toast
    val toastFill: Color = Color(0f, 0f, 0f, 0.8f),

    // search bar
    val searchBarFill: Color = Color(0xFFF5F5F5),
    val searchBarHeight: Dp = 32.dp,
    val searchBarInputHeight: Dp = 32.dp,
    val searchBarFontSize: TextUnit = 15.sp,
    val searchColorIcon: Color = Color(0xFF999999),

    // notice bar
    val noticeBarFill: Color = Color(0xFFFFFADA),
    val noticeBarHeight: Dp = 36.dp,

    // checkbox
    val checkboxFillDisabled: Color = Color(0xFFF5F5F5),
    val checkboxBorder: Color = Color(0xFFD9D9D9),
    val checkboxBorderDisabled: Color = Color(0xFFB9B9B9),

    // switch
    val switchUnchecked: Color = borderColorBase,
    val switchUncheckedDisabled: Color = Color(0x66CCCCCC),

    // tag
    val tagHeight: Dp = 25.dp,
    val tagSmallHeight: Dp = 15.dp,

    // picker
    val pickerHeaderHeight: Dp = 44.dp,
    val pickerItemHeight: Dp = 34.dp,

    // form
    val prefixWidth: Dp = 115.6.dp,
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
    val fillSelection: Color = Color(0xFFE7F1FF),
) {
    companion object {
        /** Web dark palette. Pass it to AntProvider to opt in. */
        fun dark(): AntTheme = AntTheme(
            colorTextBase = Color(0xFFE6E6E6),
            colorTextParagraph = Color(0xFFB3B3B3),
            colorTextCaption = Color(0xFF808080),
            colorTextPlaceholder = Color(0xFF808080),
            colorTextDisabled = Color(0xFF808080),
            colorIconBase = Color(0xFF4D4D4D),
            fillBody = Color(0xFF1A1A1A),
            fillBase = Color(0xFF1A1A1A),
            fillGrey = Color(0xFF0A0A0A),
            fillSelection = Color(0xFF0D2543),
            fillTap = Color(0xFF2B2B2B),
            fillDisabled = Color(0xFF2B2B2B),
            fillDivider = Color(0xFF2B2B2B),
            brandPrimary = Color(0xFF3086FF),
            brandSuccess = Color(0xFF34B368),
            brandWarning = Color(0xFFFFA930),
            brandError = Color(0xFFFF4A58),
            brandImportant = Color(0xFFE65A2B),
            borderColorBase = Color(0xFF2B2B2B),
            borderColorThin = Color(0xFF2B2B2B),
            tabBarFill = Color(0xFF1A1A1A),
        )

        val current: AntTheme
            @Composable @ReadOnlyComposable get() = LocalAntTheme.current
    }
}

val LocalAntTheme = staticCompositionLocalOf { AntTheme() }

/** RN-style `${color}XX` alpha suffix helper: `color.hexAlpha(0x4D)`. */
fun Color.hexAlpha(alpha: Int): Color = copy(alpha = alpha / 255f)
