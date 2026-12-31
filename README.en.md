# List Cleaner

[简体中文](README.md) | **English**

List Cleaner is an LSPosed module for Android 12 and newer using modern libxposed API 102, with package name `com.yagay.ListCleaner`. It manages Android system entry candidates (Share, Open with, Browser/Deep links, file pickers, text processing, etc.), app components and Quick Settings tiles through Root, per-user-space configuration, backup and restore, notification filtering and diagnostics.

Repository: [jeio258/ListCleaner](https://github.com/jeio258/ListCleaner). Upstream baseline reference: [yagay/ListCleaner](https://github.com/yagay/ListCleaner).

[Download](https://github.com/jeio258/ListCleaner/releases/latest) · [Issues](https://github.com/jeio258/ListCleaner/issues)

## Requirements

- Android 12 or newer.
- Rule filtering, text processing and priority ordering require a framework supporting modern libxposed API 102. Enable the module and configure its scope.
- Enabling/disabling components and batch-resetting components require Root (KernelSU, Magisk, etc.). Enabling the LSPosed module does not grant Root.
- Tile renaming requires an active SystemUI hook.
- Chinese environments display “列表清理”; other locales display “List Cleaner”.

## Features

### Home and app layers

- Four home tabs: Share menu, Components, Tiles, Text menu.
- Left drawer: Priority order, User spaces, Backup and restore, Scan and list settings, Appearance, Diagnostics, Notifications, LSPosed scope, About.
- All four tabs show App cards and open an App feature page. Tiles and Text menu list only Apps that have the feature in the current space; Apps without content do not appear.
- The App control panel shows only feature segments that exist for that App (Share menu / Text menu); when only one feature exists no segment switch is shown. Opening from Components or Tiles shows the App component page or tile page respectively.
- Cards use two columns from 600dp width. Lists provide search, counts and empty states.

### Share menu and text processing

- Share-menu App cards show rule count, semantic group count, hidden count and a lock button; they support All/Hidden/Visible/Locked filters, pull-to-refresh, long-press pin/unpin and the options menu action “Restore all hidden entries” (confirmation required).
- Share entries cover the selectable `IntentKind` types (31 of 33; retired `LAUNCHER_SHORTCUT` and `CREDENTIAL_PROVIDER` are hidden) and are grouped into 7 semantic groups. Rows provide selection, lock and a foldable class name; duplicate titles in one App show the kind suffix; unreadable class names are shown as “Unrecognised entry” and can be renamed.
- Cleanup mode (Hide selected / Show selected only / Show all) applies to all Apps in the current user space and requires confirmation; the view filter only changes visible rows. Selection changes enter the bottom pending bar; applying shows affected Apps and rules, writes after confirmation and allows undo for 8 seconds.
- “Test the real system page” is available; long-pressing an orderable entry opens the priority position picker.
- Text menu shows App cards with entry count and hidden count and opens that App's text-processing page; it also appears as an App panel segment when the App has text entries. It supports search, filters, select all, staged hide/show, drag reorder, rename up to 20 characters, lock and reset to default (current App only, confirmation required).
- Rules are applied through Resolver/system_server hooks. Direct Share follows Share cleanup. Browser and Deep links are separate entry categories. Long-press shortcuts and storage locations use runtime observation and read-only discovery and only filter candidates; they do not modify components or files. Unknown result shapes fail open.

### Components and tiles (Root)

- The Components tab lists only Apps that declare non-tile components. It supports kind filters (Home screen entries, Shortcuts, Widgets, Device controls, Account authenticators), status filters (All/Disabled/Enabled/Locked), search and global reset to default (Root, confirmation required). Tapping an App opens its component page with per-App management, staged batch submission and reset.
- Inline switches write through Root and read back system state. Checkboxes stage a batch target state; applying shows a confirmation (action, count, skipped rows, system-app warning) and supports stopping remaining rows. Missing or timed-out Root access shows a notice and never reports success.
- Component discovery prefers public APIs (PackageManager, AppWidgetManager, LauncherApps, ControlsProviderService, AccountAuthenticator) and falls back on failure. The persisted disabled policy is enforced by an LSPosed/system_server discovery filter; reconciliation runs after boot, user unlock, settled startup and package install/update. Core system components, SystemUI, List Cleaner itself and components of fully disabled Apps are read-only.
- The Tiles tab lists Apps with `TileService` tiles (tile count, disabled count, lock). Tapping an App opens its tile page with search, status filters, select all, staged batch changes, switches, rename (up to 64 characters, SystemUI hook required), lock and drag reorder. Tiles have no reset-to-default action.
- Disabling components affects launcher entries, existing tiles/widgets and device controls; re-enabling does not guarantee restoring the original position. Clearing app data or uninstalling the module does not revert component disabled states in the system.

### Priority and ordering

- Priority is stored per user space × entry category. Long-pressing an orderable entry in the App panel lets you pick an insertion position or clear priority; the drawer “Priority order” page switches categories, drags or moves rows, removes entries, applies/discards drafts and resets a category (confirmation required). Save conflicts ask to reload.
- Priority editing is enabled only for categories with a runtime consumer path; see “Ordering support” at the end.
- Final order depends on the system or vendor UI. Storage locations reuse the DocumentsUI roots/sidebar hooks; Dream uses the Settings `DreamBackend.getDreamInfos()` hook and skips safely when the method is absent.

### Backup and restore

- Multi-space backups use JSON format v14 and can read older backups from v1. Export selects spaces and optionally includes a Root-disabled component reference list.
- Import shows backup version, source space count, rule count and reference record count before mapping each source space to a destination (skip allowed; duplicate targets rejected). Only mapped destination spaces have rules and ordering replaced. Importing does not run Root commands or restore component states/protection policies.
- Backups contain rules, cleanup modes, priority ordering, browser/deep-link and notification filter configuration. Local UI preferences and pin order are not included in multi-space backups.

### Notifications

- Notifications requires notification listener access. The page lists posted notifications grouped by package with channel, type, user space and protected state, and supports dismissing selected notifications.
- Notifications can be hidden by type (Messages, Email, Calls, Alarms, Services, Progress, Reminders, Events, Social, Transport, Promotions, System, Other) and by channel (channels can be locked); Apps can be hidden from the shade with a master switch. Hiding changes shade visibility only and does not dismiss notifications.

### Appearance, settings and diagnostics

- Appearance sets colour mode (System/Light/Dark), accent (System/Blue/Green/Purple/Custom `#RRGGBB`), density (Compact/Standard/Spacious), app icons and package names. These settings affect local UI only.
- Scan and list settings configures component scan strategy (Smart/Manual/On every entry), proactive shortcut discovery mode and candidate types, background App Link scanning, default list filter, remember-filters and reset to default (rules, locks and priorities are not changed).
- Diagnostics shows module injection/version/system confirmation, runtime counters, diagnostic mode, multi-space log recording, final open-method preview, summary/full diagnostic ZIP export and copy summary. The full package contains unmasked rules, targets and logs.
- LSPosed scope shows authorized/recommended/missing scope, running-target compatibility and detection warnings, with re-check and request-missing-scope actions. `android` provides the Resolver UI; `system` handles global query filtering.

## Usage

1. Download and install the APK from [Releases](https://github.com/jeio258/ListCleaner/releases/latest).
2. Enable List Cleaner in a module manager supporting API 102, configure its scope and restart as prompted.
3. Use the four home tabs to manage Share menu, Components, Tiles and Text menu; use the left drawer for global functions.
4. Apply rule changes from the bottom pending bar; component and tile inline switches write immediately, while checkbox changes are submitted after “Apply changes”.
5. Switch Android user spaces under Drawer → User spaces. Export a backup before uninstalling and re-enable disabled components as needed.

## Notes and limitations

- Entry and component scans depend on Intents, package visibility, Launcher permissions, DocumentsUI caches and vendor implementations. Explicitly targeted calls, custom share panels and app-private shortcuts may bypass hooks.
- If system_server still runs an older hook after an APK update, restart affected processes or the device; Diagnostics and Scope show running-target status.
- APKs with different signatures may not install over each other; export a backup before upgrading.
- Clearing app data or uninstalling does not restore disabled components.

## Build

Requires Java 17 and Android SDK (Compile/Target SDK 37, Min SDK 31).

```bash
bash ./gradlew :app:assembleDebug
bash ./gradlew :app:testDebugUnitTest
bash ./gradlew :app:assembleRelease
```

Localization notes: [docs/LOCALIZATION.en.md](docs/LOCALIZATION.en.md). Signing and release process: [docs/RELEASE.en.md](docs/RELEASE.en.md).

### Ordering support

- **SUPPORTED**: Share, Multi-share, Send to, Open with, Edit, Pick, Browser, Deep links, Dial, Get content, Open document, Create document, Take photo, Capture video, Record audio, Text processing, Input method, Storage locations (Document Root).
- **PARTIAL (depends on OEM final UI)**: Document provider, Direct Share, Long-press shortcut items, Home, Assistant, Autofill, Accessibility, VPN, Print, NFC HCE, Call screening, Dream.
- **UNSUPPORTED**: Photo source, Notification listener, Wallpaper, retired Launcher Shortcut and Credential Provider.
