# 列表清理 / List Cleaner 1.7.0

版本码 / Version code: 73
Xposed Hook compatibility: 72
上一正式版 / Previous stable release: v1.6.47 (2026-12-09)
版本范围 / Changes since: [v1.6.47...main](https://github.com/yagay/ListCleaner/compare/v1.6.47...main)

## 中文

- **对象优先单主干架构**：废弃旧底部五标签外壳与多套重复设置/列表页面，收敛为「首页 → App 控制面板 → 功能内容 + 全局抽屉层」；首页固定四个标签 **分享菜单 / 组件 / 磁贴 / 文本处理**，App 子菜单只保留 **分享菜单 | 文本处理** 两段。
- **全局磁贴页**：所有 App 注册的快捷设置磁贴平铺在同一页，行内显示所属 App 与包名，支持长按拖动手柄排序、命名、锁定与开关；修复排序不生效、`????` 占位名称、改名不显示等问题。
- **全局文本处理页**：所有 App 的 `PROCESS_TEXT` 项平铺在同一页，支持拖动排序、隐藏/显示、改名、锁定与恢复默认；App 内保留独立的文本处理分段。
- **组件管理**：组件从 App 子菜单上移到首页「组件」标签（App 卡片 → 应用组件页），支持类型筛选、状态筛选、搜索、全选与恢复默认。
- **统一组件行与列表契约**：三套重复列表页（组件页 / 磁贴页 / 文本处理页）合并为共享的 `ComponentListScreen` 与 `ComponentRowUi`，行布局统一为归属行、名称行、标签行与右侧操作列，名称与标签不再被截断。
- **手动置顶与统一辅助操作**：删除全部排序选项与枚举，改为长按 App 卡片手动置顶/取消置顶；全局恢复默认统一带二次确认；磁贴与文本处理改名共用同一对话框；行内长按拖动排序统一实现。
- **规则与优先级**：优先级页支持已配置列表、类别切换、行内拖动排序与带确认的恢复默认；全局文本处理与 App 内文本处理共享排序/名称配置。
- **死代码与资源清理**：删除约 114 个废弃文件与 50 余个无调用声明，清理未使用字符串与导入；中英字符串 641/641 对齐。
- **性能与体积**：`material-icons-extended` 按需加载，APK 体积从 68.9MB 降至约 36MB（debug）/ 5.2MB（release）；规则作用域索引化、扫描拆分与常量正则等优化。
- **测试与文档**：单元测试 474 项全部通过；同步更新功能盘点、竞品分析、UI 设计与重建规格文档。

### 升级说明

- Hook 兼容号保持 **72**。安装升级后如模块提示旧 Hook 仍在运行，请按 LSPosed/Root 管理器要求重启相关进程或设备。
- 正式版使用固定发布签名；不同签名的 Debug APK 可能无法覆盖安装。升级前建议备份规则。
- 本次发布按「重构 / 功能 / 文档」重构了仓库历史，原上游提交历史不再保留。

---

## English

- **Object-first single-trunk architecture:** Retired the legacy bottom five-tab shell and duplicated list/settings screens; navigation is now Home → App control panel → feature content plus global drawer layers. Home has four fixed tabs **Share menu / Components / Tiles / Text**, and the App submenu keeps only **Share menu | Text**.
- **Global tile page:** Every registered Quick Settings tile of every app is listed on one page with its owning app and package name, supporting long-press drag reorder, rename, lock and enable switches. Fixed tile order not applying, `????` placeholder names and renames not showing.
- **Global text-processing page:** Every `PROCESS_TEXT` entry of every app is listed on one page with drag reorder, hide/show, rename, lock and reset; the App submenu keeps its per-App text segment.
- **Component management:** Components moved from the App submenu to the Home "Components" tab (App cards → app component page), with kind/status filters, search, select-all and reset to default.
- **Unified component row/list contract:** The three duplicated list pages (components / tiles / text) now share `ComponentListScreen` and `ComponentRowUi`; rows use an owner line, name line, tag line and trailing actions, so names and tags are no longer truncated.
- **Manual pinning and unified helpers:** Removed all sort options and enums in favor of long-press pin/unpin on App cards; every global reset now requires confirmation; tile and text rename share one dialog; one shared long-press drag reorder implementation.
- **Rules and priorities:** The priority page now shows configured entries with category switching, drag reorder and confirmed reset; global and per-App text entries share order and name settings.
- **Dead code and resource cleanup:** Removed about 114 obsolete files and more than 50 uncalled declarations, plus unused strings and imports; Chinese/English string keys are aligned at 641/641.
- **Performance and size:** `material-icons-extended` is loaded on demand so the APK drops from 68.9 MB to about 36 MB (debug) / 5.2 MB (release); rule-scope indexing, catalog scan splitting and constant regexes further reduce work.
- **Tests and docs:** All 474 unit tests pass; refreshed feature inventory, competitor analysis and UI design specs.

### Upgrade notes

- Hook compatibility stays at **72**. If an older Hook remains loaded after upgrading, restart the affected processes or device as instructed.
- Official releases use the pinned signing certificate; Debug builds signed differently may not update in place.
- This release rebuilt the repository history into refactor / feature / docs commits; upstream commit history is not preserved.
