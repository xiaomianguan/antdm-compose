package com.antdm.compose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

@Composable
private fun RotatingCollapseArrow(active: Boolean, content: @Composable () -> Unit) {
    val angle by animateFloatAsState(
        if (active) -180f else 0f,
        tween(300, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)),
        label = "Collapse arrow",
    )
    Box(Modifier.rotate(angle)) { content() }
}

data class CollapsePanel(
    val key: String,
    val title: @Composable () -> Unit,
    val disabled: Boolean = false,
    val forceRender: Boolean = false,
    val destroyOnClose: Boolean = false,
    val arrow: (@Composable (Boolean) -> Unit)? = null,
    val onPress: () -> Unit = {},
    val staticArrow: (@Composable () -> Unit)? = null,
    val content: @Composable () -> Unit,
)

/** Expandable list panels with controlled or initially selected keys. */
@Composable
fun Collapse(
    panels: kotlin.collections.List<CollapsePanel>,
    modifier: Modifier = Modifier,
    activeKeys: Set<String>? = null,
    defaultActiveKeys: Set<String> = emptySet(),
    accordion: Boolean = false,
    arrow: (@Composable (Boolean) -> Unit)? = LocalAntIcons.current.collapseArrow ?: { active ->
        RotatingCollapseArrow(active) {
            Icon(MobileIcon.DownOutline, size = 19.sp, color = AntTheme.current.colorIconBase)
        }
    },
    onChange: (Set<String>) -> Unit = {},
) {
    var selected by remember { mutableStateOf(defaultActiveKeys) }
    val requested = activeKeys ?: selected
    val active = if (accordion) requested.take(1).toSet() else requested
    List(modifier = modifier) {
        panels.forEach { panel ->
            key(panel.key) {
                val expanded = panel.key in active
                ListItem(
                    modifier = Modifier.semantics {
                        stateDescription = if (expanded) "Expanded" else "Collapsed"
                    },
                    disabled = panel.disabled || LocalAntDisabled.current,
                    onPress = {
                        val next = when {
                            expanded -> active - panel.key
                            accordion -> setOf(panel.key)
                            else -> active + panel.key
                        }
                        if (activeKeys == null) selected = next
                        onChange(next)
                        panel.onPress()
                    },
                    arrow = null,
                    arrowIcon = when {
                        panel.arrow != null -> { { panel.arrow(expanded) } }
                        panel.staticArrow != null -> { { RotatingCollapseArrow(expanded, panel.staticArrow) } }
                        else -> arrow?.let { render -> { render(expanded) } }
                    },
                    content = panel.title,
                )
                ExpandableBody(expanded, panel.forceRender, panel.destroyOnClose) {
                    ListItem(wrap = true) {
                        CompositionLocalProvider(
                            LocalAntTextStyle provides TextStyle(color = AntTheme.current.colorTextCaption, fontSize = AntTheme.current.fontSizeBase, lineHeight = 19.5.sp),
                            content = panel.content,
                        )
                    }
                }
            }
        }
    }
}

data class AccordionPanel(
    val header: @Composable () -> Unit,
    val content: @Composable () -> Unit,
)

/** Legacy Accordion, using zero-based section indices. */
@Composable
fun Accordion(
    panels: kotlin.collections.List<AccordionPanel>,
    modifier: Modifier = Modifier,
    activeSections: Set<Int> = emptySet(),
    expandMultiple: Boolean = false,
    onChange: (Set<Int>) -> Unit = {},
) = Accordion(panels, modifier, activeSections, expandMultiple, animationDurationMillis = 0, onChange = onChange)

/** Legacy Accordion with an optional-duration height transition. */
@Composable
fun Accordion(
    panels: kotlin.collections.List<AccordionPanel>,
    modifier: Modifier = Modifier,
    activeSections: Set<Int> = emptySet(),
    expandMultiple: Boolean = false,
    animationDurationMillis: Int,
    onChange: (Set<Int>) -> Unit = {},
) {
    val theme = AntTheme.current
    val line = hairlineWidth()
    Column(modifier.fillMaxWidth().sideBorders(theme.borderColorBase, top = line)) {
        panels.forEachIndexed { index, panel ->
            key(index) {
                val expanded = index in activeSections
                val press = rememberPressState()
                Row(
                    Modifier.fillMaxWidth()
                        .rnPressable(press, onPress = {
                            onChange(
                                when {
                                    expanded -> activeSections - index
                                    expandMultiple -> activeSections + index
                                    else -> setOf(index)
                                },
                            )
                        })
                        .sideBorders(theme.borderColorBase, bottom = line)
                        .heightIn(min = theme.listItemHeight)
                        .padding(start = theme.hSpacingLg, end = theme.hSpacingLg * 2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        CompositionLocalProvider(
                            LocalAntTextStyle provides TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeHeading),
                            content = panel.header,
                        )
                    }
                    Icon(if (expanded) MobileIcon.UpOutline else MobileIcon.DownOutline, size = 19.sp, color = theme.colorIconBase)
                }
                if (animationDurationMillis > 0) {
                    ExpandableBody(expanded, forceRender = false, destroyOnClose = true, duration = animationDurationMillis, content = panel.content)
                } else if (expanded) {
                    panel.content()
                }
            }
        }
    }
}

@Composable
private fun ExpandableBody(
    expanded: Boolean,
    forceRender: Boolean,
    destroyOnClose: Boolean,
    duration: Int? = null,
    content: @Composable () -> Unit,
) {
    var opened by remember { mutableStateOf(expanded) }
    SideEffect { if (expanded) opened = true }
    val progress by animateFloatAsState(
        if (expanded) 1f else 0f,
        if (duration != null) tween(duration) else spring(dampingRatio = 0.8838835f, stiffness = 200f, visibilityThreshold = 0.0001f),
    )
    if (forceRender || expanded || opened && (!destroyOnClose || progress > 0f)) {
        val semantics = if (expanded) Modifier else Modifier.clearAndSetSemantics { hideFromAccessibility() }
        Layout(
            content = { Box { content() } },
            modifier = semantics.fillMaxWidth().clipToBounds(),
        ) { measurables, constraints ->
            val child = measurables.single().measure(constraints.copy(minHeight = 0))
            val height = constraints.constrainHeight((child.height * progress.coerceIn(0f, 1f)).roundToInt())
            layout(child.width, height) {
                if (height > 0) child.placeRelative(0, 0)
            }
        }
    }
}
