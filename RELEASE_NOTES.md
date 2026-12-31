# 列表清理 / List Cleaner 1.7.3

版本码 / Version code: 76
Xposed Hook compatibility: 72
上一正式版 / Previous stable release: v1.6.47 (2026-12-09)
版本范围 / Changes since: 上游基线 v1.6.47 → main

## 中文

- **界面结构**：首页固定为分享菜单、组件、磁贴、文本处理四个标签；全局功能位于左侧抽屉。App 面板只显示该 App 实际存在的功能段（分享菜单、文本处理）。
- **磁贴与文本处理**：两个标签改为 App 卡片层，只列出当前空间存在对应功能的 App；进入 App 功能页后管理该 App 的磁贴或文本处理项，不再全局平铺。
- **组件管理**：首页“组件”标签列出非磁贴组件 App；组件页支持类型/状态筛选、搜索、全选、批量暂存提交、开关与恢复默认。组件开关写入后回读系统状态，批量提交前显示确认，Root 不可用时显示提示。
- **优先级与规则**：优先级按用户空间与入口分类保存；App 面板长按支持排序的条目可设置优先位置；优先级页支持分类切换、拖动/上下移动、移除、应用/放弃和恢复分类默认。规则修改通过底部待应用条确认，提交前显示影响范围，8 秒内可撤销。
- **界面与弹窗样式**：统一 App 卡片、列表行、筛选芯片、圆角按钮和抽屉样式；二次选择与确认弹窗统一为图标、标题摘要、统计/列表和操作按钮结构。
- **交互修复**：返回 App 页时清空未应用的规则暂存与组件草稿；App 面板底部已选数量按当前维度统计；锁按当前功能范围处理；未识别入口重命名恢复可用；文本处理恢复默认仅影响当前 App；移除未使用的默认应用类型设置与无用字符串。
- **清理与性能**：删除旧版设计资料、无调用的首页组合函数与无用字符串；`material-icons-extended` 按需加载，release APK 约 5.2 MB。
- **项目信息**：关于页显示应用说明、版本、开发者 `jeio258`、包名和 `jeio258/ListCleaner` 链接；README、本地化、发布与 LSPosed 文档按当前界面更新，上游 `yagay/ListCleaner` 仅在文档中作为来源引用。
- **测试**：单元测试 473 项全部通过。

### 升级说明

- Hook 兼容号保持 **72**。安装升级后如模块提示旧 Hook 仍在运行，请按 LSPosed/Root 管理器要求重启相关进程或设备。
- 正式版使用固定发布签名；不同签名的 Debug APK 可能无法覆盖安装。升级前建议备份规则。
- 仓库提交历史已重建，不包含上游原始提交历史。

---

## English

- **Interface structure**: Home has four fixed tabs (Share menu, Components, Tiles, Text menu); global functions live in the left drawer. The App control panel renders only feature segments that exist for that App (Share menu, Text menu).
- **Tiles and text processing**: Both tabs now use an App card layer listing only Apps with the feature in the current space; tapping an App opens its feature page for that App's tiles or text entries instead of a global flat list.
- **Component management**: The Components tab lists Apps with non-tile components; the component page supports kind/status filters, search, select-all, staged batch submission, switches and reset to default. Switch writes read back system state; batch changes show a confirmation; unavailable Root access shows a notice.
- **Priority and rules**: Priority is stored per user space and entry category. Long-pressing an orderable entry in the App panel sets its priority position; the Priority order page supports category switching, drag/move, remove, apply/discard and category reset. Rule changes use the bottom pending bar with an impact preview before applying and 8-second undo.
- **UI and dialogs**: Unified App cards, list rows, filter chips, rounded buttons and drawer styling; secondary selection and confirmation dialogs use a shared icon, title summary, stats/list and action button structure.
- **Interaction fixes**: Leaving an App page clears unapplied rule changes and component drafts; the App panel selection count follows the active dimension; locks are scoped to the active feature; entry rename works for unrecognised entries; text reset affects only the current App; removed the unused default app-type setting and unused strings.
- **Cleanup and performance**: Removed old design documents, uncalled home composables and unused strings; `material-icons-extended` is loaded on demand and the release APK is about 5.2 MB.
- **Project information**: About shows the app description, version, developer `jeio258`, package name and `jeio258/ListCleaner` links; README, localization, release and LSPosed docs describe the current UI; upstream `yagay/ListCleaner` is referenced only as a source in documentation.
- **Tests**: All 473 unit tests pass.

### Upgrade notes

- Hook compatibility stays at **72**. If an older Hook remains loaded after upgrading, restart the affected processes or device as instructed.
- Official releases use the pinned signing certificate; Debug builds signed differently may not update in place.
- The repository commit history was rebuilt and does not include the upstream original history.
