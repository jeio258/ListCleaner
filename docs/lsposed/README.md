# 列表清理 · List Cleaner

**简体中文** | [English](https://github.com/Xposed-Modules-Repo/com.yagay.ListCleaner/blob/main/README.en.md)

<!-- section:intro -->
面向 Android 12+ 的 LSPosed 模块（modern libxposed API 102），包名 `com.yagay.ListCleaner`。管理分享、打开方式、浏览器/深度链接、文件选择、文本处理等系统入口；通过 Root 管理应用组件与快捷设置磁贴。项目仓库：[jeio258/ListCleaner](https://github.com/jeio258/ListCleaner)。上游基线引用：[yagay/ListCleaner](https://github.com/yagay/ListCleaner)。

[下载模块](https://github.com/Xposed-Modules-Repo/com.yagay.ListCleaner/releases/latest) · [源码与完整说明](https://github.com/jeio258/ListCleaner) · [问题反馈](https://github.com/jeio258/ListCleaner/issues)

<!-- section:requirements -->
## 使用要求

- Android 12 及以上。
- 规则过滤、文本处理和优先排序需要支持 modern libxposed API 102 的框架；启用模块并配置作用域。
- 组件启用/禁用和批量恢复默认需要 Root（KernelSU、Magisk 等）。仅启用 LSPosed 不等于授予 Root。
- 磁贴重命名需要运行中的 SystemUI Hook。

<!-- section:features -->
## 功能

- 首页四个标签：分享菜单、组件、磁贴、文本处理。全局功能位于左侧抽屉。
- 分享菜单与文本处理按 App 显示卡片；进入 App 功能页后管理该 App 的条目，App 面板只显示实际存在的功能段。
- 组件与磁贴管理通过 Root 写入，写入后回读系统状态；批量操作先暂存并确认，Root 不可用时显示提示。
- 多用户空间隔离规则、优先级、组件状态与锁；支持 JSON 备份与导入、通知过滤、外观设置、诊断与 LSPosed 作用域页面。
- 优先级排序仅对存在运行时消费路径的入口分类开放；最终顺序受系统或厂商界面影响。

<!-- section:usage -->
## 使用说明

- 在 App 面板中勾选入口或文本项后，通过底部待应用条确认；提交前显示影响范围，8 秒内可撤销。
- 组件与磁贴行内开关立即写入；复选框只暂存目标状态，点击“应用变更”后提交。
- 卸载或清除应用数据不会恢复已禁用的组件，卸载前请导出备份并按需启用组件。

### 排序支持

- **SUPPORTED**：分享、多文件分享、发送到、打开方式、编辑、选择、浏览器、深度链接、拨号、获取内容、打开文档、创建文档、拍照、录像、录音、文本处理、输入法、存储位置。
- **PARTIAL（依赖 OEM 界面）**：文档提供方、Direct Share、长按快捷方式项、桌面、助手、自动填充、无障碍、VPN、打印、NFC HCE、来电筛选、屏保。
- **UNSUPPORTED**：图片源、通知监听、壁纸、已退役的 Launcher Shortcut 与 Credential Provider。

<!-- section:release -->
正式版使用固定发布签名；不同签名的 Debug 版本可能无法覆盖安装。升级前建议备份规则。

<!-- section:feedback -->
反馈问题时请提供 Android 版本、设备型号、框架版本与复现步骤；分享诊断包前请检查其中的应用列表与日志。
