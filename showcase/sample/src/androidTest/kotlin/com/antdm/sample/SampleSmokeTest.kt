package com.antdm.sample

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.FrameMetrics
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
            val tabTimes = mutableListOf<Long>()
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
                click("Open a dialog")
                await("showModal")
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
                        val started = SystemClock.uptimeMillis()
                        click(tab)
                        await(tab, heading = true)
                        if (content != null) await(content)
                        tabTimes.add(SystemClock.uptimeMillis() - started)
                    }
                }
            } finally {
                runOnMainSync {
                    if (frameListenerRegistered) activity.window.removeOnFrameMetricsAvailableListener(frameListener)
                    activity.finish()
                }
            }
            val sorted = tabTimes.sorted()
            val renderTimes = frames.sorted()
            val layoutTimes = layoutAndDraw.sorted()
            val frameSummary = if (renderTimes.isEmpty() || layoutTimes.isEmpty()) "" else
                "Median render frame ${renderTimes[renderTimes.size / 2] / 1_000_000} ms across ${renderTimes.size} frames. " +
                    "Median layout and draw ${layoutTimes[layoutTimes.size / 2] / 1_000_000} ms.\n"
            result.putString(
                "stream",
                "\nOpened all five tabs, returned from the Modal demo, and verified the Home header stays pinned during scrolling.\n" +
                    "${sorted.size} tab switches to visible content. Median ${sorted[sorted.size / 2]} ms, slowest ${sorted.last()} ms.\n" + frameSummary,
            )
            Activity.RESULT_OK
        } catch (error: Exception) {
            result.putString("stream", "\n${error.stackTraceToString()}\n")
            Activity.RESULT_CANCELED
        }
        finish(code, result)
    }

    private fun verifyPinnedHeader() {
        uiAutomation.waitForIdle(350, 4_000)
        val before = Rect().also(await("Home", heading = true)::getBoundsInScreen)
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
                uiAutomation.waitForIdle(350, 4_000)
                val after = Rect().also(await("Home", heading = true)::getBoundsInScreen)
                check(kotlin.math.abs(after.top - before.top) <= 1 && kotlin.math.abs(after.centerX() - before.centerX()) <= 1) { "Navigation bar moved from $before to $after" }
                return
            }
            SystemClock.sleep(50)
        }
        error("The Home content did not scroll")
    }

    private fun click(text: String) {
        var node: AccessibilityNodeInfo? = await(text)
        while (node != null) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            node = node.parent
        }
        error("No clickable node for '$text'")
    }

    private fun await(text: String, heading: Boolean = false): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            uiAutomation.rootInActiveWindow?.let { root ->
                descendants(root).firstOrNull {
                    it.isVisibleToUser && it.text?.toString() == text && (!heading || it.isHeading)
                }?.let { return it }
            }
            SystemClock.sleep(10)
        }
        val visible = uiAutomation.rootInActiveWindow?.let { root ->
            descendants(root).filter { it.isVisibleToUser }.mapNotNull { it.text }.take(24).toList()
        }
        error("Timed out waiting for '$text'. Visible text: $visible")
    }

    private fun descendants(node: AccessibilityNodeInfo): Sequence<AccessibilityNodeInfo> = sequence {
        yield(node)
        for (index in 0 until node.childCount) {
            node.getChild(index)?.let { yieldAll(descendants(it)) }
        }
    }
}
