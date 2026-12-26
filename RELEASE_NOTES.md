# 列表清理 / List Cleaner 1.7.1

版本码 / Version code: 74
Xposed Hook compatibility: 72
上一正式版 / Previous stable release: v1.6.47 (2026-12-09)
版本范围 / Changes since: [v1.6.47...main](https://github.com/yagay/ListCleaner/compare/v1.6.47...main)

## 中文

- **对象优先单主干架构**：废弃旧底部五标签外壳与多套重复设置/列表页面，收敛为「首页 → App 控制面板 → 功能内容 + 全局抽屉层」；首页固定四个标签 **分享菜单 / 组件 / 磁贴 / 文本处理**，App 子菜单只保留 **分享菜单 | 文本处理** 两段。
- **磁贴应用层**：首页“磁贴”标签改为 App 卡片层，只列出当前空间注册了 `TileService` 的 App；进入该 App 的独立磁贴子页后支持开关、命名、锁定、批量暂存与拖动排序，不再全局平铺。
- **文本处理应用层**：首页“文本处理”标签改为 App 卡片层，只列出存在 `PROCESS_TEXT` 项的 App；进入该 App 的独立文本处理子页后支持搜索、拖动排序、隐藏/显示、改名、锁定与恢复默认，App 面板仅在存在文本项时显示该分段。
- **组件管理**：组件从 App 子菜单上移到首页「组件」标签（App 卡片 → 应用组件页），支持类型筛选、状态筛选、搜索、全选与恢复默认；App 面板子菜单只显示该 App 实际存在的功能段。
- **统一组件行与列表契约**：三套重复列表页（组件页 / 磁贴页 / 文本处理页）合并为共享的 `ComponentListScreen` 与 `ComponentRowUi`，行布局统一为归属行、名称行、标签行与右侧操作列，名称与标签不再被截断。
- **手动置顶与统一辅助操作**：删除全部排序选项与枚举，改为长按 App 卡片手动置顶/取消置顶；全局恢复默认统一带二次确认；磁贴与文本处理改名共用同一对话框；行内长按拖动排序统一实现。
- **规则与优先级**：优先级页支持已配置列表、类别切换、行内拖动排序与带确认的恢复默认；全局文本处理与 App 内文本处理共享排序/名称配置。
- **死代码与资源清理**：删除约 114 个废弃文件与 50 余个无调用声明，清理未使用字符串与导入；中英字符串 641/641 对齐。
- **性能与体积**：`material-icons-extended` 按需加载，APK 体积从 68.9MB 降至约 36MB（debug）/ 5.2MB（release）；规则作用域索引化、扫描拆分与常量正则等优化。
- **全量界面美化与弹窗重设计**：统一应用卡片、列表行、筛选芯片与圆角按钮样式；二次选择与确认弹窗改为“图标徽章 + 标题摘要 + 统计 + 内嵌列表 + 双动作”结构；修复子页返回暂存残留、App 面板选中计数、组件锁作用域与入口重命名等交互问题。
- **测试与文档**：单元测试 473 项全部通过；同步更新中英文首页文档与单份 UI 设计预览。

### 升级说明

- Hook 兼容号保持 **72**。安装升级后如模块提示旧 Hook 仍在运行，请按 LSPosed/Root 管理器要求重启相关进程或设备。
- 正式版使用固定发布签名；不同签名的 Debug APK 可能无法覆盖安装。升级前建议备份规则。
- 本次发布按「重构 / 功能 / 文档」重构了仓库历史，原上游提交历史不再保留。

---

## English

- **Object-first single-trunk architecture:** Retired the legacy bottom five-tab shell and duplicated list/settings screens; navigation is now Home → App control panel → feature content plus global drawer layers. Home has four fixed tabs **Share menu / Components / Tiles / Text**, and the App submenu keeps only **Share menu | Text**.
- **Tile app layer:** The home Tiles tab now lists App cards only for Apps with registered `TileService` tiles in the current space; tapping an App opens its dedicated tile page with switches, rename, lock, staged batch changes and drag reorder instead of a global flat list.
- **Text-processing app layer:** The home Text menu tab now lists App cards only for Apps with `PROCESS_TEXT` entries; tapping an App opens its dedicated text-processing page with search, drag reorder, hide/show, rename, lock and reset, and the App panel shows the Text segment only when the App actually has text entries.
- **Component management:** Components moved from the App submenu to the Home "Components" tab (App cards → app component page), with kind/status filters, search, select-all and reset to default; the App panel submenu now shows only feature segments that actually exist for that App.
- **Unified component row/list contract:** The three duplicated list pages (components / tiles / text) now share `ComponentListScreen` and `ComponentRowUi`; rows use an owner line, name line, tag line and trailing actions, so names and tags are no longer truncated.
- **Manual pinning and unified helpers:** Removed all sort options and enums in favor of long-press pin/unpin on App cards; every global reset now requires confirmation; tile and text rename share one dialog; one shared long-press drag reorder implementation.
- **Rules and priorities:** The priority page now shows configured entries with category switching, drag reorder and confirmed reset; global and per-App text entries share order and name settings.
- **Dead code and resource cleanup:** Removed about 114 obsolete files and more than 50 uncalled declarations, plus unused strings and imports; Chinese/English string keys are aligned at 641/641.
- **Performance and size:** `material-icons-extended` is loaded on demand so the APK drops from 68.9 MB to about 36 MB (debug) / 5.2 MB (release); rule-scope indexing, catalog scan splitting and constant regexes further reduce work.
- **Full visual refresh and dialog redesign:** Unified app cards, list rows, filter chips and rounded buttons; secondary selection and confirmation dialogs now use an icon badge, title summary, stat tiles, inset list and dual actions; fixed stale staged drafts on back navigation, App panel selection count, component lock scope and entry rename flows.
- **Tests and docs:** All 473 unit tests pass; Chinese and English READMEs and a single UI design preview document were updated.

### Upgrade notes

- Hook compatibility stays at **72**. If an older Hook remains loaded after upgrading, restart the affected processes or device as instructed.
- Official releases use the pinned signing certificate; Debug builds signed differently may not update in place.
- This release rebuilt the repository history into refactor / feature / docs commits; upstream commit history is not preserved.
