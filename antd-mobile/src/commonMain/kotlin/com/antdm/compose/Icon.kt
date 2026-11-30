package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.antdm.compose.icon.FillGlyphMap
import com.antdm.compose.icon.OutlineGlyphMap
import com.antdm.compose.resources.Res
import com.antdm.compose.resources.antfill
import com.antdm.compose.resources.antoutline
import com.antdm.compose.theme.AntTheme
import org.jetbrains.compose.resources.Font

/** Named sizes of RN `Icon` (`xxs` … `lg`). */
enum class IconSize(val value: TextUnit) { Xxs(15.sp), Xs(18.sp), Sm(21.sp), Md(22.sp), Lg(36.sp) }

@Composable
fun antOutlineFontFamily(): FontFamily = FontFamily(Font(Res.font.antoutline))

@Composable
fun antFillFontFamily(): FontFamily = FontFamily(Font(Res.font.antfill))

/**
 * Port of RN `Icon` (`IconOutline` from `@ant-design/icons-react-native`), rendered — like in RN —
 * as a text glyph of the antoutline icon font, so metrics and baseline are identical.
 *
 * @param name icon name, e.g. `"right"`, `"check-circle"` — see [OutlineGlyphMap].
 * @param color defaults to `theme.colorIconBase`.
 */
@Composable
fun Icon(
    name: String,
    modifier: Modifier = Modifier,
    size: TextUnit = IconSize.Md.value,
    color: Color? = null,
    style: TextStyle = TextStyle.Default,
) {
    GlyphIcon(OutlineGlyphMap[name], antOutlineFontFamily(), modifier, size, color ?: AntTheme.current.colorIconBase, style)
}

@Composable
fun Icon(name: String, size: IconSize, modifier: Modifier = Modifier, color: Color? = null, style: TextStyle = TextStyle.Default) =
    Icon(name, modifier, size.value, color, style)

/** `IconFill` from `@ant-design/icons-react-native` (default color black, size 14 like upstream). */
@Composable
fun IconFill(
    name: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    color: Color = Color.Black,
    style: TextStyle = TextStyle.Default,
) {
    GlyphIcon(FillGlyphMap[name], antFillFontFamily(), modifier, size, color, style)
}

/** `IconOutline` from `@ant-design/icons-react-native` (default color black, size 14 like upstream). */
@Composable
fun IconOutline(
    name: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    color: Color = Color.Black,
    style: TextStyle = TextStyle.Default,
) {
    GlyphIcon(OutlineGlyphMap[name], antOutlineFontFamily(), modifier, size, color, style)
}

@Composable
private fun GlyphIcon(glyph: Int?, family: FontFamily, modifier: Modifier, size: TextUnit, color: Color, style: TextStyle) {
    Text(
        text = glyph?.toChar()?.toString() ?: "?",
        modifier = modifier,
        style = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Normal,
            fontSize = size,
            color = color,
        ).merge(style),
    )
}
