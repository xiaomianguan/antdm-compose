package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.LocalAntLocale
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.theme.LocalAntTheme

/** Components that may request haptic feedback, as in RN's `HapticsContext`. */
enum class HapticsComponent { Picker, Stepper, Slider, Switch }

val LocalAntHaptics = staticCompositionLocalOf<((HapticsComponent) -> Unit)?> { null }

/** RN `DisabledContext`: disables every form control beneath it. */
val LocalAntDisabled = compositionLocalOf { false }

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
    content: @Composable () -> Unit,
) {
    val hasHost = LocalPortalHost.current != null
    val body: @Composable () -> Unit = if (hasHost) content else ({ PortalHost { content() } })
    CompositionLocalProvider(
        LocalAntTheme provides (theme ?: LocalAntTheme.current),
        LocalAntLocale provides (locale ?: LocalAntLocale.current),
        LocalAntHaptics provides (onHaptics ?: LocalAntHaptics.current),
        LocalLayoutDirection provides when (isRTL) {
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
