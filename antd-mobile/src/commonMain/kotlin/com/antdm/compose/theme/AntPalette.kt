package com.antdm.compose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The Ant Design color palette (https://ant.design/docs/spec/colors): twelve hues of ten
 * steps each, step 6 the base color, and the neutral grays. [AntPalette.light] is for light
 * backgrounds, [AntPalette.dark] the dark-theme palettes (each step mixed onto #141414).
 *
 * Generated with the algorithm of @ant-design/colors (MIT); the values match the published
 * palettes (blue-6 #1677FF, red-6 #F5222D, ...). Index 0 is step 1.
 */
@Immutable
class AntHues(
    /** Dust Red. */
    val red: List<Color>,
    /** Volcano. */
    val volcano: List<Color>,
    /** Sunset Orange. */
    val orange: List<Color>,
    /** Calendula Gold. */
    val gold: List<Color>,
    /** Sunrise Yellow. */
    val yellow: List<Color>,
    /** Lime. */
    val lime: List<Color>,
    /** Polar Green. */
    val green: List<Color>,
    /** Cyan. */
    val cyan: List<Color>,
    /** Daybreak Blue. */
    val blue: List<Color>,
    /** Geek Blue. */
    val geekblue: List<Color>,
    /** Golden Purple. */
    val purple: List<Color>,
    /** Magenta. */
    val magenta: List<Color>,
)

object AntPalette {
    val light: AntHues = AntHues(
        red = listOf(Color(0xFFFFF1F0), Color(0xFFFFCCC7), Color(0xFFFFA39E), Color(0xFFFF7875), Color(0xFFFF4D4F), Color(0xFFF5222D), Color(0xFFCF1322), Color(0xFFA8071A), Color(0xFF820014), Color(0xFF5C0011)),
        volcano = listOf(Color(0xFFFFF2E8), Color(0xFFFFD8BF), Color(0xFFFFBB96), Color(0xFFFF9C6E), Color(0xFFFF7A45), Color(0xFFFA541C), Color(0xFFD4380D), Color(0xFFAD2102), Color(0xFF871400), Color(0xFF610B00)),
        orange = listOf(Color(0xFFFFF7E6), Color(0xFFFFE7BA), Color(0xFFFFD591), Color(0xFFFFC069), Color(0xFFFFA940), Color(0xFFFA8C16), Color(0xFFD46B08), Color(0xFFAD4E00), Color(0xFF873800), Color(0xFF612500)),
        gold = listOf(Color(0xFFFFFBE6), Color(0xFFFFF1B8), Color(0xFFFFE58F), Color(0xFFFFD666), Color(0xFFFFC53D), Color(0xFFFAAD14), Color(0xFFD48806), Color(0xFFAD6800), Color(0xFF874D00), Color(0xFF613400)),
        yellow = listOf(Color(0xFFFEFFE6), Color(0xFFFFFFB8), Color(0xFFFFFB8F), Color(0xFFFFF566), Color(0xFFFFEC3D), Color(0xFFFADB14), Color(0xFFD4B106), Color(0xFFAD8B00), Color(0xFF876800), Color(0xFF614700)),
        lime = listOf(Color(0xFFFCFFE6), Color(0xFFF4FFB8), Color(0xFFEAFF8F), Color(0xFFD3F261), Color(0xFFBAE637), Color(0xFFA0D911), Color(0xFF7CB305), Color(0xFF5B8C00), Color(0xFF3F6600), Color(0xFF254000)),
        green = listOf(Color(0xFFF6FFED), Color(0xFFD9F7BE), Color(0xFFB7EB8F), Color(0xFF95DE64), Color(0xFF73D13D), Color(0xFF52C41A), Color(0xFF389E0D), Color(0xFF237804), Color(0xFF135200), Color(0xFF092B00)),
        cyan = listOf(Color(0xFFE6FFFB), Color(0xFFB5F5EC), Color(0xFF87E8DE), Color(0xFF5CDBD3), Color(0xFF36CFC9), Color(0xFF13C2C2), Color(0xFF08979C), Color(0xFF006D75), Color(0xFF00474F), Color(0xFF002329)),
        blue = listOf(Color(0xFFE6F4FF), Color(0xFFBAE0FF), Color(0xFF91CAFF), Color(0xFF69B1FF), Color(0xFF4096FF), Color(0xFF1677FF), Color(0xFF0958D9), Color(0xFF003EB3), Color(0xFF002C8C), Color(0xFF001D66)),
        geekblue = listOf(Color(0xFFF0F5FF), Color(0xFFD6E4FF), Color(0xFFADC6FF), Color(0xFF85A5FF), Color(0xFF597EF7), Color(0xFF2F54EB), Color(0xFF1D39C4), Color(0xFF10239E), Color(0xFF061178), Color(0xFF030852)),
        purple = listOf(Color(0xFFF9F0FF), Color(0xFFEFDBFF), Color(0xFFD3ADF7), Color(0xFFB37FEB), Color(0xFF9254DE), Color(0xFF722ED1), Color(0xFF531DAB), Color(0xFF391085), Color(0xFF22075E), Color(0xFF120338)),
        magenta = listOf(Color(0xFFFFF0F6), Color(0xFFFFD6E7), Color(0xFFFFADD2), Color(0xFFFF85C0), Color(0xFFF759AB), Color(0xFFEB2F96), Color(0xFFC41D7F), Color(0xFF9E1068), Color(0xFF780650), Color(0xFF520339)),
    )

    val dark: AntHues = AntHues(
        red = listOf(Color(0xFF2A1215), Color(0xFF431418), Color(0xFF58181C), Color(0xFF791A1F), Color(0xFFA61D24), Color(0xFFD32029), Color(0xFFE84749), Color(0xFFF37370), Color(0xFFF89F9A), Color(0xFFFAC8C3)),
        volcano = listOf(Color(0xFF2B1611), Color(0xFF441D12), Color(0xFF592716), Color(0xFF7C3118), Color(0xFFAA3E19), Color(0xFFD84A1B), Color(0xFFE87040), Color(0xFFF3956A), Color(0xFFF8B692), Color(0xFFFAD4BC)),
        orange = listOf(Color(0xFF2B1D11), Color(0xFF442A11), Color(0xFF593815), Color(0xFF7C4A15), Color(0xFFAA6215), Color(0xFFD87A16), Color(0xFFE89A3C), Color(0xFFF3B765), Color(0xFFF8CF8D), Color(0xFFFAE3B7)),
        gold = listOf(Color(0xFF2B2111), Color(0xFF443111), Color(0xFF594214), Color(0xFF7C5914), Color(0xFFAA7714), Color(0xFFD89614), Color(0xFFE8B339), Color(0xFFF3CC62), Color(0xFFF8DF8B), Color(0xFFFAEDB5)),
        yellow = listOf(Color(0xFF2B2611), Color(0xFF443B11), Color(0xFF595014), Color(0xFF7C6E14), Color(0xFFAA9514), Color(0xFFD8BD14), Color(0xFFE8D639), Color(0xFFF3EA62), Color(0xFFF8F48B), Color(0xFFFAFAB5)),
        lime = listOf(Color(0xFF1F2611), Color(0xFF2E3C10), Color(0xFF3E4F13), Color(0xFF536D13), Color(0xFF6F9412), Color(0xFF8BBB11), Color(0xFFA9D134), Color(0xFFC9E75D), Color(0xFFE4F88B), Color(0xFFF0FAB5)),
        green = listOf(Color(0xFF162312), Color(0xFF1D3712), Color(0xFF274916), Color(0xFF306317), Color(0xFF3C8618), Color(0xFF49AA19), Color(0xFF6ABE39), Color(0xFF8FD460), Color(0xFFB2E58B), Color(0xFFD5F2BB)),
        cyan = listOf(Color(0xFF112123), Color(0xFF113536), Color(0xFF144848), Color(0xFF146262), Color(0xFF138585), Color(0xFF13A8A8), Color(0xFF33BCB7), Color(0xFF58D1C9), Color(0xFF84E2D8), Color(0xFFB2F1E8)),
        blue = listOf(Color(0xFF111A2C), Color(0xFF112545), Color(0xFF15325B), Color(0xFF15417E), Color(0xFF1554AD), Color(0xFF1668DC), Color(0xFF3C89E8), Color(0xFF65A9F3), Color(0xFF8DC5F8), Color(0xFFB7DCFA)),
        geekblue = listOf(Color(0xFF131629), Color(0xFF161D40), Color(0xFF1C2755), Color(0xFF203175), Color(0xFF263EA0), Color(0xFF2B4ACB), Color(0xFF5273E0), Color(0xFF7F9EF3), Color(0xFFA8C1F8), Color(0xFFD2E0FA)),
        purple = listOf(Color(0xFF1A1325), Color(0xFF24163A), Color(0xFF301C4D), Color(0xFF3E2069), Color(0xFF51258F), Color(0xFF642AB5), Color(0xFF854ECA), Color(0xFFAB7AE0), Color(0xFFCDA8F0), Color(0xFFEBD7FA)),
        magenta = listOf(Color(0xFF291321), Color(0xFF40162F), Color(0xFF551C3B), Color(0xFF75204F), Color(0xFFA02669), Color(0xFFCB2B83), Color(0xFFE0529C), Color(0xFFF37FB7), Color(0xFFF8A8CC), Color(0xFFFAD2E3)),
    )

    /** Neutral grays, gray-1 (white) to gray-13 (black). Index 0 is gray-1. */
    val gray: List<Color> = listOf(Color(0xFFFFFFFF), Color(0xFFFAFAFA), Color(0xFFF5F5F5), Color(0xFFF0F0F0), Color(0xFFD9D9D9), Color(0xFFBFBFBF), Color(0xFF8C8C8C), Color(0xFF595959), Color(0xFF434343), Color(0xFF262626), Color(0xFF1F1F1F), Color(0xFF141414), Color(0xFF000000))
}
