# List Cleaner

[简体中文](README.md) | **English**

List Cleaner is a modern libxposed API 102 module for Android 12+ (package `com.yagay.ListCleaner`) with an app-first, object-first interface. It cleans system entry candidates such as Share, Open with, deep links, file pickers and text processing; with Root access it can also manage app components including launcher icons, shortcut-creation entries, widgets, device controls and account authenticators. Home has four fixed tabs **Share menu / Components / Tiles / Text menu**, while cross-app capabilities live in the left global drawer.

[Download](https://github.com/yagay/ListCleaner/releases/latest) · [Issues](https://github.com/yagay/ListCleaner/issues) · [Telegram](https://t.me/LISTCLEANER)

## Telegram Channel

Follow **@LISTCLEANER** for release updates, usage tips, and related news.

[Join Telegram channel @LISTCLEANER](https://t.me/LISTCLEANER)

<p align="center">
  <a href="https://t.me/LISTCLEANER">
    <img src="docs/telegram-channel.jpg" alt="List Cleaner Telegram channel QR code" width="360">
  </a>
</p>

## Requirements

- Android 12 or newer.
- **Rule filtering, cleanup modes, text processing and priority ordering** require a framework supporting **modern libxposed API 102**. Enable the module and configure its scope; legacy Xposed APIs and frameworks that only support older APIs are not supported.
- **Component and tile management**: scanning and viewing component lists is read-only and does not change system state; actually enabling/disabling components and batch resetting to default require Root, granted to List Cleaner as `su` in KernelSU, Magisk or another Root manager. Enabling the LSPosed module alone does not grant Root. Tile renaming additionally needs a running SystemUI hook.
- Package name: `com.yagay.ListCleaner`. Chinese environments display “列表清理”; other locales display “List Cleaner”.

## Features

The interface uses a single object-first tree: **Home (four tabs) → tap an App to open its control panel (the Share menu | Text menu segments; opening from the Components tab instead shows that App's standalone component page)**. Cross-app functions are reached from the left drawer. The legacy bottom navigation, nested Entry/Component pages and Favorite categories have been removed.

### Home and navigation

- The top bar shows the page title, the module-status dot and the drawer button on the left. When unapplied rule changes exist, a fixed bottom bar offers “Apply N / Discard”.
- The left global drawer always contains **Priority order, User spaces, Backup and restore, Scan and list settings, Appearance, Diagnostics, Notifications, LSPosed scope** and **About**. The top of the drawer shows the current Android user space; switching spaces changes the data source of the whole object tree, and rules, ordering, component state and locks are isolated per space.
- Home has four fixed top-level tabs: **Share menu / Components / Tiles / Text menu**. Each keeps its own list scroll, search and filter state. Tiles and Text menu use the same app-card layer as the other tabs and only list Apps that have the corresponding feature in the current space; tapping a card opens that App's standalone feature page.
- At widths of 600dp or more (tablets/landscape), app card grids automatically switch to two columns; all rows and primary controls keep a touch target of at least 44dp. The theme supports system/light/dark colour modes and a custom accent color.

### Share-menu cleanup

- **Home → Share menu** groups apps into cards showing the app icon, name, package name (controlled by appearance options), `N rules · M semantic groups`, the hidden count and a lock button. Pull-to-refresh, search by app name or package name, and an **All / Hidden / Visible / Locked** filter are available; empty, loading, failed scan and partial-scan failure states all show an explicit message and retry action.
- Long-pressing an app card opens **Pin to top / Unpin from top**. Pinned apps lead in pin order and the rest sort by name. Pinning is only a local display preference; it is not written into rule backups and is not the same as priority ordering.
- The options menu at the end of the filter row offers **Restore all hidden entries** (with confirmation): it restores hidden entries of every App in the current space while keeping locked entries intact.
- Tapping an App opens the **App control panel** with its icon, name and package name in the header. Only features the App actually has are shown (Share menu / Text menu). When both segments exist the segment switch is rendered; when only one exists no switch is rendered and that feature is shown directly. Empty feature segments and empty cards never appear. Opening from the Components or Tiles tab shows that App's standalone component page or tile page.
- **Share menu segment**: selectable entry kinds are folded into 7 semantic groups (Share, Open, Files, Desktop, Input, System, Personalization), and the list itself renders flat rows. Covered kinds include Share, Multi-share, Send to, Open with, Browser, Deep links, Dial, Edit, Get content, Pick, Open document, Create document, Take photo, Capture video, Record audio, Document provider, Storage locations, Photo source, Home, Assistant, Long-press shortcut, Text processing, Input method, Autofill, Notification listener, Accessibility, VPN, Print, NFC HCE, Call screening, Wallpaper and Dream. The retired legacy Launcher Shortcut and Credential Provider kinds are no longer selectable and remain only for deserialization compatibility.
- Each row leads with a readable label, followed by a kind tag, a tappable folded class name and a lock button. Duplicate titles are disambiguated with the action kind, and unreadable obfuscated class names are marked as unrecognised entries. **Left/right swipes no longer toggle locks**: the row lock button toggles the lock. Locked entries or disabled groups are skipped by Select all and cannot be ticked directly until unlocked. Unlocked rows show no lock marker, and lock state never changes selected state or priority order.
- **View filter and cleanup mode are independent**: the view filter (All / Hidden / Visible / Locked) only decides which rows are listed and follows applied rules only (staged ticks do not move rows before Apply). The **cleanup mode** (Hide selected / Show selected only / Show all) applies to every App in the current Android user space and must be confirmed before changing; a hint below shows how many entries are affected. Hide selected hides ticked entries from system menus; Show selected only keeps just the ticked entries (with no selection in a category, all remain visible); Show all suspends filtering while preserving saved selections.
- Row checkboxes stage hide/show changes. The filter row also provides a two-state **Select all / Deselect all** action and **Reset to default** (confirmed; clears the App's share-menu hidden entries, and hidden entries can be undone within 8 seconds). Changes first collect in the cross-app bottom “Apply N” bar. Tapping it opens an **impact preview** (how many Apps and rules will be affected, with an item list); confirming writes the rules and offers an 8-second Undo bar, while Discard drops the staged changes.
- **Runtime behaviour**: on Android 11+, Direct Share targets follow normal Share cleanup; Browser handles generic web candidates while Deep links filters App Link candidates and inherits the category's generic rules. Long-press shortcuts and storage locations are backed by system_server hooks and read-only proactive discovery and only filter the matching system candidates; they **do not disable app components or delete shortcuts or files**. Unknown or vendor-private result shapes fail open so unrecognised candidates are preserved instead of being accidentally removed. Calls with an explicitly targeted Intent and app-built share panels may not be affected by the hooks.
- At the top of the App control panel's Share menu segment, **Test the real system page** opens the actual Android page for an entry kind and reports what the device returned after you return. Kinds without a public Android list report “not supported”, and read failures show the actual error.

### Text processing

- **Home → Text menu** groups Apps into cards and lists only Apps that actually have `PROCESS_TEXT` entries in the current space, showing `N text entries`, the hidden count and a lock control; search by App/package name and an **All / Hidden / Visible / Locked** filter are available. Apps without text entries never appear.
- Tapping an App opens **that App's text-processing page** (the App control panel also shows the same Text menu segment when the App has text entries); the App card and subpage share one ordering and custom-name configuration. The subpage provides search over text entries, a count line and one shared row layout: drag handle, hide checkbox, entry name, folded class name, rename button and lock button.
- It supports staged hide/show, Select all / Deselect all and a **view filter (All / Hidden / Visible / Locked)**. Staged changes are committed together through the bottom “Apply N” bar and impact preview, with an 8-second undo after applying.
- **Drag reorder** long-presses the leading drag handle to reorder visible entries; entries hidden by search or filters keep their saved positions. **Rename** labels are limited to 20 characters: the dialog shows the original name, and clearing the field or tapping “Restore original” removes the custom name. **Reset to default** (confirmed) clears only that App's hidden entries, custom names and ordering configuration.
- Hiding is implemented by filtering `PROCESS_TEXT` candidates and never changes component enabled state. Custom names are read and applied by resolver/text-selection hooks; the final rendering depends on the OEM implementation.

### Priority ordering

- **Setting priority in the App panel**: long-press an entry row in the Share menu segment whose kind supports ordering to open a rank picker. It lists the Apps already prioritized in that category plus empty slots (`Position N · now: App` / `Position N · empty`), letting you insert at a position or tap “Clear priority”. Moving the same App removes it from its old position automatically; priority edits that would move a locked App are rejected.
- **Drawer → Priority order**: switch categories with the supported-kind chips to see the number of configured Apps, `Position N`, app names and package names. Each row provides a drag handle, Move up, Move down and Remove. Edits stay in a draft and are committed with **Apply / Discard** at the bottom; if the saved order changed elsewhere, the page reports “Order not applied” and asks you to reload the latest order. Category-level **Reset to default** clears the whole category's priority order after confirmation.
- Priority order is stored independently per **Android user space × entry category**; Apps without a configured priority sort by name. Whether a category is editable depends on runtime capability (see “Ordering support and system hooks” at the end); editable support does not guarantee that a vendor's system UI honours the order.

### Component management (Root)

- **Home → Components** lists only App cards that declare non-tile components, showing `N components · M kinds`, the disabled count and a lock switch. Pull-to-refresh and search by App/package name are available. Above the grid are **kind chips** (All components / Home screen entries / Shortcuts / Widgets / Device controls / Account authenticators; Tiles are excluded), **status filters** (All / Disabled / Enabled / Locked) and a global **Reset to default** in the options menu (confirmed; restores every App's components to the system default “enabled” through Root, skipping locked/protected/unavailable entries; it cannot be undone automatically).
- Tapping a card opens that App's **component page**, using the shared component list contract with kind chips, search, status filters, Select all / Deselect all and an App-only reset to default (confirmed, then written back as enabled through Root). Tiles never appear on this page; they are managed on the home “Tiles” tab.
- The inline **switch** immediately writes enable/disable through Root and reads back the system state. The **checkbox** only stages a batch target state (disable/enable); the bottom bar shows the pending count and an **Apply changes** action. Applying opens a batch confirmation dialog listing enable/disable counts, skipped entries (locked, unchanged or unavailable) and an extra warning when system apps are affected; during execution a progress bar and “Stop remaining” are shown. Missing, denied or timed-out Root access opens an explicit Root notice (grant `su` in KernelSU, Magisk or another Root manager; LSPosed authorization is separate) and never displays a false success state.
- **Component discovery** prefers standard public APIs with compatibility fallbacks: launcher entries use `ACTION_MAIN + CATEGORY_LAUNCHER`; widgets prefer the `AppWidgetManager` registry merged with manifest receivers as a fallback; shortcuts merge `LauncherApps` configuration activities with legacy `ACTION_CREATE_SHORTCUT`; device controls use `ControlsProviderService`; account authenticators use `AccountAuthenticator` services. Components record multiple discovery sources and are deduplicated, and caches are invalidated on package install/update/remove. A runtime capability handshake prevents calling newer discovery paths when the APK is newer than the hook running in system_server; failures fail open and keep the previous results.
- **Persistent disabling and restore protection**: List Cleaner also stores a desired-disabled policy and adds a second discovery filter in the LSPosed/system_server layer. If Android or vendor services temporarily restore a component during startup, protected launcher icons, tiles, shortcut-creation entries and widgets remain excluded from discovery results (List Cleaner's own queries bypass this filter so they stay manageable). `BOOT_COMPLETED`, user unlock, settled startup and app install/update events trigger reconciliation: only components whose policy says disabled but which are actually enabled are repaired; components already `DISABLED` do not receive redundant Root commands.
- **Protection and risks**: core system components, SystemUI, List Cleaner itself and components of fully disabled apps are displayed read-only. Root disabling and bulk locks are independent; disabling can affect launcher entries, existing tiles/widgets and device controls, and re-enabling does not guarantee restoration to the former position. Clearing List Cleaner data or uninstalling the module **does not revert** component disabled states written to the system; re-enable components as needed before uninstalling.

### Tiles

- **Home → Tiles** groups Apps into cards and lists only Apps that register at least one `TileService` tile in the current space, showing `N tiles`, the disabled count and a lock control; search by App/package name and an **All / Disabled / Enabled / Locked** filter are available. Apps without tiles never appear.
- Tapping an App opens **that App's tile page**, listing all tiles of that App. Each row shows the tile name, kind and state-source tags, a folded class name, plus the switch, rename, lock button and checkbox; the page supports search by tile, status filters, Select all / Deselect all and a pending batch bar. It does not offer “Reset to default” because tiles are controlled directly by their inline switches.
- **Rename** overrides the name SystemUI displays for the tile (up to 64 characters; clearing the field or “Restore original” removes the override). It does not rename the App or change what the tile does, and it needs an active SystemUI hook. Tiles and text entries share the same rename dialog.
- **Drag reorder** uses the leading drag handle to reorder tiles inside the current App and saves immediately in the current space's tile-order configuration; moving visible entries under search/filter does not disturb saved positions of hidden entries or other Apps' tile order.
- Inline switches write enable/disable through Root and read back system state immediately; batch checkboxes stage changes and submit them together after “Apply changes”. Locked rows cannot be ticked, dragged or edited.

### Backup and restore

- **Drawer → Backup and restore**: the export card lets you check one or more Android user spaces and optionally attach the Root-disabled component reference list. Exporting launches the system document creator for `application/json` and reports success or failure. The current multi-space backup format is **v14** and can also read older backups (from v1 onwards).
- The restore card opens a JSON file (maximum 2,000,000 characters). After reading, it shows `Backup version N · M source spaces`, a legacy single-space note when applicable, and each source space's rule count and Root reference record count. You then pick a destination space for each source (skip is allowed; each destination may be mapped only once, and duplicate choices show an error and disable import).
- Confirming restore replaces rules and ordering only in mapped destination spaces, leaving other spaces unchanged. **Importing never executes Root commands or restores actual disabled component states or protection policies.** Success or failure is reported with a Toast.
- Backups contain per-space rules, cleanup modes, priority ordering, browser/deep-link and notification filtering configuration. Local UI preferences such as appearance, list options and pinned order are not included in multi-space backups. Re-enable components manually before uninstalling as appropriate.

### Notification management

- **Drawer → Notifications** needs notification listener access. Without permission it offers a button to open the system notification access settings; when disconnected or a scan fails it explains why and lets you refresh manually.
- **Posted notifications** are grouped by package and show the channel, type and user space. Calls, alarms, services, ongoing and non-dismissible notifications are marked “Protected” and cannot be checked. Selecting rows and tapping “Dismiss selected” reports the actual dismissed count and skips protected or changed notifications.
- **Hide by notification type** supports checkboxes for Messages, Email, Calls, Alarms, Services, Progress, Reminders, Events, Social, Transport, Promotions, System and Other/unspecified. Matching notifications are hidden in the shade **without being dismissed**.
- **Notification channels** are listed per App with separate “Hide channel” and “Lock channel” switches. A locked channel keeps its hidden state and disables changes to its hide switch.
- **Hide apps in the shade** provides a shade-filter master switch plus per-App hide switches. Hidden Apps remain launchable and visible elsewhere; only their notifications disappear from the shade. Rules are stored per Android user space.

### Appearance and scan settings

- **Appearance page** (drawer): colour mode (System / Light / Dark), theme accent (System / Blue / Green / Purple / Custom `#RRGGBB`, with live validation), display density (Compact / Standard / Spacious), and the list options “Show app icons” and “Show package names”. Appearance only changes the UI, never rules, locks or priority order.
- **Scan and list settings page** (drawer):
  - **Component scan strategy**: Smart (scan when caches expire or installed packages change) / Manual (requires pull-to-refresh or manual refresh) / On every entry, with notes on caching, failure retry interval and performance impact.
  - **Proactive shortcut discovery**: timing (When scanning / Manual only / Off), switches for Direct Share candidates, Shortcut item candidates and “Scan App Links in background”, plus a “Scan all enabled categories” button.
  - **List defaults**: default view filter and whether to remember last-used filters. Defaults apply when the relevant page is reopened (some changes may require restarting the app).
  - **Restore default settings** (confirmed): resets display, list and scan preferences and restores the system colour mode without changing saved rules, locks or priority order.
- Every feature's “Reset to default” action sits in the same row as its filters/actions or in its options menu, resets only that feature and always requires confirmation. The Tiles page intentionally has no reset action.

### LSPosed scope and diagnostics

- **LSPosed scope page** (drawer): shows the authorized scope (package list), recommended scope and missing scope count, with “Re-check scope” and “Request missing scope” actions. It also lists running targets' compatibility states (Compatible / Restart required / Reloading / Load failed / Status not reported) and detection warnings. Unconfirmed hosts are not requested automatically, and the page reminds you not to expand the scope to all system apps; `android` provides the fallback Resolver UI while `system` handles global query filtering, and they cannot replace each other.
- **Diagnostics page** (drawer): shows module status (whether LSPosed injected, whether versions match, whether system_server confirmed the current configuration, with a reboot/system-framework-scope hint when unconfirmed), runtime counters (Intent query hits, app visibility filters, order rewrites, noting that ordering and some choosers run in separate processes so a zero count alone does not prove rules are inactive) and device ROM notes (MIUI/HyperOS, ColorOS family).
  - **Diagnostic mode**: records queried categories, matched rules and skip reasons with rate limiting to bound log size.
  - **Multi-space log recording**: records logs for all Android users; it keeps running after leaving the page and stops when tapped again. Recording files are included in the full diagnostic package.
  - **Preview final open method**: pick an actual file to inspect which Activity this device will finally use to open it.
  - **Export**: exports a summary diagnostic package or a full diagnostic package as ZIP (the full package contains unmasked rules, targets, process information and logs—review before sharing), and provides “Copy diagnostic summary” and “Refresh runtime status”.
- “Test the real system page” at the top of the App panel's Share menu segment opens the actual system page and reads back the result; see “Share-menu cleanup”.

### About

The About page shows the app name, version name and version code, developer `yagay`, and links to the source repository, Releases, issue tracker and Telegram channel.

## Getting Started

1. Download and install the APK from [Releases](https://github.com/yagay/ListCleaner/releases/latest), or build a local variant with the commands below. APKs with different signatures may not update in place; export a backup before upgrading.
2. Enable List Cleaner in a module manager supporting API 102, configure the recommended `system` and `android` scopes, and restart the affected processes or device as instructed by the framework.
3. Use the four home tabs to manage Share menu, Components, Tiles and Text menu; use the left drawer for Priority order, User spaces, Backup and restore, Appearance, Diagnostics, Notifications, LSPosed scope, Scan and list settings and About.
4. For Share menu and Text menu hiding changes, tick rows and tap the bottom “Apply N” bar; changes take effect after confirming the impact preview (undo is available for 8 seconds). Component and tile inline switches write through Root immediately, while batch checkbox changes are submitted together after “Apply changes”.
5. With multiple Android user spaces, switch the target under Drawer → User spaces; rules, ordering, component state and locks are isolated per space. Long-press shortcuts and storage locations are filtered through the LSPosed hook without disabling components; component management and rule filtering are independent.

## FAQ

**Nothing changes after toggling a component?**
Check that KernelSU, Magisk or another Root manager grants this app `su`, then retry as prompted. LSPosed authorization and Root authorization are separate. Component state is based on system read-back after an inline switch or “Apply changes”. If the change was written but the launcher/system UI still shows the old state, close and reopen that surface.

**Why is an app or entry missing from the list?**
Different Intents, package visibility, Launcher permissions, DocumentsUI caches and vendor implementations affect scan results. Custom share panels, app-private shortcuts and non-standard components may not be supported; explicitly targeted calls are also different from system candidate menus. Partial scan failures are reported separately as “Some Apps could not be scanned”.

**Why did a text or tile rename not take effect?**
Text renames depend on resolver/text-selection hooks, and tile renames depend on a running SystemUI hook; make sure modern libxposed API 102 hooks are loaded and restart affected processes as prompted. Clearing the field or tapping “Restore original” removes the custom name.

**Why do new surfaces such as long-press shortcuts or storage locations not work after installing a new build?**
These surfaces rely on system_server hooks and runtime discovery; an already-running old hook cannot gain new logic. After installing or updating the APK, restart the affected processes or device as requested by the module manager so the new hook generation loads.

**Why does an update report a signature conflict?**
Release builds use a fixed publishing signature; Debug or release APKs signed differently may not update in place. Export a backup before uninstalling and check whether any disabled components need to be re-enabled manually.

**Why are component disabled states, appearance or pinned apps not restored by a backup?**
Multi-space backups store per-space rules and filtering configuration. Root-disabled components are exported only as a reference list and importing never executes Root commands; local UI settings such as appearance, list preferences and pinned order are not part of multi-space backups.

## Build and Development

The project currently uses Java 17, Gradle 9.4.1, AGP 9.2.0, Compile/Target SDK 37, Min SDK 31, and libxposed API/Service 102.0.0. Install the corresponding Android SDK and configure the SDK path locally.

```bash
bash ./gradlew :app:assembleDebug
bash ./gradlew :app:testDebugUnitTest
bash ./gradlew :app:assembleRelease
```

Localization architecture and bilingual resource rules are documented in [Localization](docs/LOCALIZATION.en.md) (Chinese: [本地化说明](docs/LOCALIZATION.md)). Signing configuration and automated publishing are documented in [Release build documentation](docs/RELEASE.en.md) (Chinese: [Release 构建说明](docs/RELEASE.md)). Never commit private keys, signing passwords, or `local.properties`.

Development branches listed in `.github/workflows/build-debug.yml` (including `lists-audit-fix-20261031`) run Debug builds plus bilingual/localization/control-structure/source-localization checks when related source, documentation or build configuration changes. Releases are **manual only**: Markdown commits do not publish APKs, sync LSPosed or post to Telegram. Changes to `README.md` and `README.en.md` must keep their section structure and information aligned.

### Ordering support and system hooks

Entry ordering is exposed only for kinds whose runtime has a corresponding consumer path. Capabilities are classified as `SUPPORTED` (confirmed consumer path), `PARTIAL` (depends on the OEM's final UI) and `UNSUPPORTED` (not exposed; legacy saved values remain serialized but offer no editor):

- **SUPPORTED**: Share, Multi-share, Send to, Open with, Edit, Pick, Browser, Deep links, Dial, Get content, Open document, Create document, Take photo, Capture video, Record audio, Text processing, Input method, Storage locations (Document Root).
- **PARTIAL (depends on the OEM's final UI)**: Document provider, Direct Share, Long-press shortcut items, Home, Assistant, Autofill, Accessibility, VPN, Print, NFC HCE, Call screening, Dream.
- **UNSUPPORTED**: Photo source, Notification listener, Wallpaper, the retired Launcher Shortcut and Credential Provider.
- **Storage locations / Document Root** reuse the DocumentsUI roots query and final-sidebar hook to promote recognized locations according to saved priority while preserving system rows, separators and per-user slots; OEM DocumentsUI forks may differ. **Dream** orders candidates returned by Settings' `DreamBackend.getDreamInfos()` without changing the selected default dream or enabled state, and is skipped safely when the class or method is absent.
- **Editable support is not a guarantee of final UI order**: the system Sharesheet, launchers, role pickers and vendor UIs may reorder candidates again. Rules and ordering are stored independently per Android user space; new spaces default to Hide selected. Verify on the target device; passing CI is not proof of device compatibility.
