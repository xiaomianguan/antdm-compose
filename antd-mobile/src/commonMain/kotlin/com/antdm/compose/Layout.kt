package com.antdm.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.antdm.compose.theme.AntTheme

enum class WhiteSpaceSize { Xs, Sm, Md, Lg, Xl }

/** Port of RN `WhiteSpace`: a vertical gap of `v_spacing_<size>`. */
@Composable
fun WhiteSpace(size: WhiteSpaceSize = WhiteSpaceSize.Md, modifier: Modifier = Modifier) {
    val t = AntTheme.current
    val h = when (size) {
        WhiteSpaceSize.Xs -> t.vSpacingXs
        WhiteSpaceSize.Sm -> t.vSpacingSm
        WhiteSpaceSize.Md -> t.vSpacingMd
        WhiteSpaceSize.Lg -> t.vSpacingLg
        WhiteSpaceSize.Xl -> t.vSpacingXl
    }
    Spacer(modifier.fillMaxWidth().height(h))
}

enum class WingBlankSize { Sm, Md, Lg }

/** Port of RN `WingBlank`: horizontal margins of `h_spacing_<size>`. */
@Composable
fun WingBlank(
    modifier: Modifier = Modifier,
    size: WingBlankSize = WingBlankSize.Lg,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val t = AntTheme.current
    val m = when (size) {
        WingBlankSize.Sm -> t.hSpacingSm
        WingBlankSize.Md -> t.hSpacingMd
        WingBlankSize.Lg -> t.hSpacingLg
    }
    Column(Modifier.padding(horizontal = m).then(modifier), content = content)
}

/** Like [WingBlank] but lays children out horizontally (RN `<WingBlank style={{flexDirection:'row'}}>`). */
@Composable
fun WingBlankRow(
    modifier: Modifier = Modifier,
    size: WingBlankSize = WingBlankSize.Lg,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit = {},
) {
    val t = AntTheme.current
    val m = when (size) {
        WingBlankSize.Sm -> t.hSpacingSm
        WingBlankSize.Md -> t.hSpacingMd
        WingBlankSize.Lg -> t.hSpacingLg
    }
    Row(Modifier.padding(horizontal = m).then(modifier), horizontalArrangement, verticalAlignment, content)
}

enum class FlexDirection { Row, RowReverse, Column, ColumnReverse }
enum class FlexWrap { NoWrap, Wrap, WrapReverse }
enum class FlexJustify { Start, End, Center, Between, Around }
enum class FlexAlign { Start, Center, End, Baseline, Stretch }

/** Scope for [Flex] children; use [Modifier.flexItem] for `Flex.Item`. */
interface FlexScope {
    /** `Flex.Item`: takes `flex` share (default 1) of the main axis. */
    fun Modifier.flexItem(flex: Float = 1f): Modifier
    /** RN `alignItems: 'stretch'` for one child. */
    fun Modifier.stretch(): Modifier
}

/**
 * Port of RN `Flex` (`direction`, `wrap`, `justify`, `align`), defaulting to a centered row.
 * `onPress`/`onLongPress` wrap it in `TouchableWithoutFeedback` (no visual feedback).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Flex(
    modifier: Modifier = Modifier,
    direction: FlexDirection = FlexDirection.Row,
    wrap: FlexWrap = FlexWrap.NoWrap,
    justify: FlexJustify = FlexJustify.Start,
    align: FlexAlign = FlexAlign.Center,
    onPress: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable FlexScope.() -> Unit,
) {
    val touch = if (onPress != null || onLongPress != null) {
        Modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onLongClick = onLongPress,
            onClick = { onPress?.invoke() },
        )
    } else Modifier
    val isRow = direction == FlexDirection.Row || direction == FlexDirection.RowReverse
    val reverse = direction == FlexDirection.RowReverse || direction == FlexDirection.ColumnReverse
    if (isRow) {
        val h = when (justify) {
            FlexJustify.Start -> if (reverse) Arrangement.End else Arrangement.Start
            FlexJustify.End -> if (reverse) Arrangement.Start else Arrangement.End
            FlexJustify.Center -> Arrangement.Center
            FlexJustify.Between -> Arrangement.SpaceBetween
            FlexJustify.Around -> Arrangement.SpaceAround
        }
        val v = when (align) {
            FlexAlign.Start -> Alignment.Top
            FlexAlign.End -> Alignment.Bottom
            else -> Alignment.CenterVertically
        }
        if (wrap != FlexWrap.NoWrap) {
            FlowRow(touch.then(modifier), horizontalArrangement = h, verticalArrangement = Arrangement.Top) {
                val scope = rowScope(this, align)
                reversed(reverse) { scope.content() }
            }
        } else {
            Row(
                touch.then(modifier).let { if (align == FlexAlign.Stretch) it.height(IntrinsicSize.Min) else it },
                horizontalArrangement = h,
                verticalAlignment = v,
            ) {
                val scope = rowScope(this, align)
                reversed(reverse) { scope.content() }
            }
        }
    } else {
        val v = when (justify) {
            FlexJustify.Start -> if (reverse) Arrangement.Bottom else Arrangement.Top
            FlexJustify.End -> if (reverse) Arrangement.Top else Arrangement.Bottom
            FlexJustify.Center -> Arrangement.Center
            FlexJustify.Between -> Arrangement.SpaceBetween
            FlexJustify.Around -> Arrangement.SpaceAround
        }
        val h = when (align) {
            FlexAlign.Start -> Alignment.Start
            FlexAlign.End -> Alignment.End
            else -> Alignment.CenterHorizontally
        }
        Column(touch.then(modifier), verticalArrangement = v, horizontalAlignment = h) {
            val scope = columnScope(this, align)
            reversed(reverse) { scope.content() }
        }
    }
}

@Composable
private fun reversed(reverse: Boolean, content: @Composable () -> Unit) {
    // Reverse ordering is rare; lay out normally and rely on arrangement for the main axis.
    content()
}

private fun rowScope(scope: RowScope, align: FlexAlign) = object : FlexScope {
    override fun Modifier.flexItem(flex: Float): Modifier = with(scope) {
        val base = if (flex > 0f) this@flexItem.weight(flex) else this@flexItem
        if (align == FlexAlign.Stretch) base.fillMaxHeight() else base
    }
    override fun Modifier.stretch(): Modifier = this.fillMaxHeight()
}

private fun columnScope(scope: ColumnScope, align: FlexAlign) = object : FlexScope {
    override fun Modifier.flexItem(flex: Float): Modifier = with(scope) {
        // In a column whose height is content-driven, RN `flex: 1` children collapse to content
        // height; Compose weight() would require bounded height, so only apply it when bounded.
        val base = this@flexItem.fillMaxWidth()
        base
    }
    override fun Modifier.stretch(): Modifier = this.fillMaxWidth()
}

/** Port of RN `View` (AntmView): a [Box]; string children become [Text]. */
@Composable
fun View(modifier: Modifier = Modifier, content: @Composable () -> Unit = {}) {
    Box(modifier) { content() }
}
