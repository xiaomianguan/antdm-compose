package com.antdm.showcase

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.app.Instrumentation
import android.content.ComponentName
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Runs the showcase's public navigation and Compose semantics on an Android device. */
class ShowcaseSmokeInstrumentation : Instrumentation() {
    private var testReactNative = false
    private var interactionsOnly = false

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        testReactNative = arguments?.getString("reactNative") == "true"
        interactionsOnly = arguments?.getString("interactionsOnly") == "true"
        start()
    }

    override fun onStart() {
        val result = Bundle()
        try {
            uiAutomation.serviceInfo = uiAutomation.serviceInfo.apply {
                flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            }
            val demos = Demos.all
            check(demos.all { it.content != null }) {
                "Missing demos: ${demos.filter { it.content == null }.joinToString { it.title }}"
            }
            if (!interactionsOnly) {
                for (demo in demos) {
                    withDemo(demo.title) { awaitText(demo.title) }
                }
            }
            withDemo("Home") {
                clickText("Accordion 手风琴")
                awaitText("Title 1")
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitText("Accordion 手风琴")
            }
            withDemo("Pagination") {
                awaitText("1")
                clickText("下一步")
                awaitText("2")
                clickText("上一步")
                awaitText("1")
            }
            withDemo("Collapse") {
                clickText("第一项")
                awaitText("手风琴模式只能同时展开一个")
                clickText("第一项")
                awaitMissing("手风琴模式只能同时展开一个")
                clickText("第二项")
                awaitText("手风琴模式只能同时展开一个")
            }
            withDemo("Modal") {
                clickText("showModal")
                awaitText("Title")
                clickText("close modal")
                awaitMissing("close modal")
                uiAutomation.waitForIdle(450, 4_000)
                clickText("Modal.alert")
                awaitText("OK")
                clickText("OK")
                awaitMissing("OK")
            }
            withDemo("ActionSheet") {
                clickText("showActionSheet")
                clickText("Operation2")
                awaitText("clicked button: Operation2")
            }
            withDemo("Drawer") {
                clickText("Open drawer")
                awaitText("Categories - 0")
                clickText("close drawer")
                awaitMissing("Categories - 0")
            }
            withDemo("Picker") {
                clickText("省市选择")
                awaitText("安徽省")
                clickText("确定")
                awaitMissing("确定")
            }
            withDemo("DatePicker") {
                clickText("Select Date")
                clickText("确定")
                awaitMissing("确定")
            }
            withDemo("TabBar") {
                awaitText("Koubei Tab")
                clickText("Friend")
                awaitText("Friend Tab")
            }
            withDemo("Tabs") {
                clickText("Second Tab")
                awaitText("Content of Second Tab")
            }
            withDemo("SwipeAction") {
                awaitText("SwipeAction")
                val actionLabel = "Show right actions"
                val row = visibleNodes(targetContext.packageName).first { node ->
                    node.actionList.any { it.label?.toString() == actionLabel }
                }
                val bounds = Rect().also(row::getBoundsInScreen)
                swipeLeft(bounds)
                clickText("Delete")
                awaitMissing("Delete")
            }
            withDemo("ListView") { awaitText("item -> 0") }
            withDemo("Popover") {
                clickText("菜单")
                clickText("option 2")
                awaitText("选择了：option 2")
            }
            withDemo("NoticeBar") {
                awaitText("这条通知可以关闭")
                clickText("×")
                awaitMissing("这条通知可以关闭")
            }
            withDemo("Form") {
                clickText("保存")
                awaitText("地址不能为空")
                clickText("重置")
                awaitMissing("地址不能为空")
            }
            val reference = if (testReactNative) {
                checkReactNative()
                " React Native Pagination accepted input."
            } else ""
            val coverage = if (interactionsOnly) "" else "Opened ${demos.size} Compose demos. "
            result.putString("stream", "\n${coverage}Passed 15 targeted behavior checks.$reference\n")
            finish(Activity.RESULT_OK, result)
        } catch (failure: Throwable) {
            result.putString("stream", "\n${failure.stackTraceToString()}")
            finish(Activity.RESULT_CANCELED, result)
        }
    }

    private fun swipeLeft(bounds: Rect) {
        val startX = bounds.left + bounds.width() * 0.86f
        val endX = bounds.left + bounds.width() * 0.14f
        val y = bounds.exactCenterY()
        val started = SystemClock.uptimeMillis()
        fun send(action: Int, x: Float) {
            val event = MotionEvent.obtain(started, SystemClock.uptimeMillis(), action, x, y, 0)
            try {
                sendPointerSync(event)
            } finally {
                event.recycle()
            }
        }
        send(MotionEvent.ACTION_DOWN, startX)
        try {
            for (step in 1..12) {
                SystemClock.sleep(16)
                send(MotionEvent.ACTION_MOVE, startX + (endX - startX) * step / 12)
            }
        } finally {
            send(MotionEvent.ACTION_UP, endX)
        }
    }

    private fun checkReactNative() {
        withDemo("Pagination") {
            awaitText("Pagination")
            val target = "com.antdm.showcase.rn"
            targetContext.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("antdshowcase://Pagination"))
                    .setClassName(target, "$target.MainActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            awaitText("Pagination", expectedPackage = target)
            clickText("下一步", expectedPackage = target)
            awaitText("2", expectedPackage = target)
        }
    }

    private fun awaitMissing(text: String) {
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            val nodes = visibleNodes(targetContext.packageName)
            if (nodes.isNotEmpty() && nodes.none { it.text?.toString() == text }) return
            SystemClock.sleep(50)
        }
        error("Still visible: '$text'")
    }

    private fun withDemo(title: String, assertions: () -> Unit) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("antdshowcase://$title"))
            .setComponent(ComponentName(targetContext, MainActivity::class.java))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = startActivitySync(intent)
        try {
            assertions()
        } finally {
            runOnMainSync { activity.finish() }
            waitForIdleSync()
        }
    }

    private fun clickText(text: String, expectedPackage: String = targetContext.packageName) {
        var node: AccessibilityNodeInfo? = awaitText(text, expectedPackage)
        while (node != null) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            node = node.parent
        }
        error("No clickable node for '$text'")
    }

    private fun awaitText(text: String, expectedPackage: String = targetContext.packageName): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        var visibleText = emptyList<String>()
        while (SystemClock.uptimeMillis() < deadline) {
            val nodes = visibleNodes(expectedPackage)
            nodes.firstOrNull { it.text?.toString() == text || it.contentDescription?.toString() == text }?.let { return it }
            visibleText = nodes.mapNotNull { it.text?.toString() ?: it.contentDescription?.toString() }
            SystemClock.sleep(50)
        }
        error("Timed out waiting for '$text'. Visible text: ${visibleText.take(20)}")
    }

    private fun visibleNodes(expectedPackage: String): List<AccessibilityNodeInfo> {
        val roots = listOfNotNull(uiAutomation.rootInActiveWindow) + uiAutomation.windows.mapNotNull { it.root }
        return roots.asSequence().flatMap(::descendants).filter {
            it.isVisibleToUser && it.packageName?.toString() == expectedPackage
        }.toList()
    }

    private fun descendants(node: AccessibilityNodeInfo): Sequence<AccessibilityNodeInfo> = sequence {
        yield(node)
        for (index in 0 until node.childCount) {
            node.getChild(index)?.let { yieldAll(descendants(it)) }
        }
    }
}
