#!/usr/bin/env python3
"""Guard the object-first UI contract: one Material control set, no legacy navigation.

The object-first UI replaced the former five-tab shell. This check therefore asserts the
structure that exists now (app list -> app control panel -> three dimensions, plus drawer
layers) and rejects any reintroduction of the retired shell.
"""
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parents[1] / "app/src/main/java/com/yagay/ListCleaner/ui"
errors = []

direct_button = re.compile(
    r"(?<![A-Za-z0-9_])(?:Button|OutlinedButton|TextButton|IconButton|FilterChip|InputChip)\s*\("
)
direct_card = re.compile(r"(?<![A-Za-z0-9_])(?:Card|OutlinedCard|ElevatedCard)\s*\(")

# 1) Retired shell must not come back in any form.
RETIRED_FILES = (
    "MainTabs.kt", "MainControls.kt", "SurfaceManagementTab.kt", "SettingsCenterHome.kt",
    "SettingsNavigation.kt", "SettingsSections.kt", "PriorityDialog.kt",
    "RootComponentsScreen.kt", "WorkspaceCategorySelector.kt", "UnifiedCleanupList.kt",
    "ListsV2Controls.kt", "ListsEditorScaffold.kt", "ClassicListLayout.kt",
    "FlatListDesign.kt", "HomeLayoutPolicy.kt", "AppListRows.kt",
    "EntryManagedSurfaceEditor.kt", "SurfaceCleanupSettings.kt", "SettingsWidgets.kt",
    "TileScreen.kt", "TextScreen.kt", "TileRenameDialog.kt", "TextRenameDialog.kt",
)
for name in RETIRED_FILES:
    if (root / name).exists():
        errors.append(f"{name}: retired shell file is back; the object-first UI replaced it")

RETIRED_SYMBOLS = ("Destination.", "NavigationBar(", "NavigationBarItem(", "BottomNavigation",
                   "TextHomePage(", "TileHomePage(", "allTextRuleIds(")
for file in sorted(root.glob("*.kt")):
    source = file.read_text(encoding="utf-8")
    for line_no, line in enumerate(source.splitlines(), 1):
        code = line.split("//", 1)[0]
        for symbol in RETIRED_SYMBOLS:
            if symbol in code:
                errors.append(f"{file.name}:{line_no}: retired navigation {symbol}")

# 2) The object-first tree: app list is the only root, one panel hosts three dimensions.
required = {
    "MainActivity.kt": [
        "ObjectFirstHost(", "AppListScreen(", "AppControlPanel(", "GlobalDrawer(",
        "ImpactPreviewDialog(", "PriorityScreen(", "DiagnosticScreen(",
        "openedPackage", "Dimension.ENTRY", "GlobalLayer.PRIORITY",
    ],
}
for name, needles in required.items():
    source = (root / name).read_text(encoding="utf-8")
    for needle in needles:
        if needle not in source:
            errors.append(f"{name}: object-first host missing {needle}")

v2_required = {
    "V2Theme.kt": ["object V2Theme", "fun colors(", "minTouchTarget"],
    "V2Scaffold.kt": ["fun V2Scaffold(", "ModalNavigationDrawer(", "ModuleHealth"],
    "AppCard.kt": ["fun AppCard(", "semanticGroupCount", "combinedClickable("],
    "AppListScreen.kt": ["fun AppListScreen(", "UiFilter", "orderAppsByPinThenName",
                         "appDimensionCount", "showLockFilter"],
    "AppControlPanel.kt": ["fun AppControlPanel(", "enum class Dimension",
                           "SaveableStateHolder", "V2bDimensionSwitch(", "Dimension.TILE"],
    "EntryDimension.kt": ["fun EntryDimension(", "entryGroup()", "readableLabel()"],
    "ComponentDimension.kt": ["fun ComponentDimension(", "ComponentItemUi", "selectedKeys"],
    "GlobalDrawer.kt": ["fun GlobalDrawer(", "DrawerItemId", "rememberGlobalDrawerItems("],
    "PriorityScreen.kt": ["fun PriorityScreen(", "AppLabelUi"],
    "DiagnosticScreen.kt": ["fun DiagnosticScreen(", "onToggleRecording", "confirmed"],
    "SelectionOverlay.kt": ["fun ImpactPreviewDialog(", "fun UndoBar(", "ImpactItemUi"],
}
for name, needles in v2_required.items():
    path = root / name
    if not path.exists():
        errors.append(f"{name}: missing from the object-first UI")
        continue
    source = path.read_text(encoding="utf-8")
    for needle in needles:
        if needle not in source:
            errors.append(f"{name}: missing {needle}")

# 3) One shared Material control set; no direct Material buttons or cards in screens.
for file in sorted(root.glob("*.kt")):
    if "top.yukonga.miuix" in file.read_text(encoding="utf-8"):
        errors.append(f"{file.name}: legacy dual-theme code is not allowed")

for file in sorted(root.glob("*.kt")):
    if file.name in ("AdaptiveWidgets.kt", "CompactCategoryButton.kt"):
        continue
    for line_no, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
        code = line.split("//", 1)[0]
        if direct_button.search(code):
            errors.append(f"{file.name}:{line_no}: use the shared Adaptive material control")
        if "Icons.AutoMirrored.Rounded.ArrowBack" in code:
            errors.append(f"{file.name}:{line_no}: use AdaptiveBackButton")

# 4) Action colours stay centralized.
for file in sorted(root.glob("*.kt")):
    if file.name == "MaterialActionColors.kt":
        continue
    for line_no, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
        code = line.split("//", 1)[0]
        if "ButtonDefaults.TextButtonContentPadding" in code:
            continue
        if re.search(r"\b(?:ButtonDefaults|IconButtonDefaults|FilterChipDefaults|NavigationBarItemDefaults)\s*\.", code):
            errors.append(f"{file.name}:{line_no}: use MaterialActionColors for action colours")

# 5) Shared popup geometry must stay flat.
popups = (root / "AdaptivePopups.kt").read_text(encoding="utf-8")
for expected in ("shape = RoundedCornerShape(V2Theme.Radius.dialog)", "shadowElevation = 0.dp",
                 "tonalElevation = 0.dp", "border = BorderStroke(",
                 "FlatPopupMenu(",
                 "FlatPopupFooter(", "PopupPositionProvider", "PopupProperties("):
    if expected not in popups:
        errors.append(f"AdaptivePopups.kt: shared modal geometry missing {expected}")
dialogs = (root / "V2DialogWidgets.kt").read_text(encoding="utf-8")
for expected in ("fun V2DialogHeader(", "fun V2DialogStatRow(", "fun V2DialogList(",
                 "fun V2DialogFooter("):
    if expected not in dialogs:
        errors.append(f"V2DialogWidgets.kt: shared dialog component missing {expected}")
if "import androidx.compose.material3.DropdownMenu\n" in popups:
    errors.append("AdaptivePopups.kt: old Material DropdownMenu used")

# 6) Business policies extracted out of the retired screens must stay reachable.
for name, needles in {
    "BackupAndPinnedPolicy.kt": ["fun defaultSpaceImportMapping("],
}.items():
    path = root / name
    if not path.exists():
        errors.append(f"{name}: extracted business policy missing")
        continue
    source = path.read_text(encoding="utf-8")
    for needle in needles:
        if needle not in source:
            errors.append(f"{name}: missing {needle}")

# 6b) The four home tabs, the global tile page and the global text page keep their
# structural contracts: one shared filter row with the trailing action, one drag handle
# implementation and the tile/text rows rendered from the same component row.
structure = {
    "ui/HomeTabs.kt": ["enum class HomeTab", "SHARE_MENU", "COMPONENT", "TILE", "TEXT",
                       "fun HomeTabBar("],
    "ui/ComponentListScreen.kt": ["fun ComponentListScreen(", "data class ComponentRowUi(",
                                  "fun componentRowMatches(", "ReorderHandle(",
                                  "V2bClassName(", "V2bTag("],
    "ui/ReorderDrag.kt": ["fun Modifier.dragHandle(", "fun ReorderHandle(",
                          "rememberUpdatedState(", "fun reorderVisibleIds("],
    "ui/ComponentDimension.kt": ["fun ComponentDimension(", "ComponentItemUi", "selectedKeys",
                                 "fun ComponentFilterRow(", "labelOf:",
                                 "fun componentReadableLabel(", "isLetterOrDigit()"],
    "ui/FeatureAppListScreens.kt": ["fun FeatureAppListScreen(", "data class FeatureAppCardUi(",
                                   "fun featureCardMatches("],
    "ui/MainActivity.kt": ["HomeTab.TEXT -> FeatureAppListScreen(", "HomeTab.TILE -> FeatureAppListScreen(",
                           "private fun textFeatureCards(", "private fun tileFeatureCards(",
                           "private fun tileRows("],
}
for name, needles in structure.items():
    path = root / Path(name).name
    if not path.exists():
        errors.append(f"{name}: missing home tab structure file")
        continue
    source = path.read_text(encoding="utf-8")
    for needle in needles:
        if needle not in source:
            errors.append(f"{name}: missing {needle}")

# 7) Localization parity for the object-first strings.
res = Path(__file__).resolve().parents[1] / "app/src/main/res"
for name in ("strings_v2.xml", "strings_v2b.xml", "strings_v2c.xml"):
    en = res / "values" / name
    zh = res / "values-zh" / name
    if not en.exists() or not zh.exists():
        errors.append(f"{name}: missing locale file")
        continue
    en_keys = set(re.findall(r'<string name="([^"]+)"', en.read_text(encoding="utf-8")))
    zh_keys = set(re.findall(r'<string name="([^"]+)"', zh.read_text(encoding="utf-8")))
    if en_keys != zh_keys:
        errors.append(f"{name}: locale key mismatch en-only={sorted(en_keys - zh_keys)} "
                      f"zh-only={sorted(zh_keys - en_keys)}")

if errors:
    print("\n".join(errors), file=sys.stderr)
    sys.exit(1)
print("Object-first UI structure, shared controls and localization OK")
