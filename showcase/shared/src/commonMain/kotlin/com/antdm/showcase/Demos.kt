package com.antdm.showcase

import androidx.compose.runtime.Composable
import com.antdm.showcase.demos.*

class Demo(val title: String, val description: String, val icon: String, val content: (@Composable () -> Unit)?)

/** Same order/titles/icons as the RN showcase's demoList.ts (from rn-kitchen-sink). */
object Demos {
    val uiViews = listOf(
        Demo("Accordion", "手风琴", "https://os.alipayobjects.com/rmsportal/gfWmRfZNzMyVUss.png", demo("Accordion")),
        Demo("ActionSheet", "动作面板", "https://zos.alipayobjects.com/rmsportal/cYmaBafYBnAxCqQ.png", demo("ActionSheet")),
        Demo("Card", "卡片", "https://os.alipayobjects.com/rmsportal/daARhPjKcxlSuuZ.png", demo("Card")),
        Demo("Collapse", "折叠面板", "https://os.alipayobjects.com/rmsportal/gfWmRfZNzMyVUss.png", demo("Collapse")),
        Demo("Drawer", "抽屉", "https://os.alipayobjects.com/rmsportal/oSokuHUVgeoTLJl.png", demo("Drawer")),
        Demo("Icon", "图标", "https://os.alipayobjects.com/rmsportal/yhnfleZZoezOjtU.png", demo("Icon")),
        Demo("List", "列表", "https://os.alipayobjects.com/rmsportal/tiapjpdKPQGHhnC.png", demo("List")),
        Demo("ListView", "列表", "https://os.alipayobjects.com/rmsportal/tiapjpdKPQGHhnC.png", demo("ListView")),
        Demo("Modal", "对话框", "https://os.alipayobjects.com/rmsportal/HzRRcuwtqUCCOBg.png", demo("Modal")),
        Demo("Portal", "portal", "https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png", demo("Portal")),
        Demo("Popover", "气泡", "https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png", demo("Popover")),
        Demo("Result", "结果页", "https://os.alipayobjects.com/rmsportal/nREwETegxvDndJZ.png", demo("Result")),
        Demo("Toast", "轻提示", "https://os.alipayobjects.com/rmsportal/nREwETegxvDndJZ.png", demo("Toast")),
        Demo("Tooltip", "气泡", "https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png", demo("Tooltip")),
    )
    val uiControls = listOf(
        Demo("ActivityIndicator", "活动指示器", "https://zos.alipayobjects.com/rmsportal/yVtRfZGoDxXObTK.png", demo("ActivityIndicator")),
        Demo("Badge", "徽标数", "https://os.alipayobjects.com/rmsportal/UwUpBYPYnlwVicM.png", demo("Badge")),
        Demo("Button", "按钮", "https://os.alipayobjects.com/rmsportal/ZRDUYEzfOzKWdzE.png", demo("Button")),
        Demo("Carousel", "走马灯", "https://os.alipayobjects.com/rmsportal/FbIGJuDaiQoKNvj.png", demo("Carousel")),
        Demo("Checkbox", "复选框", "https://os.alipayobjects.com/rmsportal/MJszdVSBKhtGmIP.png", demo("Checkbox")),
        Demo("DatePicker", "日期选择", "https://os.alipayobjects.com/rmsportal/IQtMSWmYwLEuqln.png", demo("DatePicker")),
        Demo("DatePickerView", "日期选择视图", "https://os.alipayobjects.com/rmsportal/IQtMSWmYwLEuqln.png", demo("DatePickerView")),
        Demo("Form", "表单", "https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png", demo("Form")),
        Demo("Input", "文本输入", "https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png", demo("Input")),
        Demo("InputItem", "文本输入(旧)", "https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png", demo("InputItem")),
        Demo("Picker", "选择器", "https://os.alipayobjects.com/rmsportal/STBLvEutBwPySbL.png", demo("Picker")),
        Demo("PickerView", "选择器视图", "https://os.alipayobjects.com/rmsportal/STBLvEutBwPySbL.png", demo("PickerView")),
        Demo("Progress", "进度条", "https://os.alipayobjects.com/rmsportal/ihijukOXDlqXvPS.png", demo("Progress")),
        Demo("Pagination", "分页器", "https://zos.alipayobjects.com/rmsportal/fOQwMYUYaRRKYtd.png", demo("Pagination")),
        Demo("Radio", "单选框", "https://os.alipayobjects.com/rmsportal/dWPGltvdjaanrRd.png", demo("Radio")),
        Demo("Rate", "评分", "https://luokun.oss-cn-hangzhou.aliyuncs.com/github/rate_icon_transparent_final.png", demo("Rate")),
        Demo("Skeleton", "骨架屏", "https://luokun.oss-cn-hangzhou.aliyuncs.com/github/skeleton_icon.png", demo("Skeleton")),
        Demo("Slider", "滑动输入条", "https://os.alipayobjects.com/rmsportal/mCyccAjoVLFVhSH.png", demo("Slider")),
        Demo("Stepper", "步进器", "https://os.alipayobjects.com/rmsportal/eYnIAokGATNUxlD.png", demo("Stepper")),
        Demo("Steps", "步骤条", "https://os.alipayobjects.com/rmsportal/nvQVDIUiTmXcJtO.png", demo("Steps")),
        Demo("Switch", "滑动开关", "https://os.alipayobjects.com/rmsportal/ITFdMlELFchsTmz.png", demo("Switch")),
        Demo("SwipeAction", "手势滑动操作", "https://os.alipayobjects.com/rmsportal/nlDYwTsLwJdnaKc.png", demo("SwipeAction")),
        Demo("Tabs", "标签页", "https://os.alipayobjects.com/rmsportal/stWeDgdtEIKoiTU.png", demo("Tabs")),
        Demo("Tag", "标签", "https://os.alipayobjects.com/rmsportal/gfstSzAhvXqKyEg.png", demo("Tag")),
        Demo("TextareaItem", "多行输入(旧)", "https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png", demo("TextareaItem")),
    )
    val others = listOf(
        Demo("Flex", "布局", "https://os.alipayobjects.com/rmsportal/zFqYaBWIPpYYORq.png", demo("Flex")),
        Demo("GridList", "网格列表", "https://os.alipayobjects.com/rmsportal/UBGcnLKfVQIXgUb.png", demo("GridList")),
        Demo("Provider", "国际化和主题配置", "https://os.alipayobjects.com/rmsportal/HzRRcuwtqUCCOBg.png", demo("Provider")),
        Demo("View", "更安全的基础组件", "https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png", demo("View")),
        Demo("Divider", "分割线", "https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png", demo("Divider")),
        Demo("WhiteSpace", "上下留白", "https://os.alipayobjects.com/rmsportal/NfomhEsOdhFxEws.png", demo("WhiteSpace")),
        Demo("WingBlank", "两翼留白", "https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png", demo("WingBlank")),
    )
    val uiBars = listOf(
        Demo("NoticeBar", "通告栏", "https://os.alipayobjects.com/rmsportal/EFpWULKNsectBDK.png", demo("NoticeBar")),
        Demo("SearchBar", "搜索栏", "https://os.alipayobjects.com/rmsportal/QnAmpSwlfPzjpSL.png", demo("SearchBar")),
        Demo("TabBar", "标签栏", "https://zos.alipayobjects.com/rmsportal/OZInMeAaDCHtaJU.png", demo("TabBar")),
    )
    val all get() = uiViews + uiControls + others + uiBars
}
