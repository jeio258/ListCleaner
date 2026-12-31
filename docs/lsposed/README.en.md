# List Cleaner

[简体中文](https://github.com/Xposed-Modules-Repo/com.yagay.ListCleaner/blob/main/README.md) | **English**

<!-- section:intro -->
LSPosed module for Android 12+ using modern libxposed API 102, package name `com.yagay.ListCleaner`. It manages system entry candidates (Share, Open with, Browser/Deep links, file pickers, text processing, etc.), and app components and Quick Settings tiles through Root. Repository: [jeio258/ListCleaner](https://github.com/jeio258/ListCleaner). Upstream baseline reference: [yagay/ListCleaner](https://github.com/yagay/ListCleaner).

[Download module](https://github.com/Xposed-Modules-Repo/com.yagay.ListCleaner/releases/latest) · [Source and full documentation](https://github.com/jeio258/ListCleaner) · [Report an issue](https://github.com/jeio258/ListCleaner/issues)

<!-- section:requirements -->
## Requirements

- Android 12 or newer.
- Rule filtering, text processing and priority ordering require a framework supporting modern libxposed API 102. Enable the module and configure its scope.
- Enabling/disabling components and batch-resetting components require Root (KernelSU, Magisk, etc.). Enabling LSPosed does not grant Root.
- Tile renaming requires an active SystemUI hook.

<!-- section:features -->
## Features

- Four home tabs: Share menu, Components, Tiles, Text menu. Global functions live in the left drawer.
- Share menu and Text menu show App cards; tapping an App opens its feature page. The App panel shows only feature segments that exist for that App.
- Components and tiles write through Root and read back system state; batch changes are staged and confirmed; unavailable Root access shows a notice.
- User spaces isolate rules, priorities, component state and locks. Supports JSON backup/import, notification filtering, appearance settings, diagnostics and LSPosed scope.
- Priority ordering is enabled only for entry categories with a runtime consumer path; final order depends on the system or vendor UI.

<!-- section:usage -->
## Usage

- Select entries or text items in an App panel and apply from the bottom pending bar; an impact preview is shown before applying and undo is available for 8 seconds.
- Component and tile inline switches write immediately; checkboxes stage target states and submit after “Apply changes”.
- Uninstalling or clearing app data does not restore disabled components. Export a backup and re-enable components before uninstalling as needed.

### Ordering support

- **SUPPORTED**: Share, Multi-share, Send to, Open with, Edit, Pick, Browser, Deep links, Dial, Get content, Open document, Create document, Take photo, Capture video, Record audio, Text processing, Input method, Storage locations.
- **PARTIAL (depends on OEM UI)**: Document provider, Direct Share, Long-press shortcut items, Home, Assistant, Autofill, Accessibility, VPN, Print, NFC HCE, Call screening, Dream.
- **UNSUPPORTED**: Photo source, Notification listener, Wallpaper, retired Launcher Shortcut and Credential Provider.

<!-- section:release -->
Official releases use a fixed signing certificate; Debug builds signed differently may not update in place. Export a backup before upgrading.

<!-- section:feedback -->
When reporting an issue, include the Android version, device model, framework version and reproduction steps. Review the diagnostic package before sharing it because it may contain app lists and logs.
