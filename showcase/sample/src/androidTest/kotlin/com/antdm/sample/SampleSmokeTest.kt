package com.antdm.sample

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.MotionEvent
import android.view.Window
import android.view.accessibility.AccessibilityNodeInfo
import java.util.concurrent.ConcurrentLinkedQueue

class SampleSmokeTest : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val result = Bundle()
        val code = try {
            val activity = startActivitySync(
                Intent(targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            val tabTimes = mutableListOf<Pair<String, Long>>()
            val frames = ConcurrentLinkedQueue<Long>()
            val layoutAndDraw = ConcurrentLinkedQueue<Long>()
            var frameListenerRegistered = false
            val frameListener = Window.OnFrameMetricsAvailableListener { _, metric, _ ->
                if (metric.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0L) {
                    frames.add(metric.getMetric(FrameMetrics.TOTAL_DURATION))
                    layoutAndDraw.add(metric.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION) + metric.getMetric(FrameMetrics.DRAW_DURATION))
                }
            }
            try {
                await("Component playground")
                verifyHomeSearch()
                click("Open a dialog")
                await("最简单的弹窗")
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                await("Component playground")
                verifyPinnedHeader()
                val destinations = listOf(
                    "Icons" to "Find an icon",
                    "Colors" to "Brand",
                    "Typography" to "Type scale",
                    "Settings" to "Catalog",
                    "Home" to null,
                )
                runOnMainSync {
                    activity.window.addOnFrameMetricsAvailableListener(frameListener, Handler(Looper.getMainLooper()))
                }
                frameListenerRegistered = true
                repeat(3) {
                    for ((tab, content) in destinations) {
                        val target = clickable(tab)
                        val started = SystemClock.uptimeMillis()
                        check(target.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                        await(tab, heading = true)
                        if (content != null) await(content)
                        tabTimes.add(tab to (SystemClock.uptimeMillis() - started))
                    }
                }
            } finally {
                runOnMainSync {
                    if (frameListenerRegistered) activity.window.removeOnFrameMetricsAvailableListener(frameListener)
                    activity.finish()
                }
            }
            val sorted = tabTimes.map { it.second }.sorted()
            val byTab = tabTimes.groupBy({ it.first }, { it.second })
            val tabSummary = byTab.entries.joinToString(separator = "\n", postfix = "\n") { (tab, times) ->
                val samples = times.sorted()
                "$tab median ${samples[samples.size / 2]} ms, slowest ${samples.last()} ms."
            }
            val renderTimes = frames.sorted()
            val layoutTimes = layoutAndDraw.sorted()
            val frameSummary = if (renderTimes.isEmpty() || layoutTimes.isEmpty()) "" else
                "Median render frame ${renderTimes[renderTimes.size / 2] / 1_000_000} ms across ${renderTimes.size} frames. " +
                    "Median layout and draw ${layoutTimes[layoutTimes.size / 2] / 1_000_000} ms.\n"
            result.putString(
                "stream",
                "\nOpened all five tabs, returned from the Modal demo, and verified the Home header stays pinned during scrolling.\n" +
                    "Verified focus-only search Cancel, query filtering, and catalog restoration.\n" +
                    "${sorted.size} tab switches to visible content. Median ${sorted[sorted.size / 2]} ms, slowest ${sorted.last()} ms.\n" + tabSummary + frameSummary,
            )
            Activity.RESULT_OK
        } catch (error: Exception) {
            result.putString("stream", "\n${error.stackTraceToString()}\n")
            Activity.RESULT_CANCELED
        }
        finish(code, result)
    }

    private fun verifyHomeSearch() {
        check(visibleNodes().none { it.text?.toString() == "Cancel" }) { "Cancel visible before search focus" }
        val search = checkNotNull(visibleNodes().firstOrNull { it.isEditable })
        val bounds = Rect().also(search::getBoundsInScreen)
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(now, SystemClock.uptimeMillis(), action, bounds.exactCenterX(), bounds.exactCenterY(), 0)
            try {
                sendPointerSync(event)
            } finally {
                event.recycle()
            }
        }
        await("Cancel")
        val editor = checkNotNull(visibleNodes().firstOrNull { it.isEditable && it.isFocused })
        val text = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Segmented")
        }
        check(editor.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, text))
        await("Segmented") { !it.isEditable }
        click("Cancel")
        await("Component playground")
        check(visibleNodes().none { it.text?.toString() == "Cancel" || (it.isEditable && it.isFocused) }) {
            "Search was still focused after cancellation"
        }
    }

    private fun visibleNodes(): List<AccessibilityNodeInfo> =
        uiAutomation.rootInActiveWindow?.let { descendants(it).filter { node -> node.isVisibleToUser }.toList() }.orEmpty()

    private fun verifyPinnedHeader() {
        fun headerBounds(): Rect {
            val centerX = targetContext.resources.displayMetrics.widthPixels / 2
            val deadline = SystemClock.uptimeMillis() + 5_000
            var previous: Rect? = null
            var stableSince = 0L
            while (SystemClock.uptimeMillis() < deadline) {
                if (Build.VERSION.SDK_INT >= 34) uiAutomation.clearCache()
                val heading = visibleNodes().firstOrNull { it.isHeading && it.text?.toString() == "Home" }
                val bounds = heading?.let { Rect().also(it::getBoundsInScreen) }
                val now = SystemClock.uptimeMillis()
                if (bounds != null && kotlin.math.abs(bounds.centerX() - centerX) <= 1) {
                    if (bounds != previous) {
                        previous = bounds
                        stableSince = now
                    } else if (now - stableSince >= 150) {
                        return bounds
                    }
                } else {
                    previous = null
                }
                SystemClock.sleep(30)
            }
            error("Home navigation heading did not settle at the screen center")
        }
        val before = headerBounds()
        val root = checkNotNull(uiAutomation.rootInActiveWindow)
        val scroller = descendants(root).first { node ->
            node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD }
        }
        check(scroller.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD))
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            val currentRoot = uiAutomation.rootInActiveWindow
            if (currentRoot != null && descendants(currentRoot).none {
                    it.isVisibleToUser && it.text?.toString() == "Component playground"
                }
            ) {
                val after = headerBounds()
                check(kotlin.math.abs(after.top - before.top) <= 1 && kotlin.math.abs(after.centerX() - before.centerX()) <= 1) { "Navigation bar moved from $before to $after" }
                return
            }
            SystemClock.sleep(50)
        }
        error("The Home content did not scroll")
    }

    private fun click(text: String) {
        check(clickable(text).performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Click failed for '$text'" }
    }

    private fun clickable(text: String): AccessibilityNodeInfo =
        generateSequence(await(text)) { it.parent }.firstOrNull { it.isClickable }
            ?: error("No clickable node for '$text'")

    private fun await(text: String, heading: Boolean = false, matches: (AccessibilityNodeInfo) -> Boolean = { true }): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            uiAutomation.rootInActiveWindow?.let { root ->
                descendants(root, descendScrollable = !heading).firstOrNull {
                    it.isVisibleToUser && it.text?.toString() == text && (!heading || it.isHeading) && matches(it)
                }?.let { return it }
            }
            SystemClock.sleep(10)
        }
        val visible = uiAutomation.rootInActiveWindow?.let { root ->
            descendants(root).filter { it.isVisibleToUser }.mapNotNull { it.text }.take(24).toList()
        }
        error("Timed out waiting for '$text'. Visible text: $visible")
    }

    private fun descendants(
        node: AccessibilityNodeInfo,
        descendScrollable: Boolean = true,
    ): Sequence<AccessibilityNodeInfo> = sequence {
        yield(node)
        if (descendScrollable || !node.isScrollable) {
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let { yieldAll(descendants(it, descendScrollable)) }
            }
        }
    }
}
