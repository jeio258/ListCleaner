# ListCleaner 全量功能域清单（重构基准）

> 本文件只描述**系统能力**，不描述任何现有 UI 布局。
> 三份设计图必须覆盖这些能力，但**不得复用任何现有页面结构**。

## 产品本质

ListCleaner 是一个 Android 系统入口/组件的**可见性控制器**。用户通过它决定：
「哪些 App 的哪些入口，在系统的哪些位置，对谁可见」。

三种控制对象：
- **入口（Entry）**：某个 App 声明了某类 Intent，于是出现在系统的分享面板/打开方式/浏览器列表里
- **组件（Component）**：某个 App 的静态组件（磁贴、小组件、快捷方式、账户认证、设备控制）
- **磁贴（Tile）**：该 App 注册的 Quick Settings TileService（重命名与编辑磁贴顺序）

三种控制手段：
- **隐藏**（HIDE_SELECTED）/ **仅显示**（SHOW_ALL）
- **排序**（优先级、磁贴顺序）
- **命名**（给组件起可读名字）

## 能力域 A：入口清理（Entry）

33 种 IntentKind，按语义归为 7 组：

| 组 | 名称 | 包含 kind |
|---|---|---|
| SHARE | 分享 | SHARE, SHARE_MULTIPLE, DIRECT_SHARE, SEND_TO |
| OPEN | 打开 | OPEN, BROWSER, DEEP_LINK, DIAL, EDIT |
| FILES | 文件 | GET_CONTENT, PICK, OPEN_DOCUMENT, CREATE_DOCUMENT, CAPTURE_IMAGE, CAPTURE_VIDEO, RECORD_AUDIO, DOCUMENT_PROVIDER, DOCUMENT_ROOT, PHOTO_SOURCE |
| DESKTOP | 桌面 | HOME, ASSISTANT, LAUNCHER_SHORTCUT, SHORTCUT_ITEM |
| INPUT | 输入 | PROCESS_TEXT, INPUT_METHOD, AUTOFILL, CREDENTIAL_PROVIDER |
| SYSTEM | 系统服务 | NOTIFICATION_LISTENER, ACCESSIBILITY, VPN, PRINT, NFC_HCE, CALL_SCREENING |
| PERSONALIZATION | 个性化 | WALLPAPER, DREAM |

能力：列出候选、按 App 聚合、单条/批量选择、隐藏或显示、锁定（防误改）、排序、重命名、预览最终效果、按来源筛选（系统扫描/运行时观察/历史/主动探测）。

## 能力域 B：组件清理（Component）

6 种 CleanupKind：

| kind | 名称 |
|---|---|
| LAUNCHER | 桌面入口 |
| TILE | 磁贴 |
| SHORTCUT | 快捷方式 |
| WIDGET | 小组件 |
| CONTROLS | 设备控制服务 |
| AUTHENTICATOR | 账户认证服务 |

能力：扫描系统组件、按 App 聚合、禁用/启用、批量操作、磁贴重命名、磁贴排序。

## 能力域 C：磁贴管理（Tile）

8 种 SurfaceKind：

| kind | 名称 |
|---|---|
| NOTIFICATION_SHADE | 通知栏 |
| LAUNCHER_DRAWER | 桌面抽屉 |
| LAUNCHER_PREDICTIONS | 桌面预测 |
| RECENTS | 最近任务 |
| QS_EDITOR | QS 编辑区 |
| DOCUMENT_RECENTS | 文档最近 |
| SETTINGS_APPS | 设置应用列表 |
| MEDIA_OUTPUT | 媒体输出 |

其中 LAUNCHER_DRAWER / LAUNCHER_PREDICTIONS / QS_EDITOR / SETTINGS_APPS 支持排序。

附加能力：
- 通知频道隐藏（按 package + channelId）
- 通知分类隐藏
- 每个 Surface 独立的隐藏/锁定/排序
- Surface 级总开关

## 能力域 D：优先级排序（Priority）

对以下 kind 配置 App 优先顺序：SHARE、SHARE_MULTIPLE、OPEN、BROWSER、PROCESS_TEXT、GET_CONTENT。
能力：选择 App → 拖动排序 → 固定置顶 → 移除 → 重置。
BROWSER 额外支持按域名（host）配置优先级。

## 能力域 E：多用户空间（Spaces）

能力：列出所有 Android 用户/工作空间、切换、为每个空间独立配置规则、导入导出备份。

## 能力域 F：备份与恢复

能力：导出 JSON（规则 + 优先级 + 组件状态）、从 JSON 恢复、恢复前预览差异、撤销导入。

## 能力域 G：外观

能力：明暗模式、主题色、自定义强调色、界面密度、图标显示、间距。

## 能力域 H：诊断

能力：模块状态（LSPosed 是否注入、版本是否匹配）、运行状态确认、详细运行信息（查询命中数、可见性过滤数、排序改写数）、诊断模式开关、多空间日志录制、诊断包导出（简要/完整）、预览最终打开方式。

## 能力域 I：常用分类（Pinned）

能力：把任意 Entry kind 或 Component kind 固定到快捷位置、排序、移除。

## 全局能力

- 搜索（按 App 名、包名、kind、功能描述）
- 筛选（全部/已启用/已禁用/已锁定）
- 模块状态指示（是否生效）
- 错误与警告提示
- 加载/空/错误状态
- 撤销

## 设计约束

1. **必须覆盖以上全部能力域**，不得遗漏。
2. **不得复用现有 UI 结构**：不得照搬「5 个底部 tab（RULES/PRIORITY/TILES/SURFACES/SETTINGS）」、不得照搬「RULES 内嵌 入口/组件/诊断 三入口」、不得照搬现有 Dialog 组织方式。
3. 必须解决以下已知痛点：
   - 深层嵌套（现有最深需 4 层点击）
   - 同一功能多处入口
   - tab 名称与实际内容不符
   - 33 个 IntentKind 平铺导致认知过载
   - 混淆类名（如 `l.ۗܽۗ`）不可读
   - 缺少跨类别联动
   - 批量操作缺影响预览与撤销
4. 移动端优先，需适配 360dp 宽度；同时给出平板/横屏布局说明。
5. 必须包含：导航结构图、关键页面线框、交互流程说明、状态设计（空/加载/错误）、无障碍说明。
