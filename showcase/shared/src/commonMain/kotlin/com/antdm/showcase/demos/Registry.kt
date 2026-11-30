package com.antdm.showcase.demos

import androidx.compose.runtime.Composable

/** Demo screens, keyed by the RN kitchen-sink title. Each mirrors `components/<name>/demo/basic.tsx`. */
internal val registry: Map<String, @Composable () -> Unit> = mapOf(
    "Button" to { ButtonDemo() },
    "List" to { ListDemo() },
    "WhiteSpace" to { WhiteSpaceDemo() },
    "WingBlank" to { WingBlankDemo() },
    "ActivityIndicator" to { ActivityIndicatorDemo() },
)

fun demo(title: String): (@Composable () -> Unit)? = registry[title]
