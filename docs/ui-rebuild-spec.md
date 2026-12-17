> 当前实现状态（2026-12 更新）：首页为四标签「分享菜单 / 组件 / 磁贴 / 文本处理」；
> App 子菜单只有「分享菜单 | 文本处理」两段；组件与磁贴是首页全局页。
> 三个组件列表页（App 组件页、全局磁贴页、全局文本处理页）共用 `ComponentListScreen` 与
> `ComponentRowUi` 一套行/列表契约，重命名对话框共用 `LabelRenameDialog`，恢复默认共用
> `ResetDefaultAction`。下文是重构初期的设计 1 规格，导航树已被设计 6 取代。

# UI 全量重构执行规格（设计 1 · App 优先 / 对象中心）

## 不可违反的前提

1. **旧 UI 结构完全抛弃**。不得保留、不得复用、不得兼容以下任何结构：
   - 底部 5 tab（RULES / PRIORITY / TILES / SURFACES / SETTINGS）
   - RULES 页内嵌「入口 / 组件 / 诊断」三层
   - `Destination` 枚举驱动的页面切换
   - `MainTabs.kt` / `MainControls.kt` / `SurfaceManagementTab.kt` / `SettingsCenterHome.kt` / `PriorityDialog.kt` / `RootComponentsScreen.kt` 等旧页面
2. **业务层完全不动**：`data/`、`domain/`、`runtime/`、`xposed/` 一行不改。
3. **基础件可复用**：`MaterialDesignSystem.kt`、`AdaptiveText.kt`、`AdaptiveWidgets.kt`、`AdaptivePopups.kt`、`AdaptiveIcon.kt`、`UiAppearance.kt`、`UiCard.kt`、`PackagePresentation.kt`、`ListSelectionState.kt`、`WorkspaceAppRow.kt`、`WorkspaceListParts.kt`。这些是无结构倾向的通用组件。
4. **Controller 层保留**：`MainViewModel`、`CandidateController`、`PriorityEditorController`、`RootComponentsController`、`DiagnosticController`、`ModuleRuntimeController`、`BulkLockStore`、`EntryContext`。它们是数据源，不是 UI 结构。

## 新架构：App 优先 / 对象中心

### 导航树（唯一允许的结构）

```
根 / 主对象
└─ 应用列表（首页，唯一根）
   └─ App 控制面板（点某个 App 进入）
      ├─ 分段控件：入口 | 组件 | 磁贴
      ├─ 入口维度 → 7 个语义组（分享/打开/文件/桌面/输入/系统/个性化）→ 条目
      ├─ 组件维度 → 6 个 kind（桌面入口/磁贴/快捷方式/小组件/设备控制/账户认证）→ 条目
      └─ 磁贴维度 → 该 App 的 TileService 磁贴（重命名 + 编辑磁贴顺序）→ 条目

全局层（左侧抽屉 / 顶栏，不占底部 tab）
├─ 优先级排序
├─ 常用分类（置顶）
├─ 多用户空间
├─ 备份与恢复
├─ 外观
├─ 诊断
└─ 关于

叠加层（任意深度可唤起）
├─ 搜索
├─ 影响预览
├─ 待应用更改（跨 App 聚合）
└─ 撤销
```

### 核心交互规则

1. **App 列表是唯一入口**。首页显示所有 App 卡片：图标、名称、包名、规则总数、跨几个维度、已隐藏数。
2. **App 控制面板用分段控件切维度**，不是三个页面。切换维度不丢失选中、不改变位置。
3. **语义组默认折叠**，记忆上次展开状态。
4. **四层多选**：App 级 → 维度级 → 语义组级 → 条目级。每层三态（全选/半选/未选）。
5. **待应用更改跨 App 聚合在底部**，不随页面切换丢失。用户可连续操作多个 App 后一次性提交。
6. **批量操作前显示影响预览**：「将隐藏 3 个 App 的 7 条规则」，列出具体条目。
7. **执行后 8 秒内可撤销**。
8. **每条入口显示可读标签优先，类名折叠**。混淆类名显示「未识别入口」并允许命名。
9. **搜索结果按对象分组**，直接给条目，不跳页面。
10. **模块状态常驻顶栏**，绿/黄/红点。

### 视觉规范（来自设计 1）

- 主色 `#1e293b` / `#334155`，强调色 `#f97316`
- 背景 `#f8fafc`，卡片 `#ffffff`，边框 `#e2e8f0`
- 文字主 `#0f172a`，次 `#64748b`
- 圆角 12–16dp，卡片间距 12dp
- 点击目标 ≥ 44×44dp
- 字号：标题 20sp，正文 15sp，辅助 13sp，微型 11sp

### 断点

- Compact 360–599dp：单栏
- Medium 600–839dp：双栏（列表 + 详情），抽屉变常驻侧栏
- Expanded ≥840dp：三栏

## 文件划分（三组互不重叠）

### 组 A：新基础层 + 首页
- `ui/v2/AppListScreen.kt`（首页 App 列表）
- `ui/v2/AppCard.kt`（App 卡片）
- `ui/v2/V2Theme.kt`（新主题令牌）
- `ui/v2/V2Scaffold.kt`（新脚手架：顶栏 + 抽屉 + 待应用条）

### 组 B：App 控制面板 + 三个维度
- `ui/v2/AppControlPanel.kt`（分段控件 + 维度容器）
- `ui/v2/EntryDimension.kt`（入口维度，7 语义组）
- `ui/v2/ComponentDimension.kt`（组件维度，6 kind）
- `ui/v2/TileDimension.kt`（磁贴维度）

### 组 C：全局层 + 叠加层
- `ui/v2/GlobalDrawer.kt`（全局抽屉）
- `ui/v2/PriorityScreen.kt`（优先级排序）
- `ui/v2/DiagnosticScreen.kt`（诊断）
- `ui/v2/SelectionOverlay.kt`（多选 + 影响预览 + 撤销）
- `ui/v2/SearchOverlay.kt`（搜索）

### 组 D（父代理执行）：接线与删除
- 重写 `MainActivity.kt` 只保留 V2 路由
- 删除全部旧页面文件
- 清理孤儿字符串资源
- 集成编译与测试
