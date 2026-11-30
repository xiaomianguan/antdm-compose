/* Mirrors rn-kitchen-sink/demoList.js from ant-design-mobile-rn (plus the
 * Accordion / InputItem / TextareaItem demos that the kitchen sink comments out). */
export interface DemoEntry {
  title: string
  description: string
  icon: string
  module: { default: React.ComponentType<any> }
}

export const UIVIEWS: DemoEntry[] = [
  { title: 'Accordion', description: '手风琴', icon: 'https://os.alipayobjects.com/rmsportal/gfWmRfZNzMyVUss.png', module: require('./demos/accordion') },
  { title: 'ActionSheet', description: '动作面板', icon: 'https://zos.alipayobjects.com/rmsportal/cYmaBafYBnAxCqQ.png', module: require('./demos/action-sheet') },
  { title: 'Card', description: '卡片', icon: 'https://os.alipayobjects.com/rmsportal/daARhPjKcxlSuuZ.png', module: require('./demos/card') },
  { title: 'Collapse', description: '折叠面板', icon: 'https://os.alipayobjects.com/rmsportal/gfWmRfZNzMyVUss.png', module: require('./demos/collapse') },
  { title: 'Drawer', description: '抽屉', icon: 'https://os.alipayobjects.com/rmsportal/oSokuHUVgeoTLJl.png', module: require('./demos/drawer') },
  { title: 'Icon', description: '图标', icon: 'https://os.alipayobjects.com/rmsportal/yhnfleZZoezOjtU.png', module: require('./demos/icon') },
  { title: 'List', description: '列表', icon: 'https://os.alipayobjects.com/rmsportal/tiapjpdKPQGHhnC.png', module: require('./demos/list') },
  { title: 'ListView', description: '列表', icon: 'https://os.alipayobjects.com/rmsportal/tiapjpdKPQGHhnC.png', module: require('./demos/list-view') },
  { title: 'Modal', description: '对话框', icon: 'https://os.alipayobjects.com/rmsportal/HzRRcuwtqUCCOBg.png', module: require('./demos/modal') },
  { title: 'Portal', description: 'portal', icon: 'https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png', module: require('./demos/portal') },
  { title: 'Popover', description: '气泡', icon: 'https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png', module: require('./demos/popover') },
  { title: 'Result', description: '结果页', icon: 'https://os.alipayobjects.com/rmsportal/nREwETegxvDndJZ.png', module: require('./demos/result') },
  { title: 'Toast', description: '轻提示', icon: 'https://os.alipayobjects.com/rmsportal/nREwETegxvDndJZ.png', module: require('./demos/toast') },
  { title: 'Tooltip', description: '气泡', icon: 'https://os.alipayobjects.com/rmsportal/iIOLFHTKUCxBgUV.png', module: require('./demos/tooltip') },
]

export const UICONTROLS: DemoEntry[] = [
  { title: 'ActivityIndicator', description: '活动指示器', icon: 'https://zos.alipayobjects.com/rmsportal/yVtRfZGoDxXObTK.png', module: require('./demos/activity-indicator') },
  { title: 'Badge', description: '徽标数', icon: 'https://os.alipayobjects.com/rmsportal/UwUpBYPYnlwVicM.png', module: require('./demos/badge') },
  { title: 'Button', description: '按钮', icon: 'https://os.alipayobjects.com/rmsportal/ZRDUYEzfOzKWdzE.png', module: require('./demos/button') },
  { title: 'Carousel', description: '走马灯', icon: 'https://os.alipayobjects.com/rmsportal/FbIGJuDaiQoKNvj.png', module: require('./demos/carousel') },
  { title: 'Checkbox', description: '复选框', icon: 'https://os.alipayobjects.com/rmsportal/MJszdVSBKhtGmIP.png', module: require('./demos/checkbox') },
  { title: 'DatePicker', description: '日期选择', icon: 'https://os.alipayobjects.com/rmsportal/IQtMSWmYwLEuqln.png', module: require('./demos/date-picker') },
  { title: 'DatePickerView', description: '日期选择视图', icon: 'https://os.alipayobjects.com/rmsportal/IQtMSWmYwLEuqln.png', module: require('./demos/date-picker-view') },
  { title: 'Form', description: '表单', icon: 'https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png', module: require('./demos/form') },
  { title: 'Input', description: '文本输入', icon: 'https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png', module: require('./demos/input') },
  { title: 'InputItem', description: '文本输入(旧)', icon: 'https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png', module: require('./demos/input-item') },
  { title: 'Picker', description: '选择器', icon: 'https://os.alipayobjects.com/rmsportal/STBLvEutBwPySbL.png', module: require('./demos/picker') },
  { title: 'PickerView', description: '选择器视图', icon: 'https://os.alipayobjects.com/rmsportal/STBLvEutBwPySbL.png', module: require('./demos/picker-view') },
  { title: 'Progress', description: '进度条', icon: 'https://os.alipayobjects.com/rmsportal/ihijukOXDlqXvPS.png', module: require('./demos/progress') },
  { title: 'Pagination', description: '分页器', icon: 'https://zos.alipayobjects.com/rmsportal/fOQwMYUYaRRKYtd.png', module: require('./demos/pagination') },
  { title: 'Radio', description: '单选框', icon: 'https://os.alipayobjects.com/rmsportal/dWPGltvdjaanrRd.png', module: require('./demos/radio') },
  { title: 'Rate', description: '评分', icon: 'https://luokun.oss-cn-hangzhou.aliyuncs.com/github/rate_icon_transparent_final.png', module: require('./demos/rate') },
  { title: 'Skeleton', description: '骨架屏', icon: 'https://luokun.oss-cn-hangzhou.aliyuncs.com/github/skeleton_icon.png', module: require('./demos/skeleton') },
  { title: 'Slider', description: '滑动输入条', icon: 'https://os.alipayobjects.com/rmsportal/mCyccAjoVLFVhSH.png', module: require('./demos/slider') },
  { title: 'Stepper', description: '步进器', icon: 'https://os.alipayobjects.com/rmsportal/eYnIAokGATNUxlD.png', module: require('./demos/stepper') },
  { title: 'Steps', description: '步骤条', icon: 'https://os.alipayobjects.com/rmsportal/nvQVDIUiTmXcJtO.png', module: require('./demos/steps') },
  { title: 'Switch', description: '滑动开关', icon: 'https://os.alipayobjects.com/rmsportal/ITFdMlELFchsTmz.png', module: require('./demos/switch') },
  { title: 'SwipeAction', description: '手势滑动操作', icon: 'https://os.alipayobjects.com/rmsportal/nlDYwTsLwJdnaKc.png', module: require('./demos/swipe-action') },
  { title: 'Tabs', description: '标签页', icon: 'https://os.alipayobjects.com/rmsportal/stWeDgdtEIKoiTU.png', module: require('./demos/tabs') },
  { title: 'Tag', description: '标签', icon: 'https://os.alipayobjects.com/rmsportal/gfstSzAhvXqKyEg.png', module: require('./demos/tag') },
  { title: 'TextareaItem', description: '多行输入(旧)', icon: 'https://os.alipayobjects.com/rmsportal/SdSqpihcSBoBrFO.png', module: require('./demos/textarea-item') },
]

export const OTHERS: DemoEntry[] = [
  { title: 'Flex', description: '布局', icon: 'https://os.alipayobjects.com/rmsportal/zFqYaBWIPpYYORq.png', module: require('./demos/flex') },
  { title: 'GridList', description: '网格列表', icon: 'https://os.alipayobjects.com/rmsportal/UBGcnLKfVQIXgUb.png', module: require('./demos/grid') },
  { title: 'Provider', description: '国际化和主题配置', icon: 'https://os.alipayobjects.com/rmsportal/HzRRcuwtqUCCOBg.png', module: require('./demos/provider') },
  { title: 'View', description: '更安全的基础组件', icon: 'https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png', module: require('./demos/view') },
  { title: 'Divider', description: '分割线', icon: 'https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png', module: require('./demos/divider') },
  { title: 'WhiteSpace', description: '上下留白', icon: 'https://os.alipayobjects.com/rmsportal/NfomhEsOdhFxEws.png', module: require('./demos/white-space') },
  { title: 'WingBlank', description: '两翼留白', icon: 'https://os.alipayobjects.com/rmsportal/DUkfOYZVcLctGot.png', module: require('./demos/wing-blank') },
]

export const UIBARS: DemoEntry[] = [
  { title: 'NoticeBar', description: '通告栏', icon: 'https://os.alipayobjects.com/rmsportal/EFpWULKNsectBDK.png', module: require('./demos/notice-bar') },
  { title: 'SearchBar', description: '搜索栏', icon: 'https://os.alipayobjects.com/rmsportal/QnAmpSwlfPzjpSL.png', module: require('./demos/search-bar') },
  { title: 'TabBar', description: '标签栏', icon: 'https://zos.alipayobjects.com/rmsportal/OZInMeAaDCHtaJU.png', module: require('./demos/tab-bar') },
]
