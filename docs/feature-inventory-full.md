# List Cleaner 全量功能清单（373 项）

> 来源：代码交叉核对（MainViewModel + data/domain 层 + 旧 UI 备份）+ 官方 README + 联网同类工具调研


---

<!-- entry -->

只读调研完成，未修改任何文件。

# 入口清理（Entry）功能域完整功能清单

判定标准：**覆盖**表示 V2 UI 有对应控件且能真正写入；**部分**表示有骨架、参数默认关闭，或只覆盖部分语义；**否**表示 V2 完全没有对应 UI。

## 一、列表展示与聚合

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 1 | 按 App 分组展示入口 | 用户按应用浏览其全部入口候选 | `AppGroup`、`baseAppGroups`、`filterAppGroups` | CandidateGrouping.kt:109-150；MainTabs.kt:492-560 | 覆盖 |
| 2 | App 卡片统计 | 一眼看到规则数、语义组数、已隐藏数 | `AppCard` | 无（V2 新增） | 覆盖 |
| 3 | 展开/折叠 App 行查看入口 | 在原列表内展开该 App 的入口条目 | `state.expandedAppKey`、`vm.toggleExpandedApp` | MainTabs.kt:494-512 | 覆盖 |
| 4 | App 行副标题「已选 x/y · kind 名」 | 看出该 App 选了哪几类入口 | `app_row_selection_summary` | AppListRows.kt:69-84 | 部分 |
| 5 | 系统应用徽标 | 区分系统应用与用户应用 | `AppType.SYSTEM` | WorkspaceAppRow.kt:165-176 | 否 |
| 6 | 包名显示 | 在 App 行显示包名 | `showPackageNames` | WorkspaceAppRow.kt:190-198 | 覆盖 |
| 7 | 应用图标显示开关 | 关闭图标以节省空间 | `showAppIcons` | AppListRows.kt:230-252 | 部分 |
| 8 | 标题/副标题行数配置 | 调节 App 名与副标题的显示行数 | `appTitleLines`、`appSubtitleLines` | WorkspaceAppRow.kt:162,187 | 否 |
| 9 | 列表汇总行「应用列表 · N」 | 知道当前显示多少个应用 | `app_list_count` | MainTabs.kt:415,682-683 | 覆盖 |
| 10 | 扫描进度指示 | 扫描中显示进度 | `WorkspaceProgress` | MainControls.kt:234；WorkspaceCommon.kt:405 | 覆盖 |
| 11 | 模块状态提示卡 | 提示 LSPosed 未连接、版本旧或需处理 | `CleanupStatusAlert`、`ModuleStatusRow` | MainControls.kt:284-327；ClassicListLayout.kt:150 | 部分 |
| 12 | 已探测格式/MIME 摘要 | 看该 App 被识别出哪些 MIME 类型 | `summarizeOpenWithTypes`、`summarizeShareWithTypes` | AppListRows.kt:57-67,97-115,136-166 | 否 |
| 13 | 「部分入口未观察到」提示 | 说明规则已保留、候选暂未扫到 | `app_row_not_observed` | AppListRows.kt:118-123 | 否 |
| 14 | 「非公开组件」提示 | 说明该组件受限、可取消已有规则 | `component_restricted` | AppListRows.kt:124-129,204-205 | 否 |
| 15 | 「可能为动态入口」提示 | 说明短链/直享类条目按需发布 | `component_potentially_dynamic` | AppListRows.kt:206-213 | 否 |
| 16 | 条目行：标签 + kind + 类名 | 识别一个入口的具体组件 | `WorkspaceDetailHeading`、`WorkspaceDetailCaption` | AppListRows.kt:190-203 | 覆盖 |
| 17 | 条目行显示自定义名称「显示为 X」 | 确认自定义名称已生效 | `component_shown_as` | AppListRows.kt:197-201 | 否 |
| 18 | 条目行规则来源注记 | 看出该条是继承还是专用规则 | `rules_inherited_from_all`、`rules_dedicated_rule` | MainTabs.kt:565-579 | 否 |
| 19 | 折叠/展开完整类名 | 展开看完整类名，避免标题被混淆名占满 | `V2bClassName`、`V2bEntryRow` | 无（V2 新增） | 覆盖 |
| 20 | 「未识别入口」标记与重命名入口 | 混淆类名以「未识别入口」呈现并可命名 | `isUnidentifiedEntry`、`readableLabel` | 无（V2 新增） | 覆盖 |

## 二、筛选与搜索

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 21 | 视图筛选「全部」 | 不做勾选状态过滤 | `UiFilter.ALL` | WorkspaceCommon.kt:122-217 | 覆盖 |
| 22 | 视图筛选「隐藏已选」/「只显示未选」 | 只看还没被隐藏的条目 | `UiFilter.HIDE_SELECTED` | WorkspaceCommon.kt:122-217 | 部分 |
| 23 | 视图筛选「只显示已选」 | 只看已勾选（将隐藏）的条目 | `UiFilter.SHOW_SELECTED` | WorkspaceCommon.kt:196-204 | 否 |
| 24 | 视图筛选「已锁定」 | 只看被锁定的条目 | `UiFilter.LOCKED` | MainTabs.kt:260-273 | 部分 |
| 25 | App 类型筛选（全部/用户/系统） | 只看系统应用或用户应用 | `AppTypeFilter`、`vm.setEntryAppTypeFilter` | MainControls.kt:225；WorkspaceCommon.kt:188-195 | 否 |
| 26 | 筛选草稿 + 重置/应用筛选 | 选完筛选条件再确认提交 | `WorkspaceFilterBar` 草稿 | WorkspaceCommon.kt:160-185 | 否 |
| 27 | 筛选激活计数角标 | 提示当前有几项筛选生效 | `activeCount` | WorkspaceCommon.kt:130-133 | 否 |
| 28 | 入口分类选择器（全部 + 33 kind） | 切到某个入口类别（分享/打开/文件…） | `vm.setFilter`、`EntryContext` | WorkspaceCategorySelector.kt:428-545 | 部分 |
| 29 | 分类置顶/常用分类管理 | 把常用分类固定到菜单顶部 | `pinnedEntryKinds`、`CategoryPinnedManagerDialog` | WorkspaceCategorySelector.kt:428-545 | 否 |
| 30 | 分类本地化排序 | 分类按当前语言名称排序 | `CleanupCategoryRegistry.sorted` | WorkspaceCategorySelector.kt:466-470 | 否 |
| 31 | 分类菜单子标题（当前分类 · 域名/分享类型） | 在菜单上同时显示当前子筛选 | `WorkspaceCategoryPicker` | MainControls.kt:207 | 否 |
| 32 | 搜索（应用/组件/包名，120ms 防抖） | 按应用名、组件标签、类名、包名过滤 | `vm.setQuery`、`ComponentCandidate.matchesQuery` | MainControls.kt:47-68；MainViewModel.kt:283-286 | 部分 |
| 33 | 清空搜索 | 一键清掉关键词 | `clear_search` | MainControls.kt:96-99 | 覆盖 |
| 34 | 跨维度全局搜索 | 全应用搜入口/组件并直达所属 App | `SearchOverlay` | 无（V2 新增） | 覆盖 |
| 35 | 记住上次搜索词 | 离开页面再回来保留搜索 | `rememberPageSearch` | ListSettings.kt:130-136 | 否 |
| 36 | 记住上次筛选 | 重进页面恢复上次视图筛选 | `rememberFilters`、`UiPreferencesStore.initialFilter` | ListSettings.kt:144-151；MainViewModel.kt:288 | 部分 |
| 37 | 记住上次 App 类型筛选 | 重进页面恢复上次 App 范围 | `defaultAppType`、`UiPreferencesStore.initialAppType` | ListSettings.kt:59-66；MainViewModel.kt:94 | 否 |
| 38 | 搜索无结果/未输入空状态 | 提示换关键词 | `SearchOverlay.EmptyState` | 无（V2 新增） | 覆盖 |

## 三、排序

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 39 | 应用排序：已选优先/名称/包名 | 决定应用在列表里的顺序 | `UiAppSort`、`appSort` | ListSettings.kt:42-49；CandidateGrouping.kt:121-150 | 部分 |
| 40 | 应用排序：规则数 | 按该 App 的规则条数排序 | `V2AppSort.RULE_COUNT` | 无（V2 新增） | 覆盖 |
| 41 | 排序入口（按分类进入优先级编辑） | 点排序图标进入该类目的顺序编辑；不支持时提示 | `WorkspaceSortShortcut`、`WorkspaceSortModeAction` | WorkspaceNavigation.kt:66-99；MainTabs.kt:376-378 | 部分 |
| 42 | 优先级编辑（上移/下移/移除/添加/重置） | 手动排列某类目里 App 的先后 | `PriorityConfig`、`vm.applyPriorityDraft` | WorkspaceNavigation.kt:110-268 | 部分 |
| 43 | 排序草稿 + 离开确认 | 未应用顺序前离开时提示 | `PendingNavigationGuard` | WorkspaceNavigation.kt:119,266 | 否 |
| 44 | 排序列表按「已选/未选」分段 | 区分已排序与未排序的 App | `WorkspacePrioritySectionHeading` | WorkspacePrioritySections.kt:26-32 | 否 |

## 四、选择与批量操作

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 45 | 条目级勾选/取消 | 单个入口隐藏或恢复 | `selectionDraft.set`、`vm.selectRules/deselectRules` | MainTabs.kt:588-603 | 覆盖 |
| 46 | App 级三态选择（整 App 全选/全不选） | 一次隐藏/恢复某 App 的全部入口 | `WorkspaceAppSelectionCheckbox`、`listSelectionState` | AppListRows.kt:91-96；WorkspaceListParts.kt:49-82 | 覆盖 |
| 47 | 分组级三态选择 | 一次隐藏/恢复某个语义组 | `V2bGroupHeader.onToggleSelection` | 无（V2 新增） | 覆盖 |
| 48 | 长按 App 进入多选 + App 级多选计数/全选/完成 | 批量选多个 App 再统一操作 | `AppListScreen.SelectionHeader` | 无（V2 新增） | 覆盖 |
| 49 | 全选（当前可见范围） | 把当前筛选结果全部勾上 | `selectionActions` select_all | MainTabs.kt:320-330 | 覆盖 |
| 50 | 全不选 | 取消当前可见范围的全部勾选 | `select_none` | MainTabs.kt:331-337 | 否 |
| 51 | 反选 | 勾选状态取反 | `invert_selection` | MainTabs.kt:338-352 | 否 |
| 52 | 批量选择确认对话框 | 执行批量选择前确认 | `SelectionConfirmationDialog` | PendingSelectionConfirmation.kt:66 | 否 |
| 53 | 系统应用选择风险确认 | 批量动到系统应用时给出风险提示 | `SystemSelectionRisk` | PendingSelectionConfirmation.kt:12-60；MainTabs.kt:516-523 | 否 |
| 54 | 待应用草稿 | 勾选先暂存，不立即写规则 | `PendingSelectionDraft` | PendingSelectionDraft.kt:24-38 | 覆盖 |
| 55 | 待应用条（计数 + 放弃 + 应用） | 随时看到待提交条数并提交或放弃 | `PendingChangesBar` | PendingSelectionDraft.kt:53；UnifiedCleanupList.kt:277-296 | 覆盖 |
| 56 | 待应用导航守卫 | 有未提交修改时离开前确认 | `PendingNavigationGuard` | MainTabs.kt:317-318 | 否 |
| 57 | 应用更改（批量提交 hide/show） | 一次性把草稿写入规则 | `vm.selectRules/deselectRules` | MainTabs.kt:292-316 | 覆盖 |
| 58 | 提交后即时校验（合成键） | 确认 shortcut 等合成规则确实落盘 | `vm.entryRulesMatch` | MainTabs.kt:308-312 | 否 |
| 59 | 影响预览对话框（App 数/规则数/逐 App 明细） | 提交前确认会影响哪些 App 各几条 | `ImpactPreviewDialog` | 无（V2 新增） | 覆盖 |
| 60 | 批量应用后撤销（8 秒窗口） | 误提交后撤销 | `UndoBar`（已定义，无调用点） | 无 | 部分 |

## 五、隐藏/显示与清理方式

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 61 | 隐藏/显示切换 | 勾选即隐藏该入口，取消即恢复 | `vm.toggle`、`selectRules`、`deselectRules` | MainTabs.kt:588-603 | 覆盖 |
| 62 | 全局默认清理方式（隐藏已选/只显示已选/全部显示） | 决定未单独设置分类的清理语义 | `DisplayMode`、`vm.setDisplayMode` | EntryModeFilterMenu.kt:26-96；SurfaceManagementTab.kt:529 | 否 |
| 63 | 每分类清理方式覆盖 | 给单个入口分类单独设清理方式 | `vm.setKindDisplayMode`、`state.modeOverrides` | EntryModeFilterMenu.kt:26-96；SurfaceManagementTab.kt:564 | 否 |
| 64 | 清理方式草稿 + 确认修改/取消 | 改清理方式前先确认，取消则保留原值 | `EntryModeChangeDraft` | EntryModeFilterMenu.kt:40-80 | 否 |
| 65 | 清理方式当前值显示 | 一眼看出当前分类用的是哪种方式 | `currentEntryDisplayMode` | EntryModePresentation.kt:8-22 | 否 |
| 66 | 分类启用/禁用 | 禁用后分类隐藏、规则停止执行 | `vm.setDisabledEntryKinds/setDisabledEntryGroups` | SurfaceManagementTab.kt:101-120 | 否 |
| 67 | 分类禁用后自动回退「全部」 | 正在看的分类被禁用时自动切走 | `MainControls.kt` LaunchedEffect | MainControls.kt:185-189 | 否 |
| 68 | 快速预设（全部启用/全部禁用） | 一次开关所有分类 | `ModesQuickPreset` | SurfaceManagementTab.kt:487-510 | 否 |
| 69 | 多空间一次性写入（Entry + 表面模式） | 在一个事务里写空间级模式 | `vm.applyModesForSpace` | SurfaceManagementTab.kt（提交路径） | 否 |

## 六、锁定

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 70 | 条目级锁定/解锁 | 让某条规则不受批量操作影响 | `vm.setRuleItemLocked` | MainTabs.kt:604-611；WorkspaceListParts.kt:266-271 | 否 |
| 71 | App 级批量锁定/解锁 | 一次锁住整个 App 的全部规则 | `vm.setRuleAppLocked` | MainTabs.kt:526-551 | 否 |
| 72 | 锁定三态（无/部分/全部）显示 | 看出该 App 有没有被锁、锁了多少 | `BulkLockState`、`vm.ruleBulkLockState` | WorkspaceAppRow.kt:77-96 | 否 |
| 73 | 锁定条目禁用勾选并显示锁图标 | 防止误改被锁条目 | `WorkspaceAlignedDetailRow` | MainTabs.kt:583-584；AppListRows.kt:184；WorkspaceCommon.kt:434-460 | 否 |
| 74 | App 已锁定时禁用条目锁定项 | 避免父子锁冲突 | `vm.isRuleAppLockedForRule` | MainTabs.kt:585-586 | 否 |
| 75 | 锁定作用域（kind / Open 预设 / 域名） | 不同分类下锁互不干扰 | `ruleScopes`、`ruleBulkLockScope` | MainViewModel.kt:681-698 | 否 |
| 76 | 锁定数据持久化与备份快照 | 锁随备份导出/恢复 | `BulkLockStore.exportSnapshot/restoreSnapshot` | MainViewModel.kt:797-806,811-894 | 否 |

## 七、重命名

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 77 | 组件自定义显示名对话框（≤64 字符） | 给某个入口改一个菜单里显示的名字 | `vm.setComponentTitle`、`ComponentTitleDialog` | MainTabs.kt:87-95 | 部分 |
| 78 | 条目行显示「显示为 X」 | 确认自定义名称已保存 | `component_shown_as` | AppListRows.kt:197-201 | 否 |
| 79 | 磁贴组件重命名 | 给 QS 磁贴改显示名 | `SurfaceFilterConfig.withTileLabel` | MainActivity.kt:314-322 | 覆盖 |

## 八、条目菜单与 App 菜单

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 80 | 条目菜单项：查看实际接口列表 | 从条目直接进入系统预览 | `WorkspaceDetailActionsMenu` onPreview | WorkspaceListParts.kt:250-256 | 否 |
| 81 | 条目菜单项：修改显示名称 | 从条目菜单改显示名 | `WorkspaceDetailActionsMenu` onEdit | WorkspaceListParts.kt:257-262 | 部分 |
| 82 | 条目菜单项：锁定 / 解除锁定 | 从条目菜单锁/解锁该条 | `WorkspaceDetailActionsMenu` lock | WorkspaceListParts.kt:266-271 | 否 |
| 83 | 条目菜单触发方式（三点 + 长按行） | 长按或点三点都能开同一菜单 | `WorkspaceDetailRow` | WorkspaceCommon.kt:476-502 | 否 |
| 84 | App 行菜单项：应用总览 | 打开该 App 的只读总览 | `WorkspaceAppRow` menuActions | WorkspaceAppRow.kt:75 | 否 |
| 85 | App 行菜单项：锁定 / 解除锁定 | 从 App 行菜单锁整个 App | `WorkspaceAppRow` menuActions | WorkspaceAppRow.kt:76-85 | 否 |

## 九、预览

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 86 | 预览入口（眼睛按钮，按分类展开预览动作） | 从列表直接发起系统级预览 | `entryHeaderPreviewKinds`、`WorkspaceCategoryPreviewIcon` | MainTabs.kt:419-458；WorkspaceCategorySelector.kt:150-200 | 否 |
| 87 | 预览动作含 MIME 子选项 | 按具体 MIME/文件类型发起预览 | `previewMimeOptions`、`previewMimeLabel`、`previewMimeRequest` | PreviewMimeOptions.kt:21-100；MainTabs.kt:446-457 | 否 |
| 88 | 预览动作排序（置顶分类优先 + 本地化名） | 预览菜单顺序符合用户习惯 | MainTabs.kt 排序 lambda | MainTabs.kt:420-428 | 否 |
| 89 | 系统预览对话框（预计结果/候选/已启用/历史） | 看规则过滤后预计会显示什么 | `SystemProbeDialog`、`SystemPreviewV2` | MainTabs.kt:164-172；SystemProbeDialog.kt:36 | 否 |
| 90 | 条目级预览（聚焦该包/类） | 预览时高亮该入口是否会出现 | `SystemProbeRequest(focusPackage, focusClass)` | MainTabs.kt:613-626 | 否 |
| 91 | 直接跳系统角色选择器/设置页 | 跳到系统原生选择器验证效果 | `openSystemPreview`、`launchSettings` | MainTabs.kt:74-86 | 否 |
| 92 | 用实际文件预览最终打开方式 | 选一个真实文件看打开方式候选 | `vm.inspectFile`、`DiagnosticController` | MainViewModel.kt:189 | 否 |
| 93 | 应用总览对话框（规则/排序位次/Root 组件统计） | 只读看该 App 的全部配置状态 | `ApplicationOverviewDialog`、`overviewRules/overviewPriorities` | ApplicationOverviewDialog.kt:16-66 | 否 |

## 十、浏览器域名规则（Deep Link）

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 94 | 浏览器域名筛选器（含域名搜索与无结果提示） | 只看某个域名的深度链接候选 | `vm.setRuleBrowserHost`、`state.browserAvailableHosts` | BrowserHostFilterRow.kt:32-150 | 否 |
| 95 | 域名专用/继承规则勾选 | 给某域名单独配规则，未配则继承通用 | `vm.toggleBrowserHost`、`selectBrowserHostRules`、`deselectBrowserHostRules` | MainTabs.kt:288-316 | 否 |
| 96 | 域名管理对话框（添加/删除，≤64） | 手动增删要管理的域名 | `BrowserHostDialog`、`vm.setBrowserHosts` | BrowserHostFilterRow.kt:153-238 | 否 |
| 97 | 域名排序编辑 | 单独设某域名下 App 的顺序 | `vm.applyBrowserHostPriorityDraft` | MainViewModel.kt:902 | 否 |
| 98 | 域名自动发现（App Link 域名） | 自动发现系统声明支持 App Link 的域名 | `availableDeepLinkHosts` | CandidateGrouping.kt:208-221 | 否 |

## 十一、MIME 分域（Open 预设 / Direct Share 类型）

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 99 | Open 预设子筛选（已废弃清空逻辑） | 按 MIME 预设看打开方式候选 | `EntryContext.openPreset`、`vm.setRuleOpenPreset` | MainTabs.kt:102-107 | 否 |
| 100 | Open 预设专用规则 | 给某 MIME 预设单独配规则 | `OpenTypeConfig.rules`、`vm.selectRules(preset)` | MainViewModel.kt:638 | 否 |
| 101 | Direct Share 类型筛选（文字/图片/视频/音频/文件） | 只看某一 MIME 家族的直享候选 | `DirectShareTypeFilterMenu` | MainTabs.kt:392-395；DirectShareTypeFilterRow.kt:33-74 | 否 |
| 102 | Direct Share 类型专用规则/继承 | 给某分享类型单独配规则 | `vm.selectDirectShareTypeRules/deselectDirectShareTypeRules`、`state.directShareTypes` | MainTabs.kt:288-316 | 否 |
| 103 | Direct Share 扫描不可用提示 | 扫描不可用时说明正在显示历史观察 | `direct_share_scan_unavailable` | CandidateController.kt:250-260 | 否 |
| 104 | 子筛选与分类不兼容时自动清空 | 切走分类时自动清掉不适用的子筛选 | MainTabs.kt LaunchedEffect | MainTabs.kt:116-125 | 否 |

## 十二、规则来源显示

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 105 | 规则来源：继承自「全部」/「深度链接 · 全部」 | 说明这条勾选来自通用规则而非专用规则 | `rules_inherited_from_all`、`rules_browser_inherited` | MainTabs.kt:565-579 | 否 |
| 106 | 规则来源：专用规则 | 说明这条是当前域名/类型专属规则 | `rules_dedicated_rule`、`rules_browser_dedicated` | MainTabs.kt:565-579 | 否 |
| 107 | 候选来源筛选（全部/运行时观察/主动探测/历史） | 按发现渠道过滤候选 | `UiCandidateSource`、`CandidateVisibilityPolicy.visible` | ListSettings.kt:68-77；CandidateGrouping.kt:48-62 | 否 |
| 108 | 历史显示开关 + 保留天数 | 控制历史观察候选是否显示、保留多久 | `showShortcutHistory`、`historyVisibilityDays` | ListSettings.kt:78-92 | 否 |

## 十三、未匹配规则管理

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 109 | 已配置但未观察到的规则保留并显示 | 规则不会因一次扫描没扫到就消失 | `retainConfiguredCandidates` | CandidateGrouping.kt:167-206 | 部分 |
| 110 | 「查看未匹配的已选规则」快捷入口 | 一键跳到只看未匹配的已选规则 | `rules_view_unmatched` | MainTabs.kt:483-489 | 否 |
| 111 | 失效规则管理（完整扫描后移除） | 完整扫描后批量移除已失效的旧规则 | `vm.removeStaleRules`、`StaleRuleManagement` | SurfaceCleanupSettings.kt:471-580 | 否 |

## 十四、空状态

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 112 | 空状态：扫描失败 | 告知扫描失败并提示重试 | `rules_empty_scan_failed` | MainTabs.kt:632-660 | 覆盖 |
| 113 | 空状态：尚未扫描 | 告知还没扫过、需刷新或查权限 | `rules_empty_unscanned` | MainTabs.kt:632-660 | 覆盖 |
| 114 | 空状态：筛选后无匹配 | 告知是筛选条件导致空列表 | `rules_empty_filtered` | MainTabs.kt:632-660 | 覆盖 |
| 115 | 空状态：无匹配组件 | 通用无结果说明 | `no_matching_components` | MainTabs.kt:632-660 | 覆盖 |
| 116 | 空状态：运行时观察记录为空（Direct Share/Shortcut） | 引导先去触发一次再刷新 | `observed_entry_empty_help` | MainTabs.kt:632-660 | 否 |
| 117 | 空状态「清除搜索和筛选」按钮 | 一键恢复全量列表 | `rules_empty_clear_filters` | MainTabs.kt:646-656 | 覆盖 |
| 118 | 空状态：某 App 无可用入口 | 该 App 面板里说明没有可管理入口 | `v2b_entry_empty` | 无（V2 新增） | 覆盖 |
| 119 | 空状态：某 App 无可用组件/表面 | 组件/表面维度为空时说明 | `v2b_component_empty`、`v2b_surface_empty` | 无（V2 新增） | 覆盖 |

## 十五、帮助文本

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 120 | 帮助折叠区（帮助按钮展开/收起） | 打开/收起入口清理说明 | `WorkspaceListActions` 帮助按钮 | MainTabs.kt:459-461；WorkspaceCommon.kt:391-398 | 否 |
| 121 | 通用入口清理帮助文本 | 说明三种清理方式与保存机制 | `entry_rules_general_help` | MainTabs.kt:466-469 | 否 |
| 122 | 分类级帮助文本（每 kind 一段） | 说明该分类过滤什么、不会改什么 | `intent_desc_*` 系列 | MainTabs.kt:466-470 | 否 |
| 123 | 系统入口安全提示 | 说明系统/特权 UID 查询不受规则影响 | `entry_system_safety_note` | MainTabs.kt:471-476 | 否 |
| 124 | 系统预览说明文本 | 解释预览与真实系统界面的差异 | `system_preview_explanation` | MainTabs.kt:462-466 | 否 |
| 125 | 帮助默认展开设置 | 让帮助区默认就是展开的 | `openHelpByDefault` | ListSettings.kt:152-159 | 否 |

## 十六、全局与其他

| # | 功能名 | 作用 | 数据来源 | 旧 UI 承载位置 | V2 覆盖 |
|---|---|---|---|---|---|
| 126 | 入口/组件模式切换 | 在入口清理与组件清理之间切换 | `ClassicCleanupTabs` | ClassicListLayout.kt:26-105；MainTabs.kt:356-362 | 覆盖 |
| 127 | 顶栏工具栏（空间切换/搜索/刷新/更多） | 全局操作入口 | `MainToolbar` | MainControls.kt:70-155 | 部分 |
| 128 | 刷新候选（强制全量扫描） | 重新扫描候选列表 | `vm.refresh(forceCatalog=true)` | MainControls.kt:113-115 | 覆盖 |
| 129 | 多空间切换 | 切换 Android 用户/工作空间查看各自规则 | `vm.selectSpace` | MainControls.kt:100-112；GlobalDrawer.kt:188-259 | 部分 |
| 130 | 备份/恢复（导出/恢复 JSON） | 把规则导出成 JSON 或从 JSON 恢复 | `vm.exportJson`、`importJson`、`previewImportJson` | MainControls.kt:124-133；GlobalDrawer.kt:150-155 | 否 |
| 131 | 首次 App 自动展开 | 打开页面自动展开第一个 App | `expandFirstApp` | MainTabs.kt:269-275 | 否 |
| 132 | 扫描详情查看 | 查看最近一次扫描的原始报告 | `vm.lastScanDetails` | MainViewModel.kt:181 | 否 |

## 统计

| 项 | 数量 | 占比 |
|---|---|---|
| 功能总数 | **132** | 100% |
| 已被 V2 覆盖 | **34** | 25.8% |
| 部分覆盖（有骨架/缺交互） | **17** | 12.9% |
| 未覆盖 | **81** | 61.4% |

按域看未覆盖最严重的部分：锁定（7/7 全否）、预览（8/8 全否）、浏览器域名（5/5 全否）、MIME 分域（6/6 全否）、规则来源（4/4 全否）、帮助文本（6/6 全否）、清理方式（8/9 否）。

V2 新增但旧 UI 没有的 7 项：App 卡片统计、折叠/展开完整类名、未识别入口标记与命名、跨维度全局搜索、分组级三态选择、长按 App 多选、影响预览对话框、App 无入口空状态、App 无组件/表面空状态。

---

<!-- settings -->

以下是只读调研结果（未修改任何文件，未运行 gradle）。

## 一、现状基线（判断「V2 覆盖」的依据）

`app/src/main/java/com/yagay/ListCleaner/ui/v2/` 现有 13 个文件；`MainActivity.kt` 实际只接线了：

- `AppListScreen`（首页/应用列表）、`AppControlPanel` + `EntryDimension`/`ComponentDimension`/`SurfaceDimension`、`GlobalDrawer`、`PriorityScreen`、`DiagnosticScreen`、`SearchOverlay`、`ImpactPreviewDialog`、`V2Scaffold`（顶栏状态点 + 待应用条）。
- `GlobalDrawer` 的 8 个抽屉项中，`MainActivity.kt:375-386` 只处理 `PRIORITY`、`DIAGNOSTIC`、`APPEARANCE` 三个；`PINNED`/`SURFACES`/`SPACES`/`BACKUP`/`ABOUT` 落入 `else -> Unit`（点击无反应）。`APPEARANCE` 也只是直接切换 `LIGHT/DARK`，不进入外观页。
- `UndoBar`（`SelectionOverlay.kt:118`）已实现但从未被组合；`onToggleRecording`（`DiagnosticScreen.kt:421`）未传；`onExport` 在 `MainActivity.kt:278-281` 写入 `Uri.EMPTY`；`applyPriorityDraft` 的返回值被丢弃（`MainActivity.kt:258-263`）；`refreshComponents()` 未在任何 V2 路径被调用；`ScopeScreen.kt` 文件仍存在但已无调用方。

判定口径：**覆盖**=V2 有对应 UI 且能操作并落到真实数据/回调；**部分**=有骨架/控件但缺交互、未接线或行为不完整；**否**=V2 完全没有。

---

## 二、完整功能清单

### A. 设置 · 外观与主题

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 1 | 设置·外观与主题 | 明暗模式（跟随系统/浅色/深色） | 选择应用明暗主题，仅影响外观 | `UiColorMode`、`UiAppearanceStore.readColorMode/writeColorMode`（`ui/UiAppearance.kt:20-49`） | `/tmp/ui_backup/AppearanceSettings.kt:34-46`；`MainActivity.kt:72-89` | 部分（仅抽屉项直接切 LIGHT/DARK，无三选一、无当前值显示、无系统跟随入口：`MainActivity.kt:382-384`） |
| 2 | 设置·外观与主题 | 主题主色（跟随系统/蓝/绿/紫/自定义） | 选择强调色家族 | `UiPreferences.accent`、`UiAccent`、`themeColorScheme`（`UiPreferences.kt:22,75`；`UiAppearance.kt:55-91`） | `/tmp/ui_backup/AppearanceSettings.kt:47-56` | 否 |
| 3 | 设置·外观与主题 | 自定义强调色输入与应用 | 输入 `#RRGGBB` 并应用为自定义主色 | `UiPreferences.customAccentHex`、`isHexColor`、`UiColorOverrides.normalizedAccent`（`UiPreferences.kt:41,69`） | `/tmp/ui_backup/AppearanceSettings.kt:57-84` | 否 |
| 4 | 设置·外观与主题 | 调色板角色编辑器（浅色/深色 × 9 角色 × RGB 滑块，应用/恢复默认/取消） | 逐角色覆盖调色板颜色 | `UiPreferences.colorOverrides`、`colorRoleTitles`（`ColorRoleCatalog.kt:9-19`）、`UiColorOverrides`（`UiPreferences.kt:48-70`） | `/tmp/ui_backup/AppearanceSettings.kt:94-114, 168-178, 256-338` | 否 |
| 5 | 设置·外观与主题 | 界面密度（紧凑/标准/宽松） | 缩放页面间距与行高 | `UiPreferences.density`、`UiDensity`；`MaterialUiTokens.density`（`MaterialDesignSystem.kt:39-45`） | `/tmp/ui_backup/AppearanceSettings.kt:85-92` | 否（V2 令牌为硬编码 `V2Theme`/`V2bTokens`/`V2cTokens`，不读 density） |
| 6 | 设置·外观与主题 | 应用图标大小滑块（28–56） | 调整应用图标显示尺寸 | `UiPreferences.appIconSize`；`MaterialUiTokens.appIconSize`（`MaterialDesignSystem.kt:56-57`） | `/tmp/ui_backup/AppearanceSettings.kt:116-118` | 否 |
| 7 | 设置·外观与主题 | 全局界面间距滑块（70–150%） | 全局间距缩放 | `UiPreferences.layoutSpacingPercent`；`MaterialUiTokens.density`（`MaterialDesignSystem.kt:43`） | `/tmp/ui_backup/AppearanceSettings.kt:119-121` | 否 |
| 8 | 设置·外观与主题 | 应用名称行数（1/2/3） | 控制列表名称最多显示行数 | `UiPreferences.appTitleLines` | `/tmp/ui_backup/AppearanceSettings.kt:124-127` | 否 |
| 9 | 设置·外观与主题 | 副标题行数（1/2/3） | 控制副标题最多显示行数 | `UiPreferences.appSubtitleLines` | `/tmp/ui_backup/AppearanceSettings.kt:128-131` | 否 |
| 10 | 设置·外观与主题 | 显示应用图标开关 | 列表是否显示应用图标 | `UiPreferences.showAppIcons` | `/tmp/ui_backup/AppearanceSettings.kt:132-138` | 否（`AppCard.kt:76` 恒显示图标） |
| 11 | 设置·外观与主题 | 外观修改说明提示 | 说明改动即时生效、触控区仍 ≥48dp | 字符串 `settings_appearance_help` | `/tmp/ui_backup/AppearanceSettings.kt:139` | 否 |
| 12 | 设置·外观与主题 | 应用语言（跳系统应用语言设置） | 打开系统语言/应用详情设置页 | `Settings.ACTION_APP_LOCALE_SETTINGS`（`AppearanceSettings.kt:151-155`） | `/tmp/ui_backup/AppearanceSettings.kt:144-165` | 否 |

### B. 设置 · 列表与显示

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 13 | 设置·列表与显示 | 启动默认页面（表面/清理/排序/设置） | 决定启动时默认进入的页面 | `UiPreferences.startPage`、`UiStartPage`、`UiPreferencesStore.upgradedStartPage`（`UiPreferences.kt:23,203-207`） | `/tmp/ui_backup/ListSettings.kt:33-41` | 否（V2 固定进 AppListScreen） |
| 14 | 设置·列表与显示 | 默认应用排序（已选优先/名称/包名） | 列表默认排序方式 | `UiPreferences.appSort`、`UiAppSort`；`filterAppGroups(...)` | `/tmp/ui_backup/ListSettings.kt:42-49` | 部分（`AppListScreen.kt:73-76,414-459` 有本地排序，但选项为 NAME/RULE_COUNT 且不读不写 `appSort`） |
| 15 | 设置·列表与显示 | 默认列表筛选（全部/未选/已选/已锁定） | 列表默认筛选条件 | `UiPreferences.defaultFilter`、`UiFilter` | `/tmp/ui_backup/ListSettings.kt:50-58` | 部分（`AppListScreen.kt:104-121,376-401` 有 ALL/HIDDEN/VISIBLE(+LOCKED)，本地状态不持久化、语义为「已隐藏/未隐藏」而非「已选/未选」） |
| 16 | 设置·列表与显示 | 默认应用分类（全部/用户/系统） | 默认系统应用/用户应用范围 | `UiPreferences.defaultAppType`、`AppTypeFilter`、`upgradedDefaultAppType`（`UiPreferences.kt:210-211`） | `/tmp/ui_backup/ListSettings.kt:59-67` | 否 |
| 17 | 设置·列表与显示 | 候选来源筛选（全部/Hook 实时/后台主动/历史） | 限定候选来源 | `UiPreferences.candidateSource`、`UiCandidateSource`；`CandidateGrouping.kt:48-49` | `/tmp/ui_backup/ListSettings.kt:69-77` | 否 |
| 18 | 设置·列表与显示 | 显示历史分享目标开关 | 是否展示历史捕获但本次未出现的候选 | `UiPreferences.showShortcutHistory`；`CandidateGrouping.kt:40` | `/tmp/ui_backup/ListSettings.kt:78-86` | 否 |
| 19 | 设置·列表与显示 | 历史显示期限（不限/7/30/90 天） | 限制历史候选显示时长 | `UiPreferences.historyVisibilityDays`；`CandidateGrouping.kt:41` | `/tmp/ui_backup/ListSettings.kt:87-93` | 否 |
| 20 | 设置·列表与显示 | 组件页面默认视图（分类首页/所有组件） | 组件页默认展开方式 | `UiPreferences.componentStart`、`UiComponentStart` | `/tmp/ui_backup/ListSettings.kt:95-101` | 否 |
| 21 | 设置·列表与显示 | 默认预览测试内容（系统/文字/图片/PDF/上次） | 系统预览对话框默认场景 | `UiPreferences.probeDefaultScenario`、`initialProbeScenario`（`UiPreferences.kt:364-377`） | `/tmp/ui_backup/ListSettings.kt:102-110` | 否 |
| 22 | 设置·列表与显示 | 显示应用包名开关 | 列表行是否显示包名 | `UiPreferences.showPackageNames`；`WorkspaceAppRow.kt:190` | `/tmp/ui_backup/ListSettings.kt:116-122` | 部分（`AppCard.kt:99-105` 恒显示包名，无开关） |
| 23 | 设置·列表与显示 | 默认展开第一个应用 | 进入列表自动展开首个应用 | `UiPreferences.expandFirstApp`；`MainTabs.kt:288-293` | `/tmp/ui_backup/ListSettings.kt:123-129` | 否 |
| 24 | 设置·列表与显示 | 分别记住各页面搜索内容 | 各页面独立记忆搜索词 | `UiPreferences.rememberPageSearch`；`MainViewModel.kt:816`（旧）、`UiPreferences.kt:380-384` | `/tmp/ui_backup/ListSettings.kt:130-136` | 否 |
| 25 | 设置·列表与显示 | 开始拖动时震动 | 长按拖拽时触感反馈 | `UiPreferences.dragHaptics`；`PriorityDialog.kt:585`、`RootTileOrderEditor.kt:373` | `/tmp/ui_backup/ListSettings.kt:137-143` | 否（V2 优先级用上下按钮，无拖拽） |
| 26 | 设置·列表与显示 | 记住上次使用的筛选 | 持久化筛选与用户/系统分类 | `UiPreferences.rememberFilters`、`initialFilter/initialAppType/rememberFilter/rememberAppType`（`UiPreferences.kt:386-423`） | `/tmp/ui_backup/ListSettings.kt:144-151` | 否 |
| 27 | 设置·列表与显示 | 默认展开功能说明 | 首次进入规则/排序页展开帮助 | `UiPreferences.openHelpByDefault`；`MainTabs.kt:68,461`、`PriorityDialog.kt:98` | `/tmp/ui_backup/ListSettings.kt:152-159` | 否 |
| 28 | 设置·列表与显示 | 默认行为说明提示 | 说明启动页/筛选生效时机 | 字符串 `settings_defaults_help` | `/tmp/ui_backup/ListSettings.kt:160` | 否 |

### C. 设置 · 扫描与刷新

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 29 | 设置·扫描与刷新 | 组件自动扫描方式（智能/仅手动/每次进入） | 决定 Root 组件扫描触发策略 | `UiPreferences.scanMode`、`UiScanMode`；`ComponentScanRefreshPolicy.shouldRefresh`（`ComponentScanRefreshPolicy.kt:23-40`）、`RootComponentsController.kt:129` | `/tmp/ui_backup/ScanSettings.kt:35-43` | 否 |
| 30 | 设置·扫描与刷新 | 扫描缓存时间（1–60 分钟） | 智能模式下的缓存有效期 | `UiPreferences.scanCacheMinutes`；`RootComponentsController.kt:130` | `/tmp/ui_backup/ScanSettings.kt:44-47` | 否 |
| 31 | 设置·扫描与刷新 | 扫描失败重试间隔（10–180 秒） | 失败后重试冷却时间 | `UiPreferences.scanRetrySeconds`；`RootComponentsController.kt:131` | `/tmp/ui_backup/ScanSettings.kt:48-50` | 否 |
| 32 | 设置·扫描与刷新 | 组件修改后刷新方式（仅刷新修改项/完整重扫） | 变更后的刷新粒度 | `UiPreferences.componentRefresh`、`UiComponentRefresh`；`RootComponentsController.kt:383` | `/tmp/ui_backup/ScanSettings.kt:51-58` | 否 |
| 33 | 设置·扫描与刷新 | Root 扫描说明提示 | 说明上述设置主要用于 Root 组件扫描 | 字符串 `lc_root_scan_note` | `/tmp/ui_backup/ScanSettings.kt:58` | 否 |
| 34 | 设置·扫描与刷新 | 扫描 Root 组件（立即扫描） | 手动触发 Root 组件扫描 | `MainViewModel.refreshComponents()`（`MainViewModel.kt:180`）→ `RootComponentsController.refresh()` | `/tmp/ui_backup/ScanSettings.kt:59-63` | 否（V2 无任何路径调用 `refreshComponents`） |
| 35 | 设置·扫描与刷新 | 后台主动扫描模式（扫描时自动/仅手动/关闭） | 主动读取 ShortcutService 的触发策略 | `UiPreferences.proactiveScanMode`、`UiProactiveScanMode`；`CandidateController.kt:242,346` | `/tmp/ui_backup/ScanSettings.kt:65-77` | 否 |
| 36 | 设置·扫描与刷新 | Direct Share 候选开关 | 是否主动读取带类别快捷方式 | `UiPreferences.proactiveDirectShare`；`CandidateController.kt:242,351` | `/tmp/ui_backup/ScanSettings.kt:78-86` | 否 |
| 37 | 设置·扫描与刷新 | 快捷方式项目候选开关 | 是否列出匹配分享应用的快捷方式 | `UiPreferences.proactiveShortcutItems`；`CandidateController.kt:352` | `/tmp/ui_backup/ScanSettings.kt:87-96` | 否 |
| 38 | 设置·扫描与刷新 | 主动扫描成功结果缓存时间（1–60 分钟） | 主动扫描结果缓存 | `UiPreferences.proactiveCacheMinutes`；`CandidateController.kt:353` | `/tmp/ui_backup/ScanSettings.kt:97-106` | 否 |
| 39 | 设置·扫描与刷新 | 立即扫描快捷方式候选 | 手动触发主动候选扫描 | `MainViewModel.refresh(forceCatalog=true, manualProactive=true)` | `/tmp/ui_backup/ScanSettings.kt:107-111` | 否 |
| 40 | 设置·扫描与刷新 | 后台扫描 App Link 域名开关 | 关闭后不自动做域名深度发现 | `UiPreferences.appLinkEnrichment`；`CandidateController.kt:204` | `/tmp/ui_backup/ScanSettings.kt:115-122` | 否 |
| 41 | 设置·扫描与刷新 | 扫描全部已启用分类 | 一次刷新 Entry + Root 全部 | `MainViewModel.refreshAllCategories()`（`MainViewModel.kt:183-186`） | `/tmp/ui_backup/ScanSettings.kt:124-127` | 否 |
| 42 | 设置·扫描与刷新 | 查看上次扫描明细 | 展开显示最近扫描报告尾部 | `MainViewModel.lastScanDetails()`（`MainViewModel.kt:181`） | `/tmp/ui_backup/ScanSettings.kt:128-134` | 否（`MainActivity.kt:280` 仅在全量导出分支调用其返回值，未展示） |

### D. 设置 · 清理与兼容

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 43 | 设置·清理与兼容 | 运行状态 / 同步状态展示 | 显示 `syncStatus` 与同步说明 | `MainState.syncStatus`；`app.syncStatus` | `/tmp/ui_backup/SettingsSections.kt:22-28` | 部分（`DiagnosticScreen` 显示 confirmed/injected，顶栏 `ModuleHealthDot` 显示状态；`syncStatus` 文本未展示） |
| 44 | 设置·清理与兼容 | 刷新运行状态（重新检测作用域+同步） | 重新探测宿主并同步配置 | `MainViewModel.refreshModuleStatus()`（`MainViewModel.kt:529-531`）→ `ModuleRuntimeController.refreshDetection` | `/tmp/ui_backup/SettingsSections.kt:25-27, 174-177` | 覆盖（`DiagnosticScreen` refresh 按钮；`MainActivity.kt:282` 已接线） |
| 45 | 设置·清理与兼容 | 应用隐藏列表入口 + 说明 + 警告 | 打开来源应用包级隐藏兼容配置 | `MainViewModel.setHiddenFromApps`（`MainViewModel.kt:519-521`）；`app.rules.hiddenFromApps` | `/tmp/ui_backup/SettingsSections.kt:30-36`；`SettingsNavigation.kt:73-76` | 否 |
| 46 | 设置·清理与兼容 | 应用隐藏列表选择器（来源应用勾选、命中分类多选、搜索、显示系统开关） | 选择哪些来源应用参与包级隐藏、哪些规则分类可贡献目标 | `rules.visibilityScopes`、`rules.setVisibilityScopes`；`VisibilityScope` | `/tmp/ui_backup/AppScopePicker.kt:57-177` | 否 |
| 47 | 设置·清理与兼容 | 模块状态行（连接/旧 Hook/需关注/部分作用域/已加载 + 展开查看） | 汇总 LSPosed 状态并跳转作用域详情 | `ModuleStatus`（`ModuleRuntimeController.kt:29-61`） | `/tmp/ui_backup/SettingsSections.kt:37-39`；`/tmp/ui_backup/MainControls.kt:240-276` | 部分（顶栏状态点 + 诊断页模块状态卡；无「展开查看」与作用域详情入口） |
| 48 | 设置·清理与兼容 | 运行面板：运行能力三行 + 恢复远程配置 + 重置并暂停过滤 + 检查 Hook 版本 | 展示过滤/排序/可见性能力状态，处理配置缺失/损坏恢复，检查 Hook 代际 | `runtimeCapabilities`（`RuntimeCapabilities.kt:33-99`）、`MainViewModel.resolveRecovery`（`MainViewModel.kt:536-543`）、`applyModuleUpdate`（`545-549`）、`ModuleRuntimeController.applyUpdate` | `/tmp/ui_backup/RuntimePanel.kt:13-99` | 否 |

### E. 设置 · 数据与维护（备份与恢复）

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 49 | 备份与恢复 | 导出 JSON（选择空间 + 是否含 Root 参考记录） | 选择 1..N 个 Android 用户空间导出备份，可选含 Root 禁用参考 | `MainViewModel.exportSpacesJson`（`MainViewModel.kt:816-826`）；`RuleRepository.exportSpaces`（`RuleRepository.kt:755-772`）；`PersistentComponentStore.disabledKeys` | `/tmp/ui_backup/SettingsSections.kt:48-52`；`/tmp/ui_backup/SpaceBackupDialogs.kt:18-67`；`/tmp/ui_backup/MainActivity.kt:249-265, 291-302` | 否 |
| 50 | 备份与恢复 | 从 JSON 恢复（文件选择 + 读取上限 + 解析检查） | 选择备份文件并解析为 `SpaceBackupInspection` | `MainViewModel.inspectSpaceBackup`（`MainViewModel.kt:811-814`）；`RuleRepository.inspectSpaces`（`RuleRepository.kt:822-836`） | `/tmp/ui_backup/SettingsSections.kt:53-55`；`/tmp/ui_backup/MainActivity.kt:266-282` | 否 |
| 51 | 备份与恢复 | 导入映射预览（来源→目标逐项映射、重复目标校验、跳过空间、旧版单空间预映射） | 显式选择来源备份对应目标空间，防止覆盖错位 | `defaultSpaceImportMapping`（`BackupAndPinnedPolicy.kt:13-22`）；`MultiSpaceBackup.mapped`（`MultiSpaceBackup.kt:46-56`） | `/tmp/ui_backup/SpaceBackupDialogs.kt:77-83, 91-177` | 否 |
| 52 | 备份与恢复 | 差异预览（备份版本/规则总数/新增/移除条数确认） | 导入前展示与当前规则的差异并二次确认 | `MainViewModel.previewImportJson`（`MainViewModel.kt:849-853`）；`RuleRepository.previewImportJson`（`RuleRepository.kt:921-936`）；`BackupImportPreview` | 无旧 UI 承载（`backup_import_confirm_*` 字符串存在但未接线；`previewImportJson` 仅数据层） | 否 |
| 53 | 备份与恢复 | 恢复撤销（checkpoint + Snackbar 撤销 + 撤销完成提示） | 导入后一键回滚到导入前全部空间配置 | `MainViewModel.backupCheckpoint/restoreBackupCheckpoint`（`MainViewModel.kt:840-847`）；`RuleRepository.createSpaceCheckpoint/restoreSpaceCheckpoint` | `/tmp/ui_backup/MainActivity.kt:176-189` | 否 |
| 54 | 备份与恢复 | 重置界面设置（确认对话框 + 恢复默认 + 明暗回 SYSTEM） | 清空 UI 偏好，不动规则/锁定/排序 | `UiPreferencesStore.reset`（`UiPreferences.kt:556-559`） | `/tmp/ui_backup/SettingsSections.kt:57-60`；`/tmp/ui_backup/SettingsReset.kt:29-53` | 否 |

### F. 设置 · 高级与诊断

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 55 | 诊断 | 多空间日志录制（开始/停止、忙态、错误提示、录制中提示、导出说明） | Root 下录制所有用户空间 logcat，用于跨空间排查 | `RootLogRecorder.start/stop/isRecording`（`RootLogRecorder.kt:184-206`） | `/tmp/ui_backup/SettingsSections.kt:84-111` | 部分（`DiagnosticScreen.kt:420-421, 606-626` 有开关行，但 `MainActivity.kt:268-284` 未传 `onToggleRecording`，开关永不渲染） |
| 56 | 诊断 | 诊断导出隐私级别开关（简要/完整） | 选择诊断包是否含未脱敏日志 | `UiPreferences.diagnosticsLevel`、`UiDiagnosticsLevel`；`DiagnosticCollector.collect(... level)`（`DiagnosticCollector.kt:31-34,50,100`） | `/tmp/ui_backup/SettingsSections.kt:112-124` | 部分（`DiagnosticScreen.kt:630-656` 以两个按钮表达简要/完整，但未持久化级别） |
| 57 | 诊断 | 诊断模式开关 + 启用说明 | 记录查询分类/规则/跳过原因 | `MainViewModel.setDiagnosticMode`（`MainViewModel.kt:480-483`）；`app.rules.diagnosticMode` | `/tmp/ui_backup/SettingsSections.kt:138-147` | 覆盖（`DiagnosticScreen.kt:600-605`；`MainActivity.kt:277` 已接线） |
| 58 | 诊断 | 诊断工具：扫描免责说明 + 用实际文件预览最终打开方式 + 检查状态显示 | 选择文件后预览实际最终打开方式与候选明细 | `MainViewModel.inspectFile`（`MainViewModel.kt:189`）→ `DiagnosticController.inspectFile`（`DiagnosticController.kt:40-94`） | `/tmp/ui_backup/SettingsSections.kt:149-159`；`/tmp/ui_backup/MainActivity.kt:287-289` | 否 |
| 59 | 诊断 | 详细运行信息（ACK 状态 + 三计数 + 说明 + 刷新） | 展示 system_server 确认状态与命中计数 | `MainState.runtime`（`RuntimeStatus.ready/queryHits/visibilityHits/orderingHits`） | `/tmp/ui_backup/SettingsSections.kt:161-178` | 覆盖（`DiagnosticScreen.kt:463-467, 554-569`；`MainActivity.kt:269-275` 已接线） |

### G. 设置 · 应用信息

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 60 | 设置·应用信息 | 应用信息（名称/版本/开发者） | 展示版本号与开发者 | `BuildConfig.VERSION_NAME/VERSION_CODE` | `/tmp/ui_backup/SettingsAbout.kt:17-28` | 否（抽屉 ABOUT 无响应：`MainActivity.kt:385`） |
| 61 | 设置·应用信息 | 项目与支持链接（GitHub 主页/Releases/Issues/Telegram） | 跳转外部链接 | `LocalUriHandler.openUri` | `/tmp/ui_backup/SettingsAbout.kt:29-61` | 否 |

### H. 多用户空间

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 62 | 多用户空间 | 空间列表（本机用户 + 工作资料/多用户枚举） | 枚举所有 Android 用户/工作空间 | `UserSpaceManager.refresh()`（`UserSpaceManager.kt:67-102`：`UserManager.userProfiles` + `cmd user list`） | 无独立页面；`/tmp/ui_backup/MainControls.kt:103-129`（顶栏空间菜单） | 否（抽屉 `SPACES` 无响应；`GlobalDrawer.kt:188-232` 只显示当前空间名） |
| 63 | 多用户空间 | 空间切换 | 切换后整棵数据源切到该用户空间 | `MainViewModel.selectSpace`（`MainViewModel.kt:103-141`）、`adoptSpace`、`UserSpaceManager.select`（`UserSpaceManager.kt:104-112`） | `/tmp/ui_backup/MainControls.kt:103-130`；`/tmp/ui_backup/MainActivity.kt:436-443` | 部分（`GlobalDrawer` 展示当前空间但无切换控件） |
| 64 | 多用户空间 | 空间扫描状态（本地/加载中/就绪/失败 + 未验证提示） | 远端空间包扫描进度与失败提示 | `SpacePackageScanState`、`UserSpaceManager.scanState`（`UserSpaceManager.kt:18,36-37,39-65`）；`MainViewModel.spaceScanState`（`MainViewModel.kt:84`） | 旧代码收集但未渲染：`/tmp/ui_backup/MainTabs.kt:54`；字符串 `space_scan_incomplete` | 否 |
| 65 | 多用户空间 | 每个空间独立配置（规则/模式/优先级/表面/可见性） | 规则与优先级等按用户空间分别存储 | `RuleRepository.switchSpace/activeUser/storedSpaces`、`setSurfaceFiltersForSpace`（`MainViewModel.kt:489-497`）、`applyModesForSpace`（`500-509`） | 隐含于各编辑页（`MainTabs.kt:63,111,145`；`SurfaceManagementTab.kt:55,199`） | 部分（空间切换不可达，故独立配置在 V2 无法操作） |
| 66 | 多用户空间 | 空间切换时的状态清理（清空搜索/筛选/候选/锁定缓存） | 防止上一空间搜索与候选泄漏到新空间 | `MainViewModel.adoptSpace`（`MainViewModel.kt:115-125`）、`CandidateController.clearForSpaceChange`、`BulkLockStore.notifySpaceChanged` | 无 UI 承载（逻辑层） | 部分（V2 无空间切换入口） |

### I. LSPosed 作用域

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 67 | LSPosed 作用域 | 检测到的宿主列表 + 手动宿主警告 + android 系统说明 | 列出 Resolver 宿主包名/类名/进程/场景与风险说明 | `ModuleStatus.detection`（`ScopeDetection`、`ResolverScopeDetector.detect`） | `/tmp/ui_backup/ScopeScreen.kt:32-49` | 否 |
| 68 | LSPosed 作用域 | 仅检测到已安装、未确认宿主的候选列表 | 提示存在未确认宿主 | `ScopeDetection.installedCandidates` | `/tmp/ui_backup/ScopeScreen.kt:50-53` | 否 |
| 69 | LSPosed 作用域 | 部分授权警告（缺失推荐作用域清单） | 提示尚未授权的作用域 | `ModuleStatus.missingScope`（`ModuleRuntimeController.kt:42`） | `/tmp/ui_backup/ScopeScreen.kt:54-63` | 否 |
| 70 | LSPosed 作用域 | 已授权范围 + 未读取到授权 + 额外授权 | 展示已授予与额外保留的作用域 | `ModuleStatus.grantedScope/extraScope/scopeKnown`（`ModuleRuntimeController.kt:34,37,43`） | `/tmp/ui_backup/ScopeScreen.kt:64-71` | 否 |
| 71 | LSPosed 作用域 | 运行目标列表及状态（UP_TO_DATE/STALE/RELOADING/FAILED） | 展示各进程加载的模块版本 | `ModuleStatus.runningTargets`、`RunningTargetStatus`（`ModuleRuntimeController.kt:27,112-114`） | `/tmp/ui_backup/ScopeScreen.kt:72-83` | 否 |
| 72 | LSPosed 作用域 | 运行警告 + 检测警告 + message/error | 展示作用域探测警告与请求结果/错误 | `ModuleStatus.message/error/detection.warnings` | `/tmp/ui_backup/ScopeScreen.kt:84-87` | 否 |
| 73 | LSPosed 作用域 | 重新检测 | 重跑宿主探测与状态读取 | `vm.refreshModuleStatus()` | `/tmp/ui_backup/ScopeScreen.kt:88` | 覆盖（`DiagnosticScreen` refresh，`MainActivity.kt:282`） |
| 74 | LSPosed 作用域 | 申请缺失作用域（按状态显示按钮文案） | 通过 LSPosed 服务申请缺失作用域 | `MainViewModel.requestScope()`（`MainViewModel.kt:905`）→ `ModuleRuntimeController.requestScope`（`232-303`） | `/tmp/ui_backup/ScopeScreen.kt:92-106` | 否（V2 无调用 `vm.requestScope()` 的路径） |
| 75 | LSPosed 作用域 | 高级配置提示（到 LSPosed 手动管理） | 指导手动核查作用域 | 字符串 `scope_advanced` | `/tmp/ui_backup/ScopeScreen.kt:89` | 否 |
| 76 | LSPosed 作用域 | 旧 Hook 重启提示对话框（跳到状态页） | 检测到 `outdated` 时提醒重启 | `ModuleStatus.outdated`（`ModuleRuntimeController.kt:53-60`）；字符串 `restart_required_*` | `/tmp/ui_backup/MainActivity.kt:145-167` | 否 |

### J. 诊断（独立视图，与设置项交叉但单列）

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 77 | 诊断 | 模块状态卡（注入/版本匹配/版本详情/已确认） | 判断是否注入、版本是否与 hook 兼容、配置是否被确认 | `ModuleStatus`、`BuildConfig.HOOK_COMPAT_VERSION_CODE`；`MainActivity.kt:269-275` | `/tmp/ui_backup/SettingsSections.kt:37-39`；`/tmp/ui_backup/MainControls.kt:240-276` | 覆盖（`DiagnosticScreen.kt:453-459, 490-526`） |
| 78 | 诊断 | 未确认警告卡 | 未确认时提示重启或检查系统框架作用域 | `state.runtime.ready`；字符串 `v2c_diagnostic_unconfirmed_*` | `/tmp/ui_backup/SettingsSections.kt:168-169`；`RuntimePanel.kt:50-52` | 覆盖（`DiagnosticScreen.kt:460-462, 528-552`） |
| 79 | 诊断 | 运行指标卡（Intent 查询/可见性过滤/排序改写） | 展示三类命中计数与解读说明 | `state.runtime.queryHits/visibilityHits/orderingHits` | `/tmp/ui_backup/SettingsSections.kt:170-173` | 覆盖（`DiagnosticScreen.kt:463-467, 554-589`） |
| 80 | 诊断 | 诊断模式开关（含说明） | 开启诊断记录 | `vm.setDiagnosticMode` | `/tmp/ui_backup/SettingsSections.kt:138-147` | 覆盖（`DiagnosticScreen.kt:600-605`） |
| 81 | 诊断 | 多空间日志录制开关 + 状态文案 + 导出位置说明 | 录制所有用户日志并提示纳入完整诊断包 | `RootLogRecorder`；`DiagnosticCollector.kt:100` | `/tmp/ui_backup/SettingsSections.kt:84-111` | 部分（组件已就绪，`MainActivity` 未接线） |
| 82 | 诊断 | 导出简要诊断包 / 导出完整诊断包 | 生成 ZIP 诊断包（简要脱敏 / 完整未脱敏） | `DiagnosticController.exportDiagnostics`（`DiagnosticController.kt:96-139`）；`MainActivity.kt:283-286` 旧 CreateDocument launcher | `/tmp/ui_backup/SettingsSections.kt:112-136`；`/tmp/ui_backup/MainActivity.kt:283-286, 400-403` | 部分（`DiagnosticScreen.kt:630-656` 按钮存在，但 `MainActivity.kt:278-281` 写 `Uri.EMPTY` 且未启动文件选择器，实际导出不可用） |
| 83 | 诊断 | 预览最终打开方式（选择实际文件） | 用真实文件预览最终打开方式与候选排名 | `vm.inspectFile(uri)` → `DiagnosticController.inspectFile` | `/tmp/ui_backup/SettingsSections.kt:149-159`；`/tmp/ui_backup/MainActivity.kt:287-289` | 否 |
| 84 | 诊断 | 文件检查状态显示（检查中/结果文本） | 展示文件预览结果 | `DiagnosticController.fileCheckStatus/checkingFile`（`DiagnosticController.kt:28-31`） | `/tmp/ui_backup/SettingsSections.kt:156-159` | 否 |
| 85 | 诊断 | 刷新运行状态 | 重新检测并同步 | `vm.refreshModuleStatus()` | `/tmp/ui_backup/SettingsSections.kt:174-177` | 覆盖（`MainActivity.kt:282`） |
| 86 | 诊断 | 隐藏/显示技术详情折叠开关 | 控制运行信息展开/收起 | `showTechnical` 本地状态 | `/tmp/ui_backup/SettingsSections.kt:161-166` | 否（V2 指标常显，无折叠） |
| 87 | 诊断 | 完整诊断包隐私警告文案 | 提示未脱敏内容共享前自查 | 字符串 `v2c_diagnostic_export_full_warning` / `lc_diagnostics_full_help` | `/tmp/ui_backup/SettingsSections.kt:113-116` | 覆盖（`DiagnosticScreen.kt:650-654`） |

### K. 常用分类（Pinned）

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 88 | 常用分类 | 抽屉/首页入口 | 进入常用分类管理 | `DrawerItemId.PINNED`（`GlobalDrawer.kt:109,138-142`） | `/tmp/ui_backup/SurfaceManagementTab.kt:300-330` | 否（`MainActivity.kt:385` 落入 `else -> Unit`） |
| 89 | 常用分类 | 添加常用分类（多选对话框） | 勾选要固定的入口/组件分类 | `CategoryPinnedPickerDialog`（`/tmp/ui_backup/CategoryPinnedManager.kt:94-139`）；`updatePinnedFavorites`（`BackupAndPinnedPolicy.kt:25-30`） | `/tmp/ui_backup/CategoryPinnedManager.kt:94-139`；`/tmp/ui_backup/SurfaceManagementTab.kt:153-172, 323-328` | 否 |
| 90 | 常用分类 | 排序与移除常用分类（长按拖拽、X 移除、重置全部） | 管理常用分类顺序与成员 | `movePinnedCategory`（`ModesPolicy.kt:116-125`）、`CategoryPinnedManagerDialog`（`/tmp/ui_backup/CategoryPinnedManager.kt:143-213`） | `/tmp/ui_backup/CategoryPinnedManager.kt:143-213`；`/tmp/ui_backup/SurfaceManagementTab.kt:173-191, 351` | 否 |
| 91 | 常用分类 | 分类类型区分（入口 / 组件 / 受管表面） | 同一列表内混合两类并标注类型 | `CleanupCategoryId`（`PinnedCategoryModel.kt:23-27`）、`homeFavoriteKey`（`30-35`） | `/tmp/ui_backup/CleanupCategoryRegistry.kt:5-14`；`/tmp/ui_backup/SurfaceManagementTab.kt:157-162, 341-343` | 否 |
| 92 | 常用分类 | 首页常用分类展示（最多 4 项 + 展开全部 + 空态 + 剩余计数） | 快捷访问常用分类 | `homeFavoriteCategories`（`PinnedCategoryModel.kt:42-56`）；`expandedFavorites` | `/tmp/ui_backup/SurfaceManagementTab.kt:118-120, 300-361` | 否 |
| 93 | 常用分类 | 常用分类持久化（pinnedEntryKinds / pinnedRootKinds / homePinnedCategoryOrder / pinnedManagedSurfaces） | 持久化固定集合与跨类型顺序 | `UiPreferences`（`UiPreferences.kt:87-91`）、`updateHomeFavorites`（`PinnedCategoryModel.kt:59-78`） | `/tmp/ui_backup/SurfaceManagementTab.kt:164-169, 183-188` | 否 |

### L. 优先级

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 94 | 优先级 | kind 选择（SHARE / SHARE_MULTIPLE / OPEN / BROWSER / PROCESS_TEXT / GET_CONTENT） | 选择要编辑的优先级分类 | `priorityKinds`（`PriorityScreen.kt:56-63`）；`IntentKind.supportsPriorityEditing` | `/tmp/ui_backup/PriorityDialog.kt:82-90`（`HomeLayoutPolicy.sortableKinds`） | 覆盖（`PriorityScreen.kt:164-178`） |
| 95 | 优先级 | 排序（上移/下移；旧版长按拖拽） | 调整 App 出现顺序 | `onMove` → `MainActivity.kt:241-245`；旧版 `moveVisiblePriority/moveVisiblePriorityTo` | `/tmp/ui_backup/PriorityDialog.kt:560-610, 620-666` | 覆盖（上下按钮：`PriorityScreen.kt:278-291`；拖拽未实现） |
| 96 | 优先级 | 添加/固定 App（应用选择器） | 把 App 加入优先级列表 | `onAdd`（`PriorityScreen.kt:97-106, 141-151`）；`PriorityEditorController.pin`（`381-385`） | `/tmp/ui_backup/PriorityDialog.kt:540-556` | 覆盖（`AppPickerDialog`：`PriorityScreen.kt:304-363`） |
| 97 | 优先级 | 移除 App | 从优先级列表移除 | `onRemove`（`PriorityScreen.kt:292-298`）；`PriorityEditorController.remove`（`387-392`） | `/tmp/ui_backup/PriorityDialog.kt:540-556`（取消勾选） | 覆盖（`PriorityScreen.kt:292-298`） |
| 98 | 优先级 | 重置（含确认对话框） | 清空该分类的优先级顺序 | `onReset`（`PriorityScreen.kt:152-157`）；`PriorityEditorController.applyKindDraft` | `/tmp/ui_backup/PriorityDialog.kt:157-171, 248-256` | 部分（V2 无二次确认，且 `onReset` 仅清空本地 draft：`MainActivity.kt:248-251`） |
| 99 | 优先级 | 草稿应用/放弃（待应用条） | 先暂存顺序变更再统一提交 | `PendingChangesBar`（`PriorityDialog.kt:725-731`）；`orderDraft.stage/discard` | `/tmp/ui_backup/PriorityDialog.kt:220-230, 725-731` | 部分（V2 无独立应用/放弃条，返回时自动 `applyPriorityDraft`：`MainActivity.kt:257-265`） |
| 100 | 优先级 | 浏览器域名分域（按 host 过滤 + 域名管理对话框 + 每 host 优先级） | DEEP_LINK/BROWSER 按域名单独配置优先级与候选 | `BrowserHostDialog`、`BrowserHostFilterMenu`（`/tmp/ui_backup/BrowserHostFilterRow.kt:32-235`）；`applyBrowserHostPriorityDraft`（`MainViewModel.kt:902-903`）；`BrowserLinkConfig` | `/tmp/ui_backup/BrowserHostFilterRow.kt:32-235`；`/tmp/ui_backup/PriorityDialog.kt:92-143, 396-407` | 否 |
| 101 | 优先级 | 继承关系（域名优先级继承通用 DEEP_LINK 优先级 + 恢复继承） | 无显式域名顺序时回退到通用优先级，并支持恢复继承 | `inheritsDeepLinkPriority`、`hasExplicitDeepLinkPriority`（`PriorityDialog.kt:130-136`）；`browserTarget` 回退（`PriorityEditorController.kt:336-348`） | `/tmp/ui_backup/PriorityDialog.kt:130-136, 431-456` | 否 |
| 102 | 优先级 | 冲突处理（应用时检测顺序已被改动） | 并发修改时拒绝覆盖并提示 | `applyDraft` 返回 false（`PriorityEditorController.kt:420-434`）；`priorityApplyConflict`（`PriorityDialog.kt:177-186`） | `/tmp/ui_backup/PriorityDialog.kt:146-151, 177-186` | 部分（V2 忽略返回值：`MainActivity.kt:258-263`，无冲突提示） |
| 103 | 优先级 | 兼容提示（未连接/未知宿主/厂商路径/AOSP） | 告知当前设备排序路径兼容性 | 字符串 `priority_compat_*`（`PriorityDialog.kt:465-475`） | `/tmp/ui_backup/PriorityDialog.kt:465-475` | 否 |
| 104 | 优先级 | 优先级上限 200 提示 | 达到上限时提示 | `MAX_PRIORITY_APPS = 200`（`PriorityEditorController.kt:489`）；字符串 `priority_limit_reached` | `/tmp/ui_backup/PriorityDialog.kt:481-487` | 否 |
| 105 | 优先级 | 优先级锁定（防误改 App 级/条目级） | 锁定后批量与单条改动跳过 | `BulkLockStore`；`priorityBulkLockScope`（`BulkLockStore.kt:225`）；`editablePackages`（`PriorityEditorController.kt:350-351`） | `/tmp/ui_backup/PriorityDialog.kt:508-538`；`WorkspaceAppRow` 锁定入口 | 否（`AppListScreen.kt:88` `showLockFilter=false`，无锁定 UI） |
| 106 | 优先级 | 列表筛选/搜索/应用分类过滤 | 在优先级列表中按已选/未选/锁定、搜索词、系统/用户筛选 | `viewFilter`、`state.query`、`appTypeFilter`（`PriorityDialog.kt:99-110`） | `/tmp/ui_backup/PriorityDialog.kt:99-110, 372-382` | 否 |
| 107 | 优先级 | 组件明细行（命名、预览、条目级锁定） | 展开 App 查看其组件并改名/预览 | `ComponentInfoRow`（`PriorityDialog.kt:741-...`）；`vm.setComponentTitle` | `/tmp/ui_backup/PriorityDialog.kt:670-682, 741-774` | 否（V2 优先级只列 App） |

### M. 首页

| # | 功能域 | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|---|
| 108 | 首页 | 模块状态行（同步/ACK 文案 + 跳转兼容页） | 首页顶部展示模块同步与确认状态 | `state.runtime.ready/message`、`state.syncStatus` | `/tmp/ui_backup/SurfaceManagementTab.kt:251-265`；`/tmp/ui_backup/ClassicListLayout.kt:145-151`；`MainControls.kt:284-327` | 部分（V2 顶栏仅一个颜色状态点：`V2Scaffold.kt:446-469`；无文字同步状态、无跳转） |
| 109 | 首页 | 清理概况（Entry 规则数 / 已禁用分类数 / 已隐藏通知频道数） | 汇总当前空间清理规模 | `state.selected.size`、`state.disabledEntryKinds/Groups`、`surfaceFilters.hiddenNotificationChannels` | `/tmp/ui_backup/SurfaceManagementTab.kt:267-277` | 否 |
| 110 | 首页 | 快捷入口（入口清理 / 组件清理 / 诊断） | 一键进入三个主清理入口 | `onOpenCleanupEntry`、`onOpenComponents`、`onOpenDiagnostics` | `/tmp/ui_backup/SurfaceManagementTab.kt:278-299` | 部分（抽屉可进诊断；入口/组件需先进某个 App，无首页直达） |
| 111 | 首页 | 需要关注（旧 Hook / 未连接 / 运行未确认 / 扫描报错） | 汇总当前问题并跳转处理 | `state.module.outdated/connected`、`state.runtime.ready`、`state.error` | `/tmp/ui_backup/SurfaceManagementTab.kt:362-385` | 部分（顶栏状态点与 `AppListError` 有覆盖；无聚合问题列表与处理跳转） |
| 112 | 首页 | 清理管理入口（LSPosed 组 / Root 组，含计数） | 进入分类启用/禁用管理 | `allEntryKinds`、`allRootKinds`、`allManagedKinds` | `/tmp/ui_backup/SurfaceManagementTab.kt:387-419` | 否 |
| 113 | 首页 | 批量启用/禁用（全部启用 / 全部禁用） | 对当前分组批量切换分类开关（草稿态） | `ModesQuickPreset`、`modesPresetSelection`（`ModesPolicy.kt:143-152`） | `/tmp/ui_backup/SurfaceManagementTab.kt:486-511` | 否 |
| 114 | 首页 | 清理分类搜索 | 按本地化分类名搜索 | `modeQuery`、`modesViewMatches`（`ModesPolicy.kt:131-140`） | `/tmp/ui_backup/SurfaceManagementTab.kt:446-459` | 否（V2 `SearchOverlay` 只搜候选/App，不搜分类） |
| 115 | 首页 | 清理分类筛选（全部 / 已启用 / 已禁用） | 按启用状态过滤分类 | `ModesViewFilter`、`modesViewMatches`（`ModesPolicy.kt:128-140`） | `/tmp/ui_backup/SurfaceManagementTab.kt:461-484` | 否 |
| 116 | 首页 | 默认清理方式 + 每分类覆盖（隐藏已选/仅显示已选/显示全部） | 设置全局默认清理方式与单分类覆盖 | `MainState.displayMode`、`modeOverrides`；`vm.setDisplayMode/setKindDisplayMode`（`MainViewModel.kt:769-772`）；`EntryModeFilterMenu` | `/tmp/ui_backup/SurfaceManagementTab.kt:513-559`；`/tmp/ui_backup/EntryModeFilterMenu.kt:26-72` | 否 |
| 117 | 首页 | 待应用计数条（跨 App 聚合 + 应用/放弃） | 跨 App 暂存改动并统一提交 | `pending`（`MainActivity.kt:154,173-186`）；`V2Scaffold` `V2PendingBar` | `/tmp/ui_backup/UnifiedCleanupList.kt`（`PendingChangesBar`）；`/tmp/ui_backup/MainTabs.kt:352-357` | 覆盖（`V2Scaffold.kt:471-515`；`MainActivity.kt:366-367` 已接线） |
| 118 | 首页 | 全局跨维度搜索 | 按 App 名/包名/入口名/kind 搜索并分组 | `MainActivity.kt:188-209`；`SearchOverlay.kt:46-246` | `/tmp/ui_backup/MainActivity.kt:125, 425-428`；`MainControls.kt:47-66` | 覆盖（`MainActivity.kt:221-235`） |
| 119 | 首页 | 应用级多选（长按进入、全选、完成） | 多选 App 以便批量操作 | `AppListScreen.kt:83-86, 150-156, 459-495`；`onSelectionChange` | 旧版为条目级/应用级多选（`MainTabs.kt:309-345`） | 部分（多选 UI 可用，但 `MainActivity.kt:354-390` 未接 `onSelectionChange`，无后续批量动作） |
| 120 | 首页 | 影响预览（将影响 N 个 App 的 M 条规则 + 逐 App 明细 + 确认/返回） | 批量提交前展示影响范围 | `ImpactPreviewDialog`（`SelectionOverlay.kt:42-110`）；`MainActivity.kt:393-407` | 旧版 `PendingChangesBar` 直接提交，无影响预览（`MainTabs.kt:352-357`） | 覆盖（`MainActivity.kt:393-407`） |
| 121 | 首页 | 撤销（8 秒撤销条） | 批量应用后 8 秒内撤销 | `UndoBar`、`V2cTokens.undoWindowMillis`（`SelectionOverlay.kt:118-169`；`GlobalDrawer.kt:63`） | 旧版为备份恢复撤销（`/tmp/ui_backup/MainActivity.kt:180-189`） | 部分（组件已实现但从未组合；`applyPending` 无撤销快照：`MainActivity.kt:178-186`） |

---

## 三、统计

| 功能域 | 条目数 | 覆盖 | 部分 | 否 |
|---|---|---|---|---|
| 设置·外观与主题 | 12 | 0 | 1 | 11 |
| 设置·列表与显示 | 16 | 0 | 3 | 13 |
| 设置·扫描与刷新 | 14 | 0 | 0 | 14 |
| 设置·清理与兼容 | 6 | 1 | 2 | 3 |
| 设置·数据与维护（备份与恢复） | 6 | 0 | 0 | 6 |
| 设置·高级与诊断 | 5 | 2 | 2 | 1 |
| 设置·应用信息 | 2 | 0 | 0 | 2 |
| 多用户空间 | 5 | 0 | 3 | 2 |
| LSPosed 作用域 | 10 | 1 | 0 | 9 |
| 诊断 | 11 | 6 | 2 | 3 |
| 常用分类 | 6 | 0 | 0 | 6 |
| 优先级 | 14 | 4 | 3 | 7 |
| 首页 | 14 | 4 | 5 | 5 |
| **合计** | **121** | **18** | **21** | **82** |

**总数 121 / 覆盖 18 / 部分 21 / 未覆盖 82**（覆盖率 14.9%，部分覆盖 17.4%，未覆盖 67.8%）。

---

## 四、需要主代理注意的接线缺陷（均属「部分覆盖」的直接原因）

1. `MainActivity.kt:375-386`：抽屉 8 项只处理 3 项，`PINNED`/`SURFACES`/`SPACES`/`BACKUP`/`ABOUT` 是空操作；`APPEARANCE` 只是二态切换，没有三态选择，也不持久化 SYSTEM。
2. `MainActivity.kt:278-281`：诊断导出 `onExport` 写 `Uri.EMPTY`，且未注册 `CreateDocument` 启动器；`full` 参数只用来调 `lastScanDetails()` 且丢弃结果。
3. `MainActivity.kt:268-284`：`DiagnosticScreen` 的 `recording`/`onToggleRecording` 未传，多空间日志录制开关永不渲染。
4. `MainActivity.kt:258-263`：`applyPriorityDraft` 返回 `Boolean` 被丢弃，冲突无提示；`onReset` 只清本地 draft 未落库。
5. `MainActivity.kt:354-390`：`AppListScreen` 的 `onSelectionChange` 未传，应用级多选无批量出口；`showLockFilter`/`appLocked` 未传，锁定相关能力全部缺失。
6. `SelectionOverlay.kt:118`：`UndoBar` 已实现但零引用；`applyPending` 无撤销快照。
7. `MainActivity.kt` 全文件无 `refreshComponents`、`requestScope`、`inspectFile`、`exportJson`/`importJson`/`exportSpacesJson`/`inspectSpaceBackup`/`importMappedSpaces` 调用；`ScopeScreen.kt` 仍存在但无引用。
8. V2 令牌（`V2Theme`/`V2bTokens`/`V2cTokens`）硬编码尺寸与颜色，完全不读 `UiPreferencesRuntime` 的 density/accent/colorOverrides/iconSize/spacing/titleLines，因此外观域 12 项在 V2 下全部失效（除 `fontScalePercent` 仍通过 `AdaptiveText` 生效，但该项旧 UI 也无设置入口）。

---

<!-- comp -->

已完成只读调研（未修改任何文件、未运行 gradle）。以下为三个功能域的完整功能清单。

调研基线：`/tmp/ui_backup/`（已删除旧 UI）与工作区当前代码（`ui/`、`ui/v2/`、`data/`、`domain/`、`runtime/`、`res/values-zh/`）交叉核对；`MainActivity.kt` 已是 V2 宿主。

---

# 一、组件清理（Component）

| # | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|
| C1 | 自动扫描触发 | 进入组件编辑页时按策略触发一次 Root 组件扫描 | `MainViewModel.ensureComponentsFresh`(188) → `RootComponentsController.refreshIfStale`(121) | RootComponentsScreen.kt:223 | 否（`ensureComponentsFresh` 全仓库无调用者） |
| C2 | 扫描新鲜度/缓存策略 | 10 分钟 TTL、失败 30 秒重试冷却、包变更重扫、手动模式 | `ComponentScanRefreshPolicy.shouldRefresh/completedFullScanAt`；`RootComponentsController.lastFullScanElapsed/lastScannedPackageRevision/packageChangeRevision`；`UiPreferences.scanMode/scanCacheMinutes/scanRetrySeconds` | RootComponentsScreen.kt:121-144,146-188 | 否 |
| C3 | 手动刷新扫描 | 用户主动重新枚举 6 类组件 | `RootComponentsController.refresh`(146)；`RootComponentCatalog.scan` | RootComponentsScreen.kt:44；MainActivity.kt:311（`vm.refreshComponents()`） | 否 |
| C4 | 扫描失败消息 | 显式扫描异常时提示"扫描失败" | `RootComponentsController.refresh`:180 `mutableMessage`；`R.string.root_scan_failed` | RootComponentsScreen.kt:452 | 否 |
| C5 | 扫描警告 | 未扫描/分类扫描失败拼接为 warning | `RootComponentCatalog.scan` errors；`RootComponentScan.warning`；`R.string.root_not_scanned/root_kind_scan_failed` | RootComponentsScreen.kt:451 | 否 |
| C6 | 空间切换重置 | 切换 Android 用户后清空扫描、消息与草稿，禁止 busy 时切换 | `RootComponentsController.switchSpace`(41)；`MainViewModel.selectSpace`(103-120) | RootComponentsScreen.kt:60-100 各处 `remember(userId)` | 否（V2 只显示当前空间，无切换入口） |
| C7 | LAUNCHER 桌面入口 | 枚举导出的 ACTION_MAIN+CATEGORY_LAUNCHER Activity/Alias，可真实禁用 | `RootComponentCatalog.queryLauncherActivities`；`CleanupKind.LAUNCHER`；`R.string.root_kind_launcher_help` | RootComponentsScreen.kt:226-228,344；帮助 441 | 部分（V2 有分组与开关，扫描未触发、无预览/帮助） |
| C8 | TILE 磁贴 | 仅标准 TileService；支持重命名与排序 | `RootComponentCatalog.queryTiles`；`TileServiceEligibility.declared` | RootComponentsScreen.kt:367-371；RootTileOrderEditor.kt:49 | 部分（开关已接线；重命名恒清空、无排序） |
| C9 | SHORTCUT 快捷方式 | LauncherApps 快捷方式配置 Activity + 旧 CREATE_SHORTCUT 合并去重 | `RootComponentCatalog.queryShortcutConfigActivities/queryLegacyShortcutActivities/mergeDiscovered` | RootComponentsScreen.kt:226-228；帮助 442 | 部分 |
| C10 | WIDGET 小组件 | AppWidgetManager 注册表（protocol≥2）+ Manifest 接收器补充 | `RootComponentCatalog.queryRegisteredWidgets/queryManifestWidgets`；`SAFE_COMPONENT_DISCOVERY_PROTOCOL` | RootComponentsScreen.kt:226-228；帮助 443 | 部分 |
| C11 | CONTROLS 设备控制服务 | ControlsProviderService 声明枚举与禁用 | `RootComponentCatalog.queryDeviceControls`；`ControlsProviderEligibility.accepts` | 帮助 444（root_kind_controls_help） | 部分 |
| C12 | AUTHENTICATOR 账户认证服务 | AccountAuthenticator 服务枚举与禁用 | `RootComponentCatalog.queryAccountAuthenticators` | 帮助 445（root_kind_authenticator_help） | 部分 |
| C13 | 分类筛选 | 全部 / 单个 CleanupKind 切换 | `ComponentCategoryFilterPolicy.matches/choices` | RootComponentsScreen.kt:226,344-365 | 部分（V2 只列 6 组，无"全部/单类"筛选） |
| C14 | 组件启用/禁用切换 | 单条写真实组件状态（Root 命令 + 回读核验 + 本地策略） | `RootComponentsController.change/changeDesired`(193/221)；`RootComponentCatalog.change`；`PersistentComponentStore.setDisabled`；`MainViewModel.changeComponentsDesired`(258) | RootComponentsScreen.kt:534-543 | 覆盖（ComponentDimension.kt:126 → MainActivity.kt:311-314；但无确认/进度/结果反馈） |
| C15 | 期望状态草稿 | 勾选先进待应用草稿，不立即改 Android | `PendingSelectionDraft<String>` | RootComponentsScreen.kt:100,135-154,323-326 | 否（V2 立即落库） |
| C16 | 应用更改确认 | 底部"应用更改"一次性提交草稿 | `applyChanges`；`UnifiedCleanupList` | RootComponentsScreen.kt:135-154,323-326 | 否（V2 底部栏只作用于 Entry 规则 pending） |
| C17 | 批量全选（禁用） | 当前可见项全部加入禁用草稿 | `PendingRootBatch(kind, visible, false)` | RootComponentsScreen.kt:305-311 | 否 |
| C18 | 批量全不选（启用） | 当前可见项全部加入启用草稿 | `PendingRootBatch(..., true)` | RootComponentsScreen.kt:312-316 | 否 |
| C19 | 批量反选 | 逐项取反（`enable == null`） | `RootComponentsController.invert`(244)；`PendingRootBatch(..., null)` | RootComponentsScreen.kt:317-320 | 否 |
| C20 | 批量确认对话框 | 说明动作名、跳过锁定/不可用/无需变更项数 | `R.string.root_batch_confirm_title/root_batch_confirmation_text/root_batch_action_*` | RootComponentsScreen.kt:166-221 | 否 |
| C21 | 批量进度与中断 | 进度条 + "停止后续操作"取消剩余 | `RootComponentsController.batchProgress`(80)/`cancelBatch`(82)；`RootBatchProgress` | RootComponentsScreen.kt:397-412 | 否 |
| C22 | 批量结果消息 | 已启用/已禁用/已反选/中途停止/因 Modes 跳过/已取消 | `mutateBatch` 各 `*_plain` 字符串 | RootComponentsScreen.kt:452 | 否 |
| C23 | Root 授权失败引导 | 无权限/超时/拒绝弹窗 + Root 管理器指引 | `RootComponentsController.rootNotice`(66)/`rootAccessMessage`(88)；`R.string.root_permission_required/root_access_*/root_guidance` | RootComponentsScreen.kt:83-92 | 否 |
| C24 | 系统应用风险警告 | 批量涉及系统应用时改标题并追加警告段 | `R.string.lc_system_app_warning_title/count/root`；`AppType.SYSTEM` 统计 | RootComponentsScreen.kt:177-196 | 否 |
| C25 | 单条系统应用风险确认 | 勾选系统应用组件/整应用时先确认 | `SelectionConfirmationController.requestForSystemSelection`；`SystemSelectionRisk.ROOT` | RootComponentsScreen.kt:495-519,540-547 | 否 |
| C26 | 筛选：全部/已禁用/已启用/已锁定 | `UiFilter` 四态，LOCKED 汇总分类锁 | `UiFilter`；`RootComponentsScreen` `viewFilter` | RootComponentsScreen.kt:158,241-250,375-390 | 否 |
| C27 | 应用类型筛选 | 全部/用户/系统，同时限制批量对象 | `AppTypeFilter`；`RootComponentsScreen` `appTypeFilter` | RootComponentsScreen.kt:159,239,376-385 | 否 |
| C28 | 搜索 | 按 label / owner / flattenToString 过滤 | `state.query`；`RootComponentsScreen` | RootComponentsScreen.kt:245-248 | 部分（SearchOverlay 只搜 Entry 候选；AppListScreen 搜 app 名/包名） |
| C29 | 按应用聚合与展开/折叠 | 组件按 `user\|package` 聚合，行可展开/收起 | `groups`/`sortedGroups`；`expandedAppKey` | RootComponentsScreen.kt:237-291,455-467 | 部分（V2 按 kind 分组可折叠，面板本身是单 app） |
| C30 | 应用行状态统计 | "已禁用 n/m · kind 列表"摘要 | `R.string.root_disabled_summary`；`WorkspaceAppSummaryText` | RootComponentsScreen.kt:479-486 | 部分（V2 分组头为"已启用 n/m"） |
| C31 | 仅显示项计数 | 不可编辑项数量提示 | `R.string.root_display_only_count` | RootComponentsScreen.kt:519-524 | 部分（V2 仅"不可用"标签） |
| C32 | 状态来源说明 | 默认启用/默认关闭/明确启用/已禁用来源未知/状态未知 | `item.overrideState` 映射 `R.string.root_*` | RootComponentsScreen.kt:563-570 | 否（V2 只有"启用中/已禁用"） |
| C33 | 阻断原因展示 | 受保护核心组件、状态读取失败、所属应用已停用 | `RootComponentCatalog.read` 的 `blocked`；`R.string.root_component_protected/root_state_read_failed/root_owner_disabled` | RootComponentsScreen.kt:563-574 | 部分（V2 只显示"不可用"标签，不含原因） |
| C34 | 应用级锁定/解锁 | 应用行三态锁，批量与勾选全部跳过锁定项 | `MainViewModel.setComponentAppLocked`(227)/`componentBulkLockState`(205)；`BulkLockStore` | RootComponentsScreen.kt:471-493 | 否 |
| C35 | 单条锁定/解锁 | 组件详情三点菜单加锁/解锁 | `MainViewModel.setComponentItemLocked`(249) | RootComponentsScreen.kt:578-592 | 否 |
| C36 | 锁定保护语义 | 锁定子项不可勾选、批量跳过、重启保留 | `isComponentBulkProtected`(200)；`componentScopes` | RootComponentsScreen.kt:140-144,309,501-503,536-541 | 否 |
| C37 | 磁贴重命名 | 改写真实 SystemUI TileService 标签（≤64 字符、可恢复原名） | `SystemTileRenameDialog`；`SurfaceFilterConfig.withTileLabel`(104)；`MainViewModel.setSurfaceFiltersForSpace`(489) | RootComponentsScreen.kt:54-66；SystemTileRenameDialog.kt:22-71 | 部分（ComponentDimension.kt:216 有"命名"按钮，但 MainActivity.kt:316-322 恒传 `null`，无输入框、直接清空） |
| C38 | 磁贴排序编辑器 | 全屏 overlay 编辑磁贴添加顺序草稿 | `RootTileOrderEditor`；`WorkspaceSortEditorOverlay` | RootComponentsScreen.kt:626-643；RootTileOrderEditor.kt:49 | 否 |
| C39 | 磁贴排序：移动/拖动/rank/分段 | 上移/下移按钮、长按拖动手柄、rank 显示、已优先/未优先分段 | `moveVisiblePriority/moveVisiblePriorityTo/addActivePriority/activePriorityRanks` | RootTileOrderEditor.kt:321-395 | 否 |
| C40 | 磁贴排序：选择加入/移出 | 勾选决定磁贴是否进入排序 | `RootTileOrderEditor.toggle`(196) | RootTileOrderEditor.kt:196,331-345 | 否 |
| C41 | 磁贴排序：批量选择 | 全选/全不选/反选（排除锁定项） | `RootTileOrderEditor` selectionActions | RootTileOrderEditor.kt:260-286 | 否 |
| C42 | 磁贴排序：恢复系统顺序 | 恢复默认顺序并保留锁定项 | `R.string.qs_tile_sort_restore`；`addActivePriority` | RootTileOrderEditor.kt:305-310 | 否 |
| C43 | 磁贴排序：筛选 | 已优先/未优先/已锁定 + 应用类型 | `viewFilter`/`appTypeFilter`/`lockedIds` | RootTileOrderEditor.kt:140-141,180-191,241-255 | 否 |
| C44 | 磁贴排序：保存冲突与离开确认 | 并发编辑冲突提示、未提交离开三选 | `saveConflict`；`R.string.lc_apply_conflict_*/lc_pending_leave_*` | RootTileOrderEditor.kt:70-137 | 否 |
| C45 | 组件设置排序编辑器 | 编辑 SETTINGS_APPS 应用优先级顺序 | `ComponentsSettingsOrderEditor`；`SurfaceFilterConfig.withPriorities`(137) | EntryManagedSurfaceEditor.kt:680-690；ComponentsSettingsOrderEditor.kt:42 | 否（`SurfaceDimension.onReorder` 未接线） |
| C46 | 组件设置排序：移动/拖动/rank/分段 | 同上（应用对象） | `ComponentsSettingsOrderEditor` 移动逻辑 | ComponentsSettingsOrderEditor.kt:234-305 | 否 |
| C47 | 组件设置排序：批量与筛选 | 全选/全不选/反选 + 已选/未选/已锁定 | `ComponentsSettingsOrderEditor` | ComponentsSettingsOrderEditor.kt:103-104,181-215 | 否 |
| C48 | 组件设置排序：恢复系统顺序 | 清空顺序恢复系统默认 | `R.string.component_surface_restore_order` | ComponentsSettingsOrderEditor.kt:227 | 否 |
| C49 | 组件系统预览 | 打开真实系统界面验证（含 Widget 选择器、跨空间提示） | `SystemProbeDialog`；`RootPreviewSnapshot`；`AppWidgetHost` | RootComponentsScreen.kt:82-124,580-589；SystemProbeDialog.kt:36-190 | 否 |
| C50 | 分类预览菜单 | 按 kind 菜单触发系统预览 | `previewActions`；`ComponentCategoryPicker` | RootComponentsScreen.kt:299-303,347-357 | 否 |
| C51 | 组件详情 | 名称、kind、`flattenToShortString`、状态说明 | `WorkspaceDetailHeading/WorkspaceDetailCaption` | RootComponentsScreen.kt:553-575 | 部分（V2 有 label/包名/kind 标签/状态标签，无完整组件名） |
| C52 | 空状态：筛选无结果 | 提示 + "清除筛选条件"一键复位 | `R.string.root_empty_filtered/root_clear_filters` | RootComponentsScreen.kt:603-620 | 部分（V2b_component_empty 文案，无清除按钮） |
| C53 | 空状态：分类无组件 | 区分"分类空"与"筛选空" | `R.string.root_no_components` | RootComponentsScreen.kt:606 | 部分 |
| C54 | 帮助文本（可展开） | 筛选帮助/勾选语义/变更语义/各 kind 说明共 9 段 | `R.string.root_filter_help/root_selection_semantics/root_change_semantics/root_kind_*_help` | RootComponentsScreen.kt:161,417-448 | 否 |
| C55 | 列表摘要 | "应用列表 · N · M 个组件" | `R.string.root_summary` | RootComponentsScreen.kt:417-419 | 部分（V2 分组计数 badge + 组摘要） |
| C56 | 列表排序 | 应用排序偏好、选择优先 rank、TILE 按 tileOrder | `CleanupGroupOrdering.orderCleanupAppGroups`；`componentAppSelectionRank`(26) | RootComponentsScreen.kt:232-291 | 否 |
| C57 | 默认展开首个应用 | 偏好开启时自动展开第一个 app 行 | `UiPreferences.expandFirstApp` | RootComponentsScreen.kt:273-278 | 否 |
| C58 | 筛选/排序偏好持久化 | `"components"` 页键保存 filter 与 appType | `UiPreferencesStore.initialFilter/rememberFilter/initialAppType/rememberAppType` | RootComponentsScreen.kt:158-159,378-385 | 否 |
| C59 | Entry/Component 页签切换 | 在清理页内切换入口/组件编辑器 | `ClassicCleanupTabs`；`ClassicCleanupMode` | RootComponentsScreen.kt:330-336 | 覆盖（AppControlPanel.kt:170-200 三维度切换） |
| C60 | 返回与未提交拦截 | BackHandler + 待应用草稿拦截确认 | `PendingNavigationGuard`；`BackHandler` | RootComponentsScreen.kt:126-132,152-154 | 部分（AppControlPanel 有返回按钮，无未提交拦截） |
| C61 | 组件类别禁用开关 | Modes 中禁用某 kind 后跳过该 kind 的批量与操作 | `UiPreferences.disabledRootKinds`；`RootComponentsController.change/changeDesired` 过滤 | SurfaceManagementTab.kt:84-85,614-635 | 否 |
| C62 | 组件刷新注册 | 让页面级刷新按钮作用于当前组件编辑页 | `ListsRefreshRegistry`；`MainActivity` `onRefresh` | RootComponentsScreen.kt:44；MainActivity.kt:311 | 否 |

---

# 二、表面清理（Surface）

| # | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|
| S1 | 8 种 SurfaceKind 总览 | 列出通知栏/桌面抽屉/桌面预测/最近任务/QS 编辑区/文档最近/设置应用列表/媒体输出 | `SurfaceKind`；`SurfaceFilterConfig`；`SurfaceDimension.kt:58-134` | AospSurfaceSettings（已删，git 8736188f^） | 覆盖（SurfaceDimension.kt:58-134，8 组均可折叠） |
| S2 | Surface 级总开关 | 写入 `disabledCleanupSurfaces` 停用整个表面过滤 | `SurfaceFilterConfig.disabledCleanupSurfaces`；`validated()` 仅允许 SETTINGS_APPS/NOTIFICATION_SHADE | SurfaceManagementTab.kt:580-600（仅 2 个托管面）；MainActivity.kt:329-335 | 部分（SurfaceDimension.kt:137 对 8 种都渲染主开关，但写回其余 6 种会被 `validated()` 拒绝） |
| S3 | 逐 Surface 应用隐藏 | 在某个表面内隐藏/恢复指定应用 | `SurfaceFilterConfig.selected/withSelected`(104-141) | AospSurfaceSettings:234-243；EntryManagedSurfaceEditor.kt:553-580 | 部分（MainActivity.kt:437-450 只列出已隐藏应用，无法新增；无确认） |
| S4 | Surface 应用锁定/解锁 | 锁定后批量与勾选跳过该项目 | `SurfaceFilterConfig.locked/withLocked`(132-134) | AospSurfaceSettings:206-232；EntryManagedSurfaceEditor.kt:121-133,626-634 | 否 |
| S5 | Surface 排序入口 | 为 4 个支持排序的表面提供排序入口 | `supportsSurfaceOrdering()`；`SurfaceDimension.onReorder` | AospSurfaceSettings:217-232 | 部分（SurfaceDimension.kt:86,112 已实现入口行，但 MainActivity.kt:327-344 未传 `onReorder`） |
| S6 | Surface 排序编辑 | 上移/下移、优先级分段、rank 显示 | `SurfaceFilterConfig.withPriorities/movePriority`(137-152)；`ComponentsSettingsOrderEditor` | AospSurfaceSettings:217-232；ComponentsSettingsOrderEditor.kt:234-305 | 否 |
| S7 | Surface 排序恢复 | 恢复系统默认顺序 | `R.string.component_surface_restore_order` | ComponentsSettingsOrderEditor.kt:227 | 否 |
| S8 | SETTINGS_APPS 候选发现 | PackageManager 已安装应用 / 跨用户 remoteInstalled | `SurfaceCandidateDiscovery.query(SETTINGS_APPS)` | EntryManagedSurfaceEditor.kt:283-306 | 否 |
| S9 | SETTINGS_APPS 托管编辑 | 应用列表隐藏 + 锁 + 排序 + 旧通知类别规则一页管理 | `EntryManagedSurfaceEditor`；`ManagedComponentRule`；`managedRuleHidden/withManagedRuleHidden` | EntryManagedSurfaceEditor.kt:176-690 | 否 |
| S10 | 通知栏应用级隐藏 | 整应用隐藏通知栏显示（不关通知权限） | `SurfaceFilterConfig.selected(NOTIFICATION_SHADE)`；`R.string.component_surface_app_rule` | EntryManagedSurfaceEditor.kt:108-118,341-350 | 部分（SurfaceDimension 可切换已隐藏 app，无法新增） |
| S11 | Surface 候选扫描与刷新 | 扫描/刷新当前表面候选包 | `SurfaceCandidateDiscovery.query`；`ListsRefreshRegistry` | AospSurfaceSettings:80-90 | 否 |
| S12 | Surface 应用类型筛选 | 全部/用户/系统 | `SurfaceProfileAppTypes.classify` | AospSurfaceSettings:101-121 | 否 |
| S13 | Surface 列表筛选 | 全部/已隐藏/未隐藏/已锁定 | `UiFilter`；`surfaceFilterAllows`(SurfaceWorkspaceControls.kt:18) | AospSurfaceSettings:112-121；EntryManagedSurfaceEditor.kt:416-431 | 否 |
| S14 | Surface 搜索 | 按包名/标签过滤候选 | `SurfaceWorkspaceUiState.searchQuery` | SurfaceWorkspaceControls.kt:150-166；AospSurfaceSettings:112-121 | 否 |
| S15 | Surface 批量选择 | 全选/全不选/反选 + 确认对话框 | `applySurfaceBulkSelection`(SurfaceWorkspaceControls.kt:103)；`SurfaceBulkOperation` | AospSurfaceSettings:140-166；EntryManagedSurfaceEditor.kt:453-481 | 否 |
| S16 | Surface 隐藏统计摘要 | "已隐藏 x / y 项"或"已选中 n 个应用包" | `R.string.component_surface_hidden_summary/surface_aosp_selected` | AospSurfaceSettings:171-174；EntryManagedSurfaceEditor.kt:541-545 | 部分（V2 仅分组计数 badge） |
| S17 | Surface 提示/帮助文本 | 隐藏语义说明、各表面行为说明（8 条） | `R.string.component_surface_hide_note/surface_aosp_help/surface_*_filter_help` | AospSurfaceSettings:172；EntryManagedSurfaceEditor.kt:544 | 否 |
| S18 | Surface 空状态 | 无结果提示 + 清除搜索/筛选 | `R.string.root_empty_filtered/root_clear_filters` | AospSurfaceSettings:185-194；EntryManagedSurfaceEditor.kt:662-673 | 部分（V2b_surface_empty 文案，无清除） |
| S19 | Surface 草稿与合并提交 | 暂存改动、与最新配置 rebase 合并、底部待应用栏 | `rebaseSurfaceDraft`(SurfaceDraftRebase.kt)；`RegisterPendingNavigation` | AospSurfaceSettings:52-75；EntryManagedSurfaceEditor.kt:377-396 | 否 |
| S20 | 托管面开关与编辑约束 | 表面被禁用时拒绝其规则写入 | `EntryManagedSurfaceEditor.kt:380-382`；`SurfaceFilterConfig.validated` | EntryManagedSurfaceEditor.kt:380-382 | 部分（V2 可切开关，但无"禁用后禁止编辑"约束） |
| S21 | 全局表面总览入口 | 抽屉"表面总览 · 跨应用"进入跨 app 表面视图 | `DrawerItemId.SURFACES`；`rememberGlobalDrawerItems` | GlobalDrawer.kt:136-141 | 否（MainActivity.kt:376-386 未处理 SURFACES，落入 `else -> Unit`） |
| S22 | 5 个已退役表面的遗留规则 | LAUNCHER_DRAWER/LAUNCHER_PREDICTIONS/RECENTS/DOCUMENT_RECENTS/MEDIA_OUTPUT 规则仍可解码保留 | `SurfaceCandidateDiscovery.kt:38-50`；`AospSurfaceFilterModule.kt:130-131` | SurfaceCandidateDiscovery.kt:38-50 | 部分（V2 展示并可切开关，但无运行时消费且写回被 `validated()` 拒绝） |
| S23 | QS 编辑区组件级磁贴排序/标签消费 | `tileOrder`/`tileLabels` 由 SystemUI hook 消费 | `AospSurfaceFilterModule.kt:99-127`；`SurfaceFilterConfig.tileOrder/tileLabels` | RootTileOrderEditor；SystemTileRenameDialog | 部分（SurfaceDimension 有 QS_EDITOR 分组，排序/重命名入口未接线） |
| S24 | 媒体输出非包名标识校验 | 允许 1..256 字符、禁 ISO 控制符与 `|` | `SurfaceFilterConfig.allowed`(35-38) | AospSurfaceSettings（候选发现） | 否 |
| S25 | Surface 规则持久化与备份 | packages/locks/order/channels/categories/tileOrder/tileLabels 统一校验与序列化 | `SurfaceFilterConfig.validated`(42-96)；`RuleRepository.setSurfaceFiltersForSpace`(481) | 各处 `vm.setSurfaceFilters` | 部分（V2 只写 packages 与 disabledCleanupSurfaces） |

---

# 三、通知管理（Notification）

| # | 功能名 | 作用 | 数据来源（类/方法/字段） | 旧 UI 承载位置（文件:行） | 是否被新 V2 UI 覆盖 |
|---|---|---|---|---|---|
| N1 | 通知访问授权检测 | 判断本应用是否已获通知监听授权 | `NotificationManagerCompat.getEnabledListenerPackages` | SurfaceCleanupSettings.kt:140-141,232-241 | 否 |
| N2 | 通知权限引导跳转 | 跳转 `ACTION_NOTIFICATION_LISTENER_SETTINGS` | `R.string.surface_grant_listener` | SurfaceCleanupSettings.kt:234-241,251-257 | 否 |
| N3 | 监听器连接状态提示 | 已授权但服务未连接时提示 | `NotificationCleanupController.connected`(130)；`R.string.surface_wait_for_listener` | SurfaceCleanupSettings.kt:242-244,258-259,322-324 | 否 |
| N4 | 当前通知列表 | 按当前 profile 列出已发布通知（按包名/频道/key 排序） | `NotificationCleanupController.rows`(128)/`refresh`(196) | SurfaceCleanupSettings.kt:98,156-159 | 否（`NotificationCleanupController` 在 `ui/`、`ui/v2/` 零引用） |
| N5 | 通知分组浏览 | 按 ALL/应用/频道/类型四种方式分组 | `ActiveNotificationGrouping`(32)；`groupActiveNotifications`(54-71) | SurfaceCleanupSettings.kt:142,263-286 | 否 |
| N6 | 通知分组计数 | "n 条通知 · m 条受保护" | `R.string.notification_group_count` | SurfaceCleanupSettings.kt:377-378,410-413 | 否 |
| N7 | 受保护通知判定 | 常驻/前台服务/NO_CLEAR/来电/闹钟/服务不可撤销 | `NotificationCleanupPolicy.protected`(563-566) | SurfaceCleanupSettings.kt:153-155,183-185 | 否 |
| N8 | 通知选择与撤销 | 选中可撤销项并调用 `cancelNotifications` 真实移除 | `NotificationCleanupController.dismiss`(537) | SurfaceCleanupSettings.kt:204-222,341-350 | 否 |
| N9 | 撤销确认与结果反馈 | 撤销前确认；反馈"已请求撤销 n 条" | `SelectionConfirmationDialog`；`R.string.surface_dismiss_requested` | SurfaceCleanupSettings.kt:213-222,331-333 | 否 |
| N10 | 展开查看单条通知 | 分组内展开逐条通知（含类别标签） | `SurfaceWorkspaceRow` details | SurfaceCleanupSettings.kt:436-449 | 否 |
| N11 | 14 类通知分类清单与标签 | 12 个 AOSP 类别 + `(other)`，中英标签 | `notificationCategoryIds`(38-45)；`notificationCategoryLabel`(74-88)；运行时同源 `AospSurfaceFilterModule.kt:239-249` | SurfaceCleanupSettings.kt:38-88,268-270 | 否（`strings_ui.xml:242-254` 字符串仍在但零引用） |
| N12 | 通知分类隐藏 | 持久化旧版全局类别规则并参与运行时过滤 | `SurfaceFilterConfig.withNotificationCategoryHidden`(113)；`AospSurfaceFilterModule.kt:248` | SurfaceCleanupSettings.kt:180-185,379-390 | 否 |
| N13 | 通知频道隐藏 | 按 `package\|channelId` 隐藏具体频道 | `SurfaceFilterConfig.withChannelHidden`(124) | SurfaceCleanupSettings.kt:406-431 | 否 |
| N14 | 通知频道锁定 | 锁定频道规则防批量修改 | `SurfaceFilterConfig.withChannelLocked/isChannelLocked`(116-122) | EntryManagedSurfaceEditor.kt:121-133,626-634 | 否 |
| N15 | 频道规则保留 | 无法从系统注册表确认的已保存频道仍可解除 | `notificationRuleChannelRows`(EntryManagedSurfaceEditor.kt:33-46)；`R.string.notification_cleanup_retained_channel` | SurfaceChannelSettings（已删，git c00b57eb^） | 否 |
| N16 | 已注册频道扫描 | Root 只读探测频道清单，64 包一批，10 分钟缓存，显式失效 | `NotificationCleanupController.channelsForPackages`(426)/`invalidateChannelScanCache`(339)/`cachedChannelInventories`(348)/`PACKAGE_PROBE_BATCH`(118) | EntryManagedSurfaceEditor.kt:246-280 | 否 |
| N17 | 频道扫描进度 | "正在扫描已注册频道 n / m" | `R.string.component_surface_scanning` | EntryManagedSurfaceEditor.kt:546-547 | 否 |
| N18 | 频道清单状态 | COMPLETE / OBSERVED_ONLY / DISCONNECTED，未验证规则标记 | `ChannelInventoryStatus`；`R.string.component_surface_unverified` | EntryManagedSurfaceEditor.kt:622-626 | 否 |
| N19 | 通知观察历史 | 去重最多 4000 条、仅元数据、防抖落盘与恢复 | `NotificationObservationHistory`(63-108)；`observedRows`(132)；`decodeHistory/persistHistory` | SurfaceCleanupSettings.kt:99,180-185 | 否 |
| N20 | 打开系统渠道设置 | 跳转 `ACTION_CHANNEL_NOTIFICATION_SETTINGS` | `R.string.surface_channel_settings` | SurfaceCleanupSettings.kt:419-431,454-464 | 否 |
| N21 | 通知应用级隐藏 | 整应用隐藏其通知显示（与频道规则独立保存） | `SurfaceFilterConfig.selected(NOTIFICATION_SHADE)`；`R.string.notification_cleanup_app_toggle` | EntryManagedSurfaceEditor.kt:112-116；SurfaceChannelSettings(删):318-330 | 部分（SurfaceDimension 仅可切换已隐藏 app） |
| N22 | 通知候选包发现 | 已安装 + 当前通知 + 观察历史 + 已存规则合并 | `EntryManagedSurfaceEditor.kt:210-236` | EntryManagedSurfaceEditor.kt:210-236 | 否 |
| N23 | 旧版全局类别规则区 | 单独分区展示/取消旧的类型规则 | `ManagedComponentRuleType.LEGACY_CATEGORY`；`R.string.component_surface_legacy_categories/legacy_note` | EntryManagedSurfaceEditor.kt:366-372,640-660 | 否 |
| N24 | 失效规则维护 | 完整扫描后列出不可用的已选规则并批量移除 | `StaleRuleManagement`；`MainViewModel.removeStaleRules`(645) | SurfaceCleanupSettings.kt:471-603 | 否 |
| N25 | 失效规则扫描错误与重试 | 扫描中提示、扫描失败提示、刷新触发完整扫描 | `R.string.surface_scanning/surface_scan_error`；`RegisterListsRefresh` | SurfaceCleanupSettings.kt:482-490,559-562 | 否 |
| N26 | 通知/失效规则空状态 | 无通知/无失效规则提示 + 清除筛选 | `R.string.surface_no_notifications/root_empty_filtered` | SurfaceCleanupSettings.kt:325-330,353-366,581-597 | 否 |
| N27 | 通知清理帮助文本 | 授权说明、类别帮助、受限渠道说明、频道说明 | `R.string.surface_notifications_help/notification_category_help/surface_channels_restricted/surface_channels_help`；`strings_notifications_consolidated.xml` 全量 | SurfaceCleanupSettings.kt:233,316-324；strings_ui.xml:164,241 | 否 |
| N28 | 通知列表刷新注册 | 页面刷新按钮触发 `rescan` | `NotificationCleanupController.rescan`(530) | SurfaceCleanupSettings.kt:150 | 否 |
| N29 | 通知筛选/搜索/应用类型 | 已选/未选/已锁定 + 关键字 + 用户/系统应用 | `SurfaceWorkspaceUiState`；`SurfaceProfileAppTypes` | SurfaceCleanupSettings.kt:144-149,161-176,186-200,263-288 | 否 |
| N30 | 通知批量选择 | 全选/反选/全不选（含确认） | `applySurfaceBulkSelection` | SurfaceCleanupSettings.kt:288-310 | 否 |
| N31 | 通知草稿与合并提交 | 类别/频道草稿 rebase + 底部待应用栏 | `draftCategories/draftChannels`；`rebaseSurfaceDraft` | SurfaceCleanupSettings.kt:103-138,336-340 | 否 |
| N32 | 通知摘要统计 | "当前通知 n 条；可撤销 m 条" | `R.string.surface_active_count` | SurfaceCleanupSettings.kt:314-318 | 否 |
| N33 | 通知监听服务生命周期 | 服务声明、连接/断开、通知发布/移除回调 | `ListCleanerNotificationListener`(551-561)；`AndroidManifest.xml:88-93` | 服务层（无 UI） | 否（服务仍在，无 UI 消费） |

---

# 统计

| 域 | 总数 | 覆盖 | 部分 | 未覆盖 |
|---|---|---|---|---|
| 组件清理（Component） | 62 | 2 | 18 | 42 |
| 表面清理（Surface） | 25 | 1 | 10 | 14 |
| 通知管理（Notification） | 33 | 0 | 1 | 32 |
| **合计** | **120** | **3** | **29** | **88** |

---

# 关键结论（供后续决策，不含修改）

1. **组件域断链**：`MainViewModel.ensureComponentsFresh()` / `refreshComponents()` 无任何调用者，V2 下组件扫描从不触发，`ComponentDimension` 实际恒为空列表。
2. **组件重命名恒清空**：`MainActivity.kt:316-322` 传 `withTileLabel(component, null)`，无输入对话框（`SystemTileRenameDialog.kt` 仍在仓库但零引用）。
3. **组件批量链路缺失**：`ComponentDimension` 的 `onSelect`/`selectedKeys` 未传，导致分组三态勾选、条目勾选、批量、进度、中断、确认、锁定全部不可达；`PendingSelectionDraft`、`PendingNavigationGuard`、`PendingSelectionConfirmation`、`BulkLockStore`（仅 ViewModel 内部引用）在 UI 层零引用。
4. **Surface 主开关越界**：`SurfaceDimension` 对 8 种 SurfaceKind 都渲染主开关，但 `SurfaceFilterConfig.validated()` 要求 `disabledCleanupSurfaces` 只能含 `SETTINGS_APPS`/`NOTIFICATION_SHADE`，其余 6 种切换会校验失败。
5. **Surface 逐 app 隐藏只减不增**：`MainActivity.surfaceGroups` 只列已隐藏应用，无法新增隐藏项；`onReorder` 未接线，4 个可排序表面无排序入口可用。
6. **通知域整体未迁移**：`NotificationCleanupController` 在 `ui/`、`ui/v2/` 零引用；14 类通知分类字符串、`strings_notifications_consolidated.xml` 全部零引用；但 `ListCleanerNotificationListener` 仍在 Manifest 注册。
7. **抽屉 5 项无落点**：`GlobalDrawer` 声明 8 项，`MainActivity` 只处理 PRIORITY/DIAGNOSTIC/APPEARANCE，PINNED/SURFACES/SPACES/BACKUP/ABOUT 落入 `else -> Unit`。