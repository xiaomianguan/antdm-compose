package com.antdm.showcase.demos

import androidx.compose.runtime.staticCompositionLocalOf

/** RN global `alert(message)` — a native platform dialog, provided by the host app. */
val LocalNativeAlert = staticCompositionLocalOf<(String) -> Unit> { { println("alert: $it") } }
