package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.LocalAntLocale
import com.antdm.compose.locale.zhCN
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.theme.LocalAntTheme

/** Components that may request haptic feedback, as in RN's `HapticsContext`. */
enum class HapticsComponent { Picker, Stepper, Slider, Switch }

val LocalAntHaptics = staticCompositionLocalOf<((HapticsComponent) -> Unit)?> { null }

/** RN `DisabledContext`: disables every form control beneath it. */
val LocalAntDisabled = compositionLocalOf { false }

/** Component icon defaults inherited by nested content. Null slots inherit their parent value. */
@Immutable
data class AntComponentIcons(
    val checkListActive: (@Composable () -> Unit)? = null,
    val collapseArrow: (@Composable (Boolean) -> Unit)? = null,
    val dropdownArrow: (@Composable () -> Unit)? = null,
    val formHelp: (@Composable () -> Unit)? = null,
    val inputClear: (@Composable () -> Unit)? = null,
    val listArrow: (@Composable () -> Unit)? = null,
    val navBarBack: (@Composable () -> Unit)? = null,
    val noticeBarIcon: (@Composable () -> Unit)? = null,
    val noticeBarClose: (@Composable () -> Unit)? = null,
    val popupClose: (@Composable () -> Unit)? = null,
    val searchBarIcon: (@Composable () -> Unit)? = null,
    val result: Map<ResultStatus, @Composable () -> Unit> = emptyMap(),
) {
    internal fun over(parent: AntComponentIcons): AntComponentIcons = AntComponentIcons(
        checkListActive = checkListActive ?: parent.checkListActive,
        collapseArrow = collapseArrow ?: parent.collapseArrow,
        dropdownArrow = dropdownArrow ?: parent.dropdownArrow,
        formHelp = formHelp ?: parent.formHelp,
        inputClear = inputClear ?: parent.inputClear,
        listArrow = listArrow ?: parent.listArrow,
        navBarBack = navBarBack ?: parent.navBarBack,
        noticeBarIcon = noticeBarIcon ?: parent.noticeBarIcon,
        noticeBarClose = noticeBarClose ?: parent.noticeBarClose,
        popupClose = popupClose ?: parent.popupClose,
        searchBarIcon = searchBarIcon ?: parent.searchBarIcon,
        result = parent.result + result,
    )
}

internal val LocalAntIcons = staticCompositionLocalOf { AntComponentIcons() }

/** Defaults used by root providers and imperative entry points. */
@Immutable
data class AntDefaultConfig(
    val locale: AntLocale = zhCN,
    val theme: AntTheme? = null,
    val isRTL: Boolean? = null,
    val icons: AntComponentIcons = AntComponentIcons(),
)

private val defaultConfig = mutableStateOf(AntDefaultConfig())
private val LocalAntProviderInstalled = staticCompositionLocalOf { false }

fun getDefaultConfig(): AntDefaultConfig = defaultConfig.value

/** Replaces the process-wide defaults. Call on the UI thread. */
fun setDefaultConfig(config: AntDefaultConfig) {
    defaultConfig.value = config
}

/**
 * Port of RN `Provider` (a.k.a. ConfigProvider): theme, locale, haptics, RTL and the root
 * [PortalHost] used by Modal / Toast / ActionSheet / Popover.
 *
 * A nested provider only overrides what it is given and reuses the outer portal host.
 */
@Composable
fun AntProvider(
    theme: AntTheme? = null,
    locale: AntLocale? = null,
    onHaptics: ((HapticsComponent) -> Unit)? = null,
    isRTL: Boolean? = null,
    icons: AntComponentIcons? = null,
    content: @Composable () -> Unit,
) {
    val hasHost = LocalPortalHost.current != null
    val defaults = if (LocalAntProviderInstalled.current) null else getDefaultConfig()
    val body: @Composable () -> Unit = if (hasHost) content else ({ PortalHost { content() } })
    val inheritedIcons = defaults?.icons ?: LocalAntIcons.current
    CompositionLocalProvider(
        LocalAntIcons provides (icons?.over(inheritedIcons) ?: inheritedIcons),
        LocalAntProviderInstalled provides true,
        LocalAntTheme provides (theme ?: defaults?.theme ?: LocalAntTheme.current),
        LocalAntLocale provides (locale ?: defaults?.locale ?: LocalAntLocale.current),
        LocalAntHaptics provides (onHaptics ?: LocalAntHaptics.current),
        LocalLayoutDirection provides when (isRTL ?: defaults?.isRTL) {
            null -> LocalLayoutDirection.current
            true -> LayoutDirection.Rtl
            false -> LayoutDirection.Ltr
        },
    ) {
        body()
    }
}

/** RN `DisabledContextProvider`. */
@Composable
fun DisabledProvider(disabled: Boolean?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAntDisabled provides (disabled ?: LocalAntDisabled.current), content = content)
}
