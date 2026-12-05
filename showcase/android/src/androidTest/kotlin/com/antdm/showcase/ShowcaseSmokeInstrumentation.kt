package com.antdm.showcase

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.app.Instrumentation
import android.content.ComponentName
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Runs the showcase's public navigation and Compose semantics on an Android device. */
class ShowcaseSmokeInstrumentation : Instrumentation() {
    private var interactionsOnly = false
    private var catalogOnly = false
    private var dialogOnly = false
    private var pagingOnly = false
    private var catalogOffset = 0
    private var catalogLimit = Int.MAX_VALUE

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        interactionsOnly = arguments?.getString("interactionsOnly") == "true"
        dialogOnly = arguments?.getString("dialogOnly") == "true"
        pagingOnly = arguments?.getString("pagingOnly") == "true"
        catalogOnly = arguments?.getString("catalogOnly") == "true"
        catalogOffset = arguments?.getString("catalogOffset")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        catalogLimit = arguments?.getString("catalogLimit")?.toIntOrNull()?.coerceAtLeast(1) ?: Int.MAX_VALUE
        start()
    }

    override fun onStart() {
        val result = Bundle()
        try {
            uiAutomation.serviceInfo = uiAutomation.serviceInfo.apply {
                flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            }
            if (dialogOnly) {
                verifyDialog()
                result.putString("stream", "\nPassed the Dialog interaction check.\n")
                finish(Activity.RESULT_OK, result)
                return
            }
            if (pagingOnly) {
                verifyOffscreenPagination()
                result.putString("stream", "\nPassed off-screen paging completion.\n")
                finish(Activity.RESULT_OK, result)
                return
            }
            val demos = Demos.all
            val batch = if (catalogOnly) demos.drop(catalogOffset).take(catalogLimit) else demos
            if (!interactionsOnly || catalogOnly) {
                for (demo in batch) {
                    withDemo(demo.title) { awaitText(demo.title) }
                }
            }
            if (catalogOnly) {
                check(batch.isNotEmpty()) { "No entries in this catalog batch" }
                result.putString("stream", "\nOpened ${batch.size} Compose demos starting at offset $catalogOffset.\n")
                finish(Activity.RESULT_OK, result)
                return
            }
            withDemo("Home") {
                clickText("Button")
                awaitText("Block Button")
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitText("Ant Design Mobile")
            }
            withDemo("NavBar") {
                awaitText("NavBar")
                uiAutomation.waitForIdle(400, 4_000)
                val centerX = targetContext.resources.displayMetrics.widthPixels / 2
                val titles = visibleNodes().filter { it.text?.toString() == "标题" }
                check(titles.size >= 5) { "Expected to see the NavBar variants" }
                for (title in titles) {
                    val bounds = Rect().also(title::getBoundsInScreen)
                    check(kotlin.math.abs(bounds.centerX() - centerX) <= 2) {
                        "NavBar title was not centered: $bounds"
                    }
                }
                check(visibleNodes().none { it.text?.toString() == "?" }) { "Missing NavBar icon" }
                awaitText("自定义高度及边框")
                clickText("返回")
                awaitText("点击了返回区域")
            }
            withDemo("Button") {
                awaitText("Block Button")
                val nextPage = visibleNodes().first { node ->
                    node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD }
                }
                check(nextPage.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD))
                awaitText("正在加载")
                clickText("Auto Loading")
                awaitMissing("Auto Loading")
                awaitText("Auto Loading")
            }
            withDemo("List") {
                awaitText("可点击列表")
                awaitText("副标题信息A")
                val toggle = visibleNodes().first { it.isCheckable && it.isChecked }
                check(toggle.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                uiAutomation.waitForIdle(400, 4_000)
                check(visibleNodes().any { it.isCheckable && !it.isChecked })
            }
            withDemo("Badge") {
                awaitText("更新啦")
                awaitText("99+")
                awaitText("新消息!")
                awaitText("自定义颜色和偏移量")
            }
            withDemo("Icon") {
                awaitText("Icon gallery")
                awaitText("Copy Name")
                clickText("Filled")
                awaitText("AntOutline")
                clickText("Copy Name")
                clickText("AntOutline")
                awaitText("Copied successfully")
            }
            withDemo("Segmented") {
                awaitText("Daily")
                awaitText("Transit")
                awaitText("Load more options")
            }
            withDemo("SearchBar") {
                awaitText("取消")
                val field = visibleNodes().first { it.isEditable && it.isFocused }
                val input = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "Ant Design Mobile")
                }
                check(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, input))
                awaitText("Ant Design Mobile")
                val clear = visibleNodes().first { node ->
                    node.actionList.any { it.label?.toString() == "Clear" }
                }
                check(clear.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                awaitMissing("Ant Design Mobile")
            }
            withDemo("Popup") {
                val paragraph = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
                    "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " +
                    "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat."
                clickText("底部弹出")
                awaitText(paragraph)
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitMissing(paragraph)
                clickText("右侧弹出")
                awaitText(paragraph)
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitMissing(paragraph)
                clickText("显示关闭按钮")
                awaitText(paragraph)
                val close = visibleNodes().first { node ->
                    node.actionList.any { it.label?.toString() == "Close popup" }
                }
                check(close.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                awaitMissing(paragraph)
            }
            withDemo("PopupStacking") {
                awaitText("这是弹出层1")
                clickText("展开第二个弹出层")
                awaitText("这是弹出层2")
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitMissing("这是弹出层2")
                awaitText("这是弹出层1")
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitMissing("这是弹出层1")
            }
            withDemo("ProgressBar") {
                awaitText("50%")
                awaitText("已完成 3/6 步")
                fun awaitProgress(value: Float) {
                    val deadline = SystemClock.uptimeMillis() + 5_000
                    while (SystemClock.uptimeMillis() < deadline) {
                        if (android.os.Build.VERSION.SDK_INT >= 34) uiAutomation.clearCache()
                        if (visibleNodes().any { it.rangeInfo?.current == value }) return
                        SystemClock.sleep(50)
                    }
                    error("Progress did not reach $value")
                }
                awaitProgress(20f)
                clickText("进度+10")
                awaitProgress(30f)
                clickText("重置")
                awaitProgress(0f)
            }
            withDemo("Pagination") {
                awaitText("1")
                clickText("下一步")
                awaitText("2")
                clickText("上一步")
                awaitText("1")
            }
            withDemo("Collapse") {
                awaitText("Collapse")
                val accordionBottom = Rect().also(awaitText("手风琴模式")::getBoundsInScreen).bottom
                val belowAccordion: (AccessibilityNodeInfo) -> Boolean = { node ->
                    Rect().also(node::getBoundsInScreen).top >= accordionBottom
                }
                clickText("第一项", belowAccordion)
                awaitText("手风琴模式只能同时展开一个")
                clickText("第一项", belowAccordion)
                awaitMissing("手风琴模式只能同时展开一个")
                clickText("第二项", belowAccordion)
                awaitText("手风琴模式只能同时展开一个")
            }
            withDemo("Modal") {
                clickText("最简单的弹窗")
                awaitText("人在天边月上明")
                clickText("我知道了")
                awaitMissing("人在天边月上明")
                clickText("自定义按钮")
                awaitText("在线阅读")
                clickText("下载文件")
                awaitMissing("在线阅读")
            }
            withDemo("ActionSheet") {
                clickText("取消按钮和额外描述")
                awaitText("请选择你要进行的操作")
                uiAutomation.waitForIdle(400, 4_000)
                clickText("取消")
                awaitMissing("请选择你要进行的操作")
                clickText("禁用和危险的选项")
                awaitText("删除后数据不可恢复")
                check(generateSequence(awaitText("修改")) { it.parent }.any { !it.isEnabled }) {
                    "Expected the edit action to be disabled"
                }
                check(uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                awaitMissing("删除后数据不可恢复")
                clickText("显示")
                clickText("修改")
                awaitText("动作面板关闭")
            }
            withDemo("Drawer") {
                clickText("Open drawer")
                awaitText("Categories - 0")
                clickText("close drawer")
                awaitMissing("Categories - 0")
            }
            withDemo("Picker") {
                clickText("选择")
                awaitText("周一")
                clickText("确定")
                awaitMissing("确定")
                clickText("弹出 Picker")
                awaitText("上午")
                clickText("确定")
                awaitText("你选择了 Mon,am")
                awaitMissing("确定")
            }
            withDemo("DatePicker") {
                clickText("选择")
                awaitText("时间选择")
                clickText("确定")
                awaitMissing("确定")
                clickText("年-月-日-时-分")
                awaitText("确定")
                clickText("取消")
                awaitMissing("确定")
            }
            withDemo("CenterPopup") {
                awaitText("Hello")
                sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
                awaitMissing("Hello")
                clickText("打开")
                awaitText("Hello")
            }
            withDemo("TabBar") {
                tapText("打开路由示例")
                val height = targetContext.resources.displayMetrics.heightPixels
                fun centerY(node: AccessibilityNodeInfo) = Rect().also(node::getBoundsInScreen).centerY()
                awaitText("首页") { centerY(it) in (height * 0.4f).toInt()..(height * 0.6f).toInt() }
                val message = awaitText("消息") { centerY(it) > height * 0.85f }
                var item: AccessibilityNodeInfo? = message
                while (item != null && !item.isClickable) item = item.parent
                check(item?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)
                awaitText("消息") { centerY(it) in (height * 0.4f).toInt()..(height * 0.6f).toInt() }
            }
            withDemo("Tabs") {
                tapText("蔬菜")
                awaitText("西红柿")
            }
            withDemo("SwipeAction") {
                awaitText("SwipeAction")
                val actionLabel = "Show right actions"
                val row = visibleNodes().first { node ->
                    node.actionList.any { it.label?.toString() == actionLabel }
                }
                val bounds = Rect().also(row::getBoundsInScreen)
                swipeLeft(bounds)
                clickText("删除")
                awaitMissing("删除")
            }
            withDemo("ListView") { awaitText("item -> 0") }
            withDemo("Popover") {
                clickText("菜单")
                clickText("点我")
                clickText("乘车码")
                awaitText("选择了 乘车码")
            }
            withDemo("NoticeBar") {
                awaitText("这条通知可以关闭")
                clickText("Close notice")
                awaitMissing("这条通知可以关闭")
            }
            withDemo("Form") {
                clickText("地址") // the address form is now the last tab, after the upstream examples
                clickText("保存")
                awaitText("地址不能为空")
                clickText("重置")
                awaitMissing("地址不能为空")
            }
            val coverage = if (interactionsOnly) "" else "Opened ${demos.size} Compose demos. "
            result.putString("stream", "\n${coverage}Passed showcase interaction checks, including Badge, Icon and stacked/center popups.\n")
            finish(Activity.RESULT_OK, result)
        } catch (failure: Throwable) {
            result.putString("stream", "\n${failure.stackTraceToString()}")
            finish(Activity.RESULT_CANCELED, result)
        }
    }

    private fun verifyDialog() {
        withDemo("Dialog") {
            tapText("最简单的小对话框")
            awaitText("人在天边月上明")
            tapText("我知道了")
            awaitMissing("人在天边月上明")
        }
    }

    private fun tapText(text: String) {
        awaitText(text)
        uiAutomation.waitForIdle(300, 4_000)
        val bounds = Rect().also(awaitText(text)::getBoundsInScreen)
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(
                now, SystemClock.uptimeMillis(), action, bounds.exactCenterX(), bounds.exactCenterY(), 0,
            )
            try {
                sendPointerSync(event)
            } finally {
                event.recycle()
            }
        }
    }

    private fun verifyOffscreenPagination() {
        check(Build.VERSION.SDK_INT >= 30) { "Paging verification requires accessibility state descriptions" }
        withDemo("InfiniteScroll") {
            clickText("虚拟列表")
            awaitText("Novalee Spicer 0")

            fun listWithCount(count: Int): AccessibilityNodeInfo? = visibleNodes().firstOrNull {
                it.isScrollable && it.stateDescription?.toString() == "$count items"
            }
            repeat(3) {
                if (visibleNodes().none { it.contentDescription?.toString() == "Loading more rows" }) {
                    val list = checkNotNull(listWithCount(20)) { "The initial list should contain 20 rows" }
                    check(list.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD))
                    SystemClock.sleep(350)
                }
            }
            awaitText("Loading more rows")
            val inFlight = checkNotNull(listWithCount(20)) { "The request completed before scrolling away" }
            check(inFlight.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD))
            val deadline = SystemClock.uptimeMillis() + 5_000
            var movedAwayBeforeCompletion = false
            while (SystemClock.uptimeMillis() < deadline) {
                val footerVisible = visibleNodes().any { it.contentDescription?.toString() == "Loading more rows" }
                if (!footerVisible && listWithCount(20) != null) movedAwayBeforeCompletion = true
                if (!footerVisible && listWithCount(37) != null) {
                    check(movedAwayBeforeCompletion) { "The footer did not leave the viewport before the load completed" }
                    return@withDemo
                }
                SystemClock.sleep(50)
            }
            error("The expected 17 rows did not arrive while the footer was off-screen")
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

    private fun awaitMissing(text: String) {
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            val nodes = visibleNodes()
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

    private fun clickText(text: String, matches: (AccessibilityNodeInfo) -> Boolean = { true }) {
        var node: AccessibilityNodeInfo? = awaitText(text, matches)
        while (node != null) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            node = node.parent
        }
        error("No clickable node for '$text'")
    }

    private fun awaitText(text: String, matches: (AccessibilityNodeInfo) -> Boolean = { true }): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        var visibleText = emptyList<String>()
        while (SystemClock.uptimeMillis() < deadline) {
            val nodes = visibleNodes()
            nodes.firstOrNull {
                (it.text?.toString() == text || it.contentDescription?.toString() == text) && matches(it)
            }?.let { return it }
            visibleText = nodes.mapNotNull { it.text?.toString() ?: it.contentDescription?.toString() }
            SystemClock.sleep(50)
        }
        error("Timed out waiting for '$text'. Visible text: ${visibleText.take(20)}")
    }

    private fun visibleNodes(): List<AccessibilityNodeInfo> {
        if (Build.VERSION.SDK_INT >= 34) uiAutomation.clearCache()
        val roots = (listOfNotNull(uiAutomation.rootInActiveWindow) + uiAutomation.windows.mapNotNull { it.root })
            .distinctBy { it.windowId }
        return roots.asSequence().flatMap(::descendants).filter {
            it.isVisibleToUser && it.packageName?.toString() == targetContext.packageName
        }.toList()
    }

    private fun descendants(node: AccessibilityNodeInfo): Sequence<AccessibilityNodeInfo> = sequence {
        yield(node)
        for (index in 0 until node.childCount) {
            node.getChild(index)?.let { yieldAll(descendants(it)) }
        }
    }
}
