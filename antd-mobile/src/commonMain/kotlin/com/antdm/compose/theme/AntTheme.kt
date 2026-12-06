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

private val L = AntPalette.light
private val D = AntPalette.dark
/** gray-[n] of the Ant Design neutral palette (1 = white, 13 = black). */
private fun gray(n: Int) = AntPalette.gray[n - 1]

/**
 * Shared design tokens based on Ant Design Mobile’s web theme, in the colors of the Ant Design
 * palette ([AntPalette]): blue-6 primary, red-6 error, gold-6 warning, green-6 success, and the
 * neutral grays for text, fills and lines.
 */
@Immutable
data class AntTheme(
    // text colors
    val colorTextBase: Color = gray(10),
    val colorTextBaseInverse: Color = Color(0xFFFFFFFF),
    val colorTextPlaceholder: Color = gray(6),
    val colorTextDisabled: Color = gray(6),
    val colorTextCaption: Color = gray(7),
    val colorTextParagraph: Color = gray(8),
    val colorIconBase: Color = gray(6),

    // fills
    val fillBody: Color = gray(3),
    val fillBase: Color = gray(1),
    val fillTap: Color = gray(4),
    val fillDisabled: Color = gray(3),
    val fillMask: Color = Color(0f, 0f, 0f, 0.4f),
    val fillGrey: Color = gray(3),
    val fillDivider: Color = gray(4),

    // brand
    val brandPrimary: Color = L.blue[5],
    val brandPrimaryTap: Color = L.blue[6],
    val brandSuccess: Color = L.green[5],
    val brandWarning: Color = L.gold[5],
    val brandError: Color = L.red[5],
    val brandImportant: Color = L.volcano[5],

    val colorLink: Color = brandPrimary,

    // borders
    val borderColorBase: Color = gray(4),
    val borderColorThin: Color = gray(4),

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
    val warningButtonFillTap: Color = L.gold[6],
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
    val tabBarFill: Color = gray(1),
    val tabBarHeight: Dp = 48.dp,

    // toast
    val toastFill: Color = Color(0f, 0f, 0f, 0.8f),

    // search bar
    val searchBarFill: Color = gray(3),
    val searchBarHeight: Dp = 32.dp,
    val searchBarInputHeight: Dp = 32.dp,
    val searchBarFontSize: TextUnit = 15.sp,
    val searchColorIcon: Color = gray(7),

    // notice bar
    val noticeBarFill: Color = L.gold[0],
    val noticeBarHeight: Dp = 36.dp,

    // checkbox
    val checkboxFillDisabled: Color = gray(3),
    val checkboxBorder: Color = gray(5),
    val checkboxBorderDisabled: Color = gray(6),

    // switch
    val switchUnchecked: Color = borderColorBase,
    val switchUncheckedDisabled: Color = gray(6).copy(alpha = 0.4f),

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
    val colorRateFull: Color = L.yellow[5],
    val colorRateEmpty: Color = gray(4),
    val fillSelection: Color = L.blue[0],
) {
    companion object {
        /**
         * The dark theme, in the Ant Design dark palette: [AntPalette.dark] hues (step 6), the
         * black body under gray-12 surfaces, gray-5 text. Pass it to AntProvider to opt in.
         */
        fun dark(): AntTheme = AntTheme(
            colorTextBase = gray(5),
            colorTextParagraph = gray(6),
            colorTextCaption = gray(7),
            colorTextPlaceholder = gray(8),
            colorTextDisabled = gray(8),
            colorIconBase = gray(9),
            fillBody = gray(13),
            fillBase = gray(12),
            fillGrey = gray(11),
            fillSelection = D.blue[0],
            fillTap = gray(11),
            fillDisabled = gray(11),
            fillDivider = gray(10),
            fillMask = Color(0f, 0f, 0f, 0.6f),
            brandPrimary = D.blue[5],
            brandPrimaryTap = D.blue[4],
            brandSuccess = D.green[5],
            brandWarning = D.gold[5],
            warningButtonFillTap = D.gold[4],
            brandError = D.red[5],
            brandImportant = D.volcano[5],
            borderColorBase = gray(10),
            borderColorThin = gray(10),
            tabBarFill = gray(12),
            searchBarFill = gray(11),
            searchColorIcon = gray(7),
            noticeBarFill = D.gold[0],
            checkboxBorder = gray(8),
            checkboxBorderDisabled = gray(9),
            checkboxFillDisabled = gray(11),
            // antd dark algorithm: an off switch is colorTextQuaternary (white 25%), not a border.
            switchUnchecked = Color.White.copy(alpha = 0.25f),
            switchUncheckedDisabled = gray(9).copy(alpha = 0.4f),
            colorRateFull = D.yellow[5],
            colorRateEmpty = gray(10),
        )

        val current: AntTheme
            @Composable @ReadOnlyComposable get() = LocalAntTheme.current
    }
}

val LocalAntTheme = staticCompositionLocalOf { AntTheme() }

/** RN-style `${color}XX` alpha suffix helper: `color.hexAlpha(0x4D)`. */
fun Color.hexAlpha(alpha: Int): Color = copy(alpha = alpha / 255f)
