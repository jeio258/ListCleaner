# 同类开源项目对比分析

> 调研时间：2026-12-15
> 方法：`git clone --depth 1` 到 `/tmp/comparison/` 只读分析（未修改任何源码）
> 结论仅针对「可吸收到 List Cleaner 的功能/交互」，不构成本项目代码改动

## 一、调研范围与抓取结果

| 项目 | 仓库 | 抓取结果 | HEAD | 最近提交 |
|---|---|---|---|---|
| ShaRemove | `thejaustin/sharemove` | 克隆成功（首次 TLS 失败，重试成功） | `260f7be` | 2026-07-17 |
| openwithmanager | `Not-care/openwithmanager` | 克隆成功（重试 1 次） | `c81e92c` | 2026-08-08 |
| CleanShare | `hxreborn/cleanshare` | 克隆成功 | `5c16f7d` | 2026-12-06 |
| LuckyTool | `luckyzyx/LuckyTool` | 克隆成功 | `110bc5a` | 2026-12-15 |
| Sharedr | 已停更 | 跳过 | — | GitHub API 搜索未命中同名分享菜单项目，任务允许跳过 |

四个成功克隆的项目均为完整源码可读，分析基于源码 + README + CHANGELOG，非二手描述。

## 二、总览对比

| 维度 | ShaRemove | openwithmanager | CleanShare | LuckyTool | List Cleaner（本项目） |
|---|---|---|---|---|---|
| 定位 | 隐藏 Chooser 候选 | 记录 + 关组件 | 清理分享面板 | ColorOS 全能增强 | 系统入口全面控制器 |
| 实现方式 | Shizuku / Shizuku+ / Root / Device Owner 四后端 | LSPosed Hook 记录 + Root 改组件 | libxposed 101 Hook | LSPosed（YukiHookAPI）+ Root | libxposed 102 Hook + Root |
| 入口分类数 | 12（IntentCategory 枚举） | 13 场景（OpenWithScenario） | 1（分享面板） | 7 意图类型 | 33 IntentKind + 8 Surface |
| 规则存储 | DataStore 集合 | SQLite + SharedPreferences | SharedPreferences | 分 prefs 文件 | 多空间 JSON + 远端同步 |
| 多用户 | 遍历全部 profile 执行 | 仅当前用户 | 跨 profile 列应用 | 不涉及 | 完整多空间隔离 |
| 优先级排序 | 无 | 无 | 无（仅已选置顶） | 无（仅列表排序） | 有（6 类可排序） |
| 撤销 | Snackbar Undo | 无 | 无 | 无 | **已设计未接线**（见 §七） |
| 备份 | 无 | 导出 TXT 记录 | 无 | 桌面布局备份 | v13 多空间 JSON |
| 锁 | 无 | 无 | 无 | 无 | 应用锁 + 子项锁 |
| 组件管理 | 整包 suspend / 整包 disable / 单组件 | 单 Activity 启用/关闭 + 恢复清单 | 无 | 停用系统应用（嵌入式） | 6 类组件 + 防恢复 |

## 三、逐项目分析

### 3.1 ShaRemove（thejaustin/sharemove）

**功能列表（完整）**

- 12 个 Intent 分类：App Installer、Browser、PDF Viewer、Email、Maps、Share Text、Share Images、Share Files、Audio、Video、Phone/Dialer、Calendar（`IntentCategory.kt`）
- 两种隐藏模式：**Suspend**（`pm suspend` 整包暂停）与 **Component**（`pm disable-user` 具体 Activity）
- 每应用独立 **Disable** 开关（整包 `pm disable-user`）
- 四执行后端单选：Shizuku+（直连 Binder）、Shizuku（shell）、Root（`su`）、Device Owner（`DevicePolicyManager.setApplicationHidden`）
- 隐藏时自动应用到全部 Android 用户空间（`MultiUserUtil`）
- 状态自愈：隐藏状态从系统真实回读（`FLAG_SUSPENDED` / `getComponentEnabledSetting`），不信任本地偏好
- **幽灵条目合成**：被隐藏后从查询结果消失的应用仍按已存规则合成列出，保证可恢复
- 单条切换后的 **Undo Snackbar**（`UiEvent.ToggleResult` 携带 `onUndo`）
- 列表顶部 **可见/隐藏计数 + Hide All / Unhide All** 批量操作（带批量 Undo）
- 分类内搜索（名称 / 包名）
- 长按应用卡片弹 **包名 + 当前状态** 信息对话框
- 统一状态横幅 `BackendStatusBanner`：按当前后端动态提示 Shizuku 未运行/无权限、Root 不可用、Device Owner 未激活、Samsung suspend 无效
- Samsung One UI 运行时检测：默认切 Component 模式并在界面警告 suspend 无效，提供 Good Lock / Home Up 跳转
- **Test Chooser FAB**：为当前分类构造真实测试 Intent 唤起系统选择器（`IntentCategory.getTestIntent`）
- 图标包支持（ADW `org.adw.launcher.THEMES` 主题包映射应用图标）
- 默认应用管理卡片：展示当前默认浏览器 / 桌面 / 拨号器并可跳转系统设置
- 危险区：**Restore all apps**（跨全部分类撤销隐藏与禁用）
- 关于 / 致谢 / 版本 / 源码链接

**实现方式**

- Shizuku 走 `Shizuku.newProcess`（反射私有 API），规避 SELinux 下 `rish` 不可执行的问题
- Root 走 `su -c id` 验证 uid=0，非仅检测 `su` 存在
- Device Owner 走企业 API，零外部依赖
- `ChooserRepository.queryApps` 用 `MATCH_ALL or MATCH_DISABLED_COMPONENTS` 查询并 `distinctBy { packageName }` 防 LazyColumn key 冲突
- 所有能力检测与 shell 调用均为 suspend/IO，主线程不阻塞

**可吸收点**

| 点 | 说明 | 类型 |
|---|---|---|
| 撤销 Snackbar 真正接线 | 每个切换后给出 Undo，批量操作也给 Undo；本项目 `UndoBar` 已定义但无调用点 | 改进现有 |
| 一键「测试选择器」 | 按当前分类构造测试 Intent 唤起真实系统面板，验证规则是否生效 | 新增功能 |
| 幽灵条目合成 | 已被隐藏且不再出现在查询结果中的应用仍需在列表可恢复（本项目已有「已选规则」视图可取消，但列表侧合成逻辑可复用其思路做「未观察到但已配置」行内提示） | 改进现有 |
| 危险区「全部恢复」 | 跨全部分类一键恢复隐藏/禁用（本项目已有备份回滚，但没有显式的「恢复所有」危险区入口） | 新增功能 |
| 多后端架构 | 本项目仅 LSPosed + Root；ShaRemove 的 Shizuku / Device Owner 可作为无 Root 用户的降级路径 | 新增功能 |
| 状态自愈（系统回读优先） | 本项目已做（Root 回读 + 持久化策略），此处与之一致，无需新增 | — |
| One UI 等 OEM 特判 | 按 ROM 检测给出「该模式在本 ROM 无效」的针对性警告与替代方案 | 新增功能 |

**我们已有但实现更好**

- 分类覆盖 33 种 IntentKind vs 12 种，且区分 `OPEN` / `SHARE` / `DIRECT_SHARE` / `PROCESS_TEXT` 等语义组
- 有跨应用优先级排序，ShaRemove 完全没有
- 有多用户空间隔离与规则/排序/组件按空间保存，ShaRemove 是「隐藏时循环全部 profile」的粗暴策略
- 有应用锁与子项锁，ShaRemove 无任何防误改机制
- 组件管理覆盖 6 类组件（桌面图标 / 磁贴 / 快捷方式 / 小部件 / 设备控制 / 账户认证器），ShaRemove 只管 Activity
- 有备份 JSON 与诊断 ZIP

### 3.2 openwithmanager（Not-care/openwithmanager）

**功能列表（完整）**

- 13 个文件类型场景：安装包、图片、视频、音频、PDF、文本、压缩包、Word、Excel、PowerPoint、电子书、网页、文本分享（`OpenWithScenario`）
- **记录模式**：Hook 系统「用其他应用打开」页面，保存应用名、包名、Activity 全类名、Intent、MIME、URI、分类、解析方式，落 SQLite
- 按文件类型分类浏览、搜索、阅读、复制、导出、逐条删除记录
- **候选 Activity 逐项启用 / 关闭**（Root），并回读系统状态验证
- **组件恢复清单**：保留「本应用关闭过的组件」，支持搜索（应用名 / 包名 / Activity）、防抖、分批显示（`RECOVERY_BATCH_SIZE`）、图标缓存
- **自检菜单**：13 个场景任选一个，用临时 `content://` 样本文件唤起系统打开页；返回后自动记录（`DiagnosticApkProvider` 生成 PNG/PDF/ZIP/TXT 样本）
- 诊断：错误日志 / 全部日志 / 当前运行状态；Hook 时间线、组件原始命令、系统模块日志集中在「调试功能」
- **一键导出 TXT 报告 / 复制完整报告**
- **免重启刷新模块**：`am force-stop` 选择器/安装器/权限控制器包（含 ColorOS 包名列表），让 LSPosed 下次注入
- **组件操作命令回退链**：`cmd package disable` → `pm disable` → `pm disable-user`；每条都校验输出 `new state:` 并应用侧回读
- 保护组件：系统选择器、安装器、本应用自身不允许关闭
- **URI 脱敏**：记录前剥离 query 与 fragment（`?<参数已隐藏>`）
- **捕获 Provider 调用者校验**：仅接受自身、系统 UID、root/shell 或系统应用
- 历史记录上限可配置、通知开关

**实现方式**

- 传统 Xposed API（`IXposedHookLoadPackage`）+ `Application.attach` / `Instrumentation.callActivityOnCreate/onResume` 通用生命周期 Hook + 已知 Resolver 类名 Hook
- 捕获通过私有 `ContentProvider` 回传主进程（避免跨进程直写 DB）
- Root 命令统一 `ProcessBuilder("su","-c",cmd)` + 20 秒超时 + 强制销毁
- 4 个底部标签：管理 / 日志 / 设置 / 关于

**可吸收点**

| 点 | 说明 | 类型 |
|---|---|---|
| 自检场景菜单 | 13 个场景任选 + 用真实样本文件唤起系统页，返回即记录；本项目有 `SystemProbeScenario` 与 `DiagnosticApkProvider` 同类思路但未在 V2 界面暴露 | 改进现有 |
| 免重启刷新模块 | 更新 APK 后 `am force-stop` 目标进程即可让框架重新注入，无需重启手机；本项目只有「重启要求」提示，无主动刷新动作 | 新增功能 |
| 组件恢复清单 | 独立列出「本应用关闭过的组件」+ 搜索 + 分批显示，便于大量禁用后逐项恢复；本项目靠筛选「已禁用 + 已锁定」间接达成 | 改进现有 |
| 命令回退链 + 输出校验 | 同时校验命令输出 `new state:` 与应用侧回读，任一确认即成功；本项目只做回读 | 改进现有 |
| 记录 URI 脱敏 | 记录/日志中的 `intent.data` 剥离 query/fragment，降低分享诊断包时的隐私风险 | 新增功能 |
| 诊断一键复制/TXT 导出 | 报告可一键复制到剪贴板，导出格式为纯文本；本项目是 ZIP，可保留 ZIP 并加「复制摘要」 | 改进现有 |
| 自检完成后延迟确认 | 自检返回时按时间窗判断并提示「结果已加入记录」，不立即弹窗打断 | 交互改进 |

**我们已有但实现更好**

- 本项目有规则模式（隐藏已选 / 只显示已选 / 全部显示），openwithmanager 只能逐个关组件
- 本项目有优先级排序与多用户空间，openwithmanager 只有当前用户
- 本项目有应用锁、批量锁、备份与导入预览，openwithmanager 无
- 本项目的 Hook 用 libxposed API 102 且带协议版本握手，openwithmanager 用传统 API 且无版本兼容检查
- 本项目的诊断包是多文件 ZIP（含中英 README、扫描探测、组件策略），比单份 TXT 更完整

### 3.3 CleanShare（hxreborn/cleanshare）

**功能列表（完整）**

- **隐藏 Direct Share 联系人/会话建议行**：Hook `ActivityManager.isLowRamDeviceStatic()` 返回 true 让分享面板跳过 Direct Share 管线；对 ART 内联场景追加 `ChooserListAdapter.getServiceTargetCount` 与 `ChooserGridAdapter.getServiceTargetRowCount` 两个兜底 Hook，并 `deoptimize` 调用方方法
- **阻止 Android System Intelligence 后台画像**：Hook `ShortcutManager.getShareTargets` 返回空列表
- **隐藏 Quick Share / Nearby Share**：在 `ApplicationPackageManager.queryIntentActivitiesAsUser` 结果中按 Activity 名移除
- **分享目标过滤**：隐藏已选（BLOCK）或只显示已选（ALLOW）两种模式，列表含跨 profile 应用（`LauncherApps.getActivityList`）
- 分享面板内插入 **「分享后删除截图」复选框**（每选一次 / 总是），可配置延迟（5–60 秒）、移入回收站（MediaStore `IS_TRASHED`，30 天可恢复）或永久删除、截图文件名正则（可编辑）
- **模块状态卡片**：显示框架名 + API 版本、是否激活、作用域是否缺失；缺失时一键 **Add to scope**（`XposedService.requestScope`）
- 应用过滤页：模式切换 + 选中计数摘要、搜索、**隐藏系统应用**（溢出菜单）、清除选择、**已选置顶排序**、下拉刷新、空状态、触感反馈
- 外观：明/暗/跟随系统 + 动态取色
- **隐藏桌面图标**（LauncherAlias 组件禁用，从 Xposed 管理器打开）
- **应用内更新日志**：assets 内嵌版本说明 + `release-dates.txt`，关于页展示「What's new」与完整 changelog，支持跳到最新/最早
- 关于页、许可证页、GitHub / 赞助链接

**实现方式**

- libxposed API 101 `XposedModule`，按包名分派：`android` / `com.android.intentresolver` → 分享面板 Hook；`com.google.android.as` → 画像拦截
- 偏好经 `getRemotePreferences` 跨进程共享并注册变更监听，主进程改设置即时同步到 Hook 进程
- 删除截图走私有 `ContentProvider` + 调用者校验 + `DeletionQueue` 延迟执行，删除前有跨用户偏好刷新
- `deoptimize()` 处理 ART 内联，`hookServiceTargetRowCountFallback` 记录 deoptimize 成功数

**可吸收点**

| 点 | 说明 | 类型 |
|---|---|---|
| Quick Share / Nearby Share 单项开关 | 在分享候选里精确移除 Google Quick Share（`com.google.android.gms.nearby.sharing.main.MainActivity`），与通用应用过滤独立 | 新增功能 |
| 分享面板内嵌复选框 | 在系统分享面板注入操作项（如「分享后删除截图」），是本项目完全空白的能力形态 | 新增功能 |
| 内嵌更新日志 / What's new | assets 内嵌各版本说明 + 发布日期，关于页可查看全部历史版本 | 新增功能 |
| 隐藏桌面图标 | 让模块本身可从 Xposed 管理器启动、不占桌面 | 新增功能 |
| 已选置顶排序 | 过滤页把已勾选应用排到最前，方便长列表回看已选项；本项目有「已选」筛选，但没有置顶排序 | 交互改进 |
| 模式切换附带计数摘要 | 切换隐藏/只显示模式时同步显示「将影响 N 个应用 / 未选择时列出全部」的动态摘要 | 交互改进 |
| 作用域缺失一键请求 | 本项目已有 `requestScope`（`ScopeScreen`），CleanShare 把它做成首页状态卡上的主动作，降低排查门槛 | 改进现有 |
| ART 内联兜底 | 对 `isLowRamDeviceStatic` 这类被内联的方法补 `deoptimize` 调用方，是 Hook 失效时的通用兜底模式 | 改进现有（实现参考） |
| 下拉刷新 | 列表页统一 PullToRefresh 手势，比只在顶栏放刷新按钮更易触达 | 交互改进 |
| 触感反馈 | 切换/确认/请求结果分别给 ToggleOn / Confirm / Reject 触感 | 交互改进 |

**我们已有但实现更好**

- 本项目 Direct Share 过滤是按类型（文本/图片/视频/音频/文件）+ 应用粒度的完整规则体系，CleanShare 只有全局开关
- 本项目是「过滤候选列表」，CleanShare 的 Direct Share 是「让系统以为低内存」的旁路技巧（副作用是系统其它低内存分支也会受影响），本项目的方案更精确
- 本项目的模块状态 / 作用域 / 运行目标状态信息量远大于 CleanShare 的状态卡
- 本项目有备份、多空间、锁、组件管理，CleanShare 均无

### 3.4 LuckyTool（luckyzyx/LuckyTool）

**功能列表（完整，按模块）**

- **系统框架**：音量阶数、移除状态栏警告、移除 VPN 通知、应用分身限制、USB 安装免确认、强制分屏、遮罩 Splash、不受信任触摸、暗色模式列表、电池优化白名单、LTPO 刷新率、音量键手电筒、移除卸载黑名单、强制 32 位、GMS 限制、应用保活、风险应用拦截
- **SystemUI / 状态栏 / 锁屏**：时钟与网速样式、图标显隐、控制中心磁贴与透明度、通知样式、锁屏时钟/充电/运营商/指纹图标、音量对话框、电源菜单、移除各类对话框
- **桌面**：默认页、Dock 背景与模糊、网格行列、文件夹命名限制、Dock 数量、最近任务、角标移除、**桌面布局备份/恢复**（`LauncherBackupPage`，打包 zip 落 `Download/LuckyTool/launcher_backup/`）
- **设置与 40+ 系统应用**：DPI 免重启、暗色模式列表、应用专属语言、停用系统应用、相机/相册/游戏助手/主题商店/云服务等增强
- **隐藏应用 Intent 页**（`HideAppIntentPage`）：7 类意图（单分享/多分享/长按文本/打开内容/打开文件/HTTP/HTTPS），按应用分组，顶部总开关，搜索 + 排序 + 类型筛选 chips + 系统应用 chip，每应用多选对话框（已启用项置顶预选、搜索、全选/清空）
- **顶栏溢出菜单批量动作**：全选分享意图 / 全选长按文本 / 全选打开方式 / 全选浏览器 / 清空全部数据（带确认）
- **独立搜索一级标签页**：搜索全部功能项（key/title/summary/页标题），**保存最近 8 条搜索历史**（点击填入），进入即聚焦并拉起输入法，离开时收起键盘
- **应用权限页 + 冷启动阻塞门**：检查并逐项授予通知 / 所有文件访问 / 应用列表 / 安装应用四项权限，Root 与 LSPosed 状态只读展示；阻塞态无返回出口，全部授予后自动进入主界面
- **重启菜单**：重启系统 / 快速重启 / 重启作用域 / 重新优化 Dex / 热重载 Hooker，分三段，危险动作二次确认
- **双外观线**：COUI（默认，Android 14+）与 Material 3 Expressive，低版本自动回落 Material；偏好里残留的 COUI 在低版本也回落
- 应用选择器 `AppPickerDialog`：单选/多选双模式，顶部常驻搜索 + 排序筛选面板，状态行「共 N 个应用 · 已选 M」带全选/取消全选，预勾选置顶
- 应用列表引擎 `AppListEngine`：统一搜索 / 排序（名称、包名、大小、安装时间）/ 反向 / 筛选 chips
- 关于页版本信息、重启菜单、OTA 更新提示、多语言（6 种语言，Crowdin）

**实现方式**

- LSPosed + YukiHookAPI；开关改动通过 `sendPrefsValue` 实时同步到宿主进程，无需重启
- 按 ColorOS 版本分支匹配实现（12–17），App 内不出现的开关即当前版本未支持
- 跨进程控制器：`IPackageServiceController` / `IActivityServiceController` 等 AIDL，`PackagesService` / `ActivityManagerService` 通过 Root shell 执行
- 页面注册表 `PageRegistry` + `PageSpec`，50 页功能树，`FunctionPageData` 预取快照避免现场跑 50 页 DSL

**可吸收点**

| 点 | 说明 | 类型 |
|---|---|---|
| 搜索历史（最近 N 条） | 搜索页保存最近 8 条历史、点击填入；本项目搜索页只显示空态提示 | 新增功能 |
| 冷启动权限/环境阻塞门 | 缺少关键权限时用阻塞页逐项引导授予，而不是等用户踩坑后再提示；本项目只在诊断/作用域里被动展示 | 新增功能 |
| 按意图类型的「全选」批量动作 | 顶栏溢出菜单提供「全选分享意图 / 全选打开方式 / 全选浏览器 / 清空全部」；本项目有全选/反选，但没有按语义组的一键全选 | 改进现有 |
| 每应用多选对话框（已启用置顶） | 在应用行内点开对话框勾选该应用的多个入口，已启用项置顶预选并保持稳定顺序；本项目是行内展开 + 行级勾选 | 交互改进 |
| 重启菜单分段 + 二次确认 | 把「重启系统 / 快速重启 / 重启作用域 / 优化 Dex / 热重载」收进一个顶栏菜单，危险动作二次确认；本项目只有提示文案 | 新增功能 |
| 双外观线自动回落 | 偏好里存的外观模式在新设备不可用时回落到可用外观，而不是崩溃或空界面 | 改进现有 |
| 应用选择器多选模式 | `AppPickerDialog` 多选 + 预选置顶 + 全选当前可见；本项目的 `AppPickerDialog` 只有单选、无搜索 | 改进现有 |
| 列表统一排序/筛选面板 | 搜索框尾部漏斗展开内联「排序与筛选」面板，搜索 + 排序 + 筛选一处收口 | 交互改进 |
| 版本信息 / 更新提示 | 关于页展示版本与更新状态；本项目有关于页但无更新提示 | 新增功能 |
| 作用域进程重启 | `am force-stop` + 热重载入口；与 openwithmanager 的「免重启刷新」同一诉求 | 新增功能 |

**我们已有但实现更好**

- LuckyTool 面向 ColorOS 单一 ROM，本项目跨 AOSP / Pixel / 厂商选择器（含 OPlus、ColorOS 包名适配）
- LuckyTool 的隐藏应用 Intent 只有 7 类且按应用勾选，本项目有 33 类 IntentKind + 8 种 Surface + 优先级 + 多用户 + 锁
- LuckyTool 功能分散在 50 页功能树，本项目按「对象优先」组织（应用 → 入口/组件/表面）并有一级抽屉承担跨对象能力
- 本项目的组件管理用 Root 真实禁用 + LSPosed 防恢复双层，LuckyTool 只有嵌入式停用系统应用开关

## 四、汇总：可吸收功能清单（按优先级）

> 类型标注：**新增** = 本项目没有的能力；**改进** = 本项目已有但可吸收对方做法改进。

### P0（高价值、低成本、直接补齐现有缺口）

| # | 功能 | 来源 | 类型 | 落点 |
|---|---|---|---|---|
| 1 | 撤销 Snackbar 真正接线（单条 + 批量 Undo） | ShaRemove | 改进 | `ui/v2/SelectionOverlay.kt` 的 `UndoBar` 已定义但无调用点；`MainViewModel` 已有 `restoreSpaceCheckpoint` 可承载「撤销」语义 |
| 2 | 一键测试选择器（按当前分类/场景构造真实 Intent） | ShaRemove、openwithmanager | 改进 | `ui/SystemEffectPreview.kt` + `ui/SystemEntryProbe.kt` 已有完整实现，但 V2 界面无入口（仅测试引用），需接回 UI |
| 3 | 搜索历史（最近 8 条，点击填入） | LuckyTool | 新增 | `ui/v2/SearchOverlay.kt`（当前空查询只显示提示） |
| 4 | 按语义组的批量全选（分享 / 打开方式 / 浏览器 / 文本 / 清空全部） | LuckyTool | 改进 | 入口维度批量操作栏；`MainViewModel.selectRules` 已支持按 kind 传入 |
| 5 | 免重启刷新模块 / 作用域进程重启（`am force-stop` 目标包） | openwithmanager、LuckyTool | 新增 | 诊断或设置页动作；当前只有「需要重启」的文案 |
| 6 | 危险区「恢复所有隐藏/禁用」（跨全部分类） | ShaRemove | 新增 | 设置/诊断页危险区，二次确认；现有备份回滚可复用 |
| 7 | 冷启动权限/环境阻塞门（逐项授予引导） | LuckyTool | 新增 | 缺权限/缺作用域时用阻塞页替代被动提示 |

### P1（价值明确、需少量设计）

| # | 功能 | 来源 | 类型 | 落点 |
|---|---|---|---|---|
| 8 | Quick Share / Nearby Share 单项开关 | CleanShare | 新增 | 分享清理页独立开关，按 Activity 名过滤 |
| 9 | 组件恢复清单（「本应用关闭过的组件」独立视图 + 搜索 + 分批） | openwithmanager | 改进 | 组件维度；现有筛选「已禁用 + 已锁定」是间接路径 |
| 10 | 组件操作命令回退链 + 输出校验 | openwithmanager | 改进 | `data/ComponentRootCommand.java` 后增加 `new state:` 输出校验分支 |
| 11 | 应用选择器多选模式 + 预选置顶 + 全选可见 | LuckyTool | 改进 | `ui/v2/PriorityScreen.kt` 的 `AppPickerDialog`（当前单选、无搜索） |
| 12 | 每应用多选对话框（已启用置顶预选） | LuckyTool | 交互改进 | 入口维度应用行 |
| 13 | 已选置顶排序 | CleanShare | 交互改进 | 入口列表排序选项 |
| 14 | 模式切换附带动态计数摘要 | CleanShare | 交互改进 | 清理方式切换处（隐藏已选/只显示已选/全部显示） |
| 15 | 记录/日志 URI 脱敏（剥离 query 与 fragment） | openwithmanager | 新增 | `DiagnosticCollector` 与 Hook 侧 `recordDiagnostic` |
| 16 | 内嵌更新日志 / What's new | CleanShare | 新增 | 关于页，assets 内嵌版本说明 |
| 17 | 隐藏桌面图标 | CleanShare | 新增 | 外观设置，LauncherAlias 组件开关 |
| 18 | 双外观线自动回落 | LuckyTool | 改进 | 外观模式读取处做可用性回落 |
| 19 | 下拉刷新 | CleanShare | 交互改进 | 列表页统一手势 |
| 20 | 触感反馈（切换/确认/拒绝分档） | CleanShare、LuckyTool | 交互改进 | 全局交互反馈（现仅 `ComponentOrderEditor` 一处） |
| 21 | 按 ROM 特判的针对性警告与替代方案 | ShaRemove | 新增 | 模块状态/设置页，检测 One UI、HyperOS 等 |
| 22 | 一键复制诊断摘要 | openwithmanager | 改进 | 诊断页（保留 ZIP 导出，加剪贴板摘要） |
| 23 | 分享面板内嵌操作项（复选框形态） | CleanShare | 新增 | 需新 Hook 面；价值高但改动面最大，建议单独立项 |

### P2（可选或需评估）

| # | 功能 | 来源 | 类型 | 说明 |
|---|---|---|---|---|
| 24 | 多后端执行（Shizuku / Device Owner） | ShaRemove | 新增 | 无 Root 用户路径；与现有 LSPosed+Root 架构并存需评估 |
| 25 | 版本信息与更新提示 | LuckyTool | 新增 | 关于页 |
| 26 | 列表统一排序/筛选内联面板 | LuckyTool | 交互改进 | 搜索框尾部漏斗 |
| 27 | 幽灵条目行内提示 | ShaRemove | 改进 | 本项目已有「已选规则」兜底，可加列表行内标记 |
| 28 | 自检完成后延迟确认 | openwithmanager | 交互改进 | 返回时按时间窗提示，不打断 |
| 29 | 重启菜单分段 | LuckyTool | 新增 | 与 #5 合并实现 |

## 五、明确不建议吸收

| 对方做法 | 原因 |
|---|---|
| CleanShare 的低内存旁路隐藏 Direct Share | 让系统以为低内存会影响其它低内存分支；本项目已有按类型+应用的精确过滤 |
| ShaRemove 的 `pm suspend` 整包暂停作为主路径 | 会灰化桌面图标并暂停整包，粒度远粗于本项目的规则过滤 |
| openwithmanager 的传统 Xposed API | 本项目已用 libxposed 102 + 协议版本握手 |
| LuckyTool 的 50 页功能树导航 | 与本项目「对象优先」组织冲突，且功能域完全不同 |
| Sharedr（已停更） | 无可用源码与维护信号 |

## 六、交互设计亮点汇总

1. **计数驱动的批量区**（ShaRemove）：列表顶部「N visible • M hidden」+ Hide All / Unhide All，按钮在计数为 0 时禁用。
2. **模式切换的即时后果说明**（CleanShare）：切换隐藏/只显示时同步显示「将影响 N 个应用」，未选择时明确写「未选择时列出全部」。
3. **已选置顶**（CleanShare）：勾选后应用自动浮到列表顶部，长列表回看已选项无需切换筛选。
4. **预选置顶 + 全选可见**（LuckyTool）：多选对话框把已启用项置顶预选，全选只作用于当前筛选结果，确认时回传「全量已选」避免搜索态丢失勾选。
5. **撤销时间窗是产品契约**（本项目已有设计）：`v2c_impact_undo_hint` 明确写「8 秒内可撤销」，但 `UndoBar` 未接线——这是与设计意图脱节的实现缺口。
6. **状态卡上的主动作**（CleanShare）：作用域缺失时状态卡直接给「Add to scope」按钮并带请求中/失败三态。
7. **自检场景菜单 + 真实样本文件**（openwithmanager）：不模拟，构造真实 MIME 与 `content://` URI 唤起系统页面，返回后自动记录。
8. **危险动作二次确认 + 分段菜单**（LuckyTool）：重启系统/快速重启/重启作用域/优化 Dex/热重载同处一处，危险项确认。
9. **冷启动阻塞门**（LuckyTool）：必要权限未授时不给主界面，逐项授予后自动放行。

## 七、调研中发现的本项目实现缺口（仅记录，未改动代码）

以下为本项目已有设计/代码但未接线或与文档不一致的点，供后续修复参考：

1. `ui/v2/SelectionOverlay.kt` 的 `UndoBar` 无任何调用点，`v2c_impact_undo_hint` 却向用户承诺「8 秒内可撤销」。
2. `ui/AdaptiveSnackbar.kt` 的 `AdaptiveSnackbarHost` 无调用点。
3. `ui/SystemEffectPreview.kt` + `ui/SystemEntryProbe.kt` + `ui/SystemPreviewV2.kt` 仅有测试引用，V2 界面无入口（与 #2 建议对应）。
4. `ui/UiPreferences.kt` 的 `rememberPageSearch` 偏好无消费方，`AppListScreen` 用的是普通 `rememberSaveable`。
5. `ui/v2/PriorityScreen.kt` 的 `AppPickerDialog` 无搜索、无多选，长应用列表下定位困难。
6. `strings_runtime_panel.xml` 的 `runtime_reset_title` / `runtime_reset_help` / `runtime_restore_remote` / `runtime_reset_pause` 无 UI 引用（仅 `runtime_reset_waiting` 被 `ListCleanerApp` 使用）。

## 八、结论

- 本项目在**功能广度与系统深度**上显著领先：33 类 IntentKind + 8 种 Surface + 6 类组件管理 + 多用户空间 + 优先级排序 + 锁 + 备份 + 诊断 ZIP，同类项目最多 13 类入口且无排序/锁/多空间。
- 差距集中在**交互闭环与运维体验**，而非核心能力：撤销未接线、预览/自检无入口、缺搜索历史、缺权限阻塞门、缺免重启刷新、缺按语义组批量全选。
- 因此建议的吸收策略是：**先补 P0 的「已有代码接线 + 运维动作」**（#1–#7），再补 P1 的交互细节（#8–#23），P2 与跨后端扩展另行评估。
