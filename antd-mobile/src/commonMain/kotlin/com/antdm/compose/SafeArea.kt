package com.antdm.compose

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class SafeAreaPosition { Top, Bottom }

/** Reserves the unconsumed inset on the selected screen edge. */
@Composable
fun SafeArea(position: SafeAreaPosition, modifier: Modifier = Modifier) {
    val side = if (position == SafeAreaPosition.Top) WindowInsetsSides.Top else WindowInsetsSides.Bottom
    Spacer(modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(side)))
}
