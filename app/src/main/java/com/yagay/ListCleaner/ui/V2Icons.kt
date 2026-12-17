package com.yagay.ListCleaner.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The Material Rounded icons this module renders, carrying the exact path data the
 * androidx.compose.material:material-icons-extended classes built.
 *
 * That artifact ships 11,105 icon classes (about 85 MB of bytecode) while this module uses 48.
 * Depending on it whole inflates every APK for icons nobody draws. Each property below is the
 * same glyph the original class produced, so the UI is unchanged; only the unused neighbours
 * are gone.
 */

internal val Icons.Rounded.AccessibilityNew: ImageVector
    get() = _roundedAccessibilityNew ?: materialIcon(
        name = "Rounded.AccessibilityNew",
    ) {
        materialPath {
            moveTo(20.75f, 6.99f)
            curveToRelative(-0.14f, -0.55f, -0.69f, -0.87f, -1.24f, -0.75f)
            curveToRelative(-2.38f, 0.53f, -5.03f, 0.76f, -7.51f, 0.76f)
            reflectiveCurveToRelative(-5.13f, -0.23f, -7.51f, -0.76f)
            curveToRelative(-0.55f, -0.12f, -1.1f, 0.2f, -1.24f, 0.75f)
            curveToRelative(-0.14f, 0.56f, 0.2f, 1.13f, 0.75f, 1.26f)
            curveToRelative(1.61f, 0.36f, 3.35f, 0.61f, 5f, 0.75f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineTo(9f)
            curveToRelative(1.65f, -0.14f, 3.39f, -0.39f, 4.99f, -0.75f)
            curveToRelative(0.56f, -0.13f, 0.9f, -0.7f, 0.76f, -1.26f)
            close()
            moveTo(12f, 6f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            close()
        }
    }.also { _roundedAccessibilityNew = it }

private var _roundedAccessibilityNew: ImageVector? = null

internal val Icons.Rounded.Apps: ImageVector
    get() = _roundedApps ?: materialIcon(
        name = "Rounded.Apps",
    ) {
        materialPath {
            moveTo(4f, 8f)
            horizontalLineToRelative(4f)
            lineTo(8f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(4f)
            close()
            moveTo(10f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            lineTo(4f, 16f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            lineTo(4f, 10f)
            verticalLineToRelative(4f)
            close()
            moveTo(10f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(4f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(10f, 8f)
            horizontalLineToRelative(4f)
            lineTo(14f, 4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _roundedApps = it }

private var _roundedApps: ImageVector? = null

internal val Icons.Rounded.ArrowDownward: ImageVector
    get() = _roundedArrowDownward ?: materialIcon(
        name = "Rounded.ArrowDownward",
    ) {
        materialPath {
            moveTo(11f, 5f)
            verticalLineToRelative(11.17f)
            lineToRelative(-4.88f, -4.88f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(6.59f, 6.59f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(6.59f, -6.59f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineTo(13f, 16.17f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            close()
        }
    }.also { _roundedArrowDownward = it }

private var _roundedArrowDownward: ImageVector? = null

internal val Icons.Rounded.ArrowUpward: ImageVector
    get() = _roundedArrowUpward ?: materialIcon(
        name = "Rounded.ArrowUpward",
    ) {
        materialPath {
            moveTo(13f, 19f)
            verticalLineTo(7.83f)
            lineToRelative(4.88f, 4.88f)
            curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-6.59f, -6.59f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineToRelative(-6.6f, 6.58f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineTo(11f, 7.83f)
            verticalLineTo(19f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            close()
        }
    }.also { _roundedArrowUpward = it }

private var _roundedArrowUpward: ImageVector? = null

internal val Icons.Rounded.Assistant: ImageVector
    get() = _roundedAssistant ?: materialIcon(
        name = "Rounded.Assistant",
    ) {
        materialPath {
            moveTo(19f, 2f)
            lineTo(5f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            lineToRelative(2.29f, 2.29f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineTo(15f, 20f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(13.88f, 12.88f)
            lineTo(12f, 17f)
            lineToRelative(-1.88f, -4.12f)
            lineTo(6f, 11f)
            lineToRelative(4.12f, -1.88f)
            lineTo(12f, 5f)
            lineToRelative(1.88f, 4.12f)
            lineTo(18f, 11f)
            lineToRelative(-4.12f, 1.88f)
            close()
        }
    }.also { _roundedAssistant = it }

private var _roundedAssistant: ImageVector? = null

internal val Icons.Rounded.AttachFile: ImageVector
    get() = _roundedAttachFile ?: materialIcon(
        name = "Rounded.AttachFile",
    ) {
        materialPath {
            moveTo(16.5f, 6.75f)
            verticalLineToRelative(10.58f)
            curveToRelative(0f, 2.09f, -1.53f, 3.95f, -3.61f, 4.15f)
            curveToRelative(-2.39f, 0.23f, -4.39f, -1.64f, -4.39f, -3.98f)
            verticalLineTo(5.14f)
            curveToRelative(0f, -1.31f, 0.94f, -2.5f, 2.24f, -2.63f)
            curveToRelative(1.5f, -0.15f, 2.76f, 1.02f, 2.76f, 2.49f)
            verticalLineToRelative(10.5f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            verticalLineTo(6.75f)
            curveToRelative(0f, -0.41f, -0.34f, -0.75f, -0.75f, -0.75f)
            reflectiveCurveToRelative(-0.75f, 0.34f, -0.75f, 0.75f)
            verticalLineToRelative(8.61f)
            curveToRelative(0f, 1.31f, 0.94f, 2.5f, 2.24f, 2.63f)
            curveToRelative(1.5f, 0.15f, 2.76f, -1.02f, 2.76f, -2.49f)
            verticalLineTo(5.17f)
            curveToRelative(0f, -2.09f, -1.53f, -3.95f, -3.61f, -4.15f)
            curveTo(9.01f, 0.79f, 7f, 2.66f, 7f, 5f)
            verticalLineToRelative(12.27f)
            curveToRelative(0f, 2.87f, 2.1f, 5.44f, 4.96f, 5.71f)
            curveToRelative(3.29f, 0.3f, 6.04f, -2.26f, 6.04f, -5.48f)
            verticalLineTo(6.75f)
            curveToRelative(0f, -0.41f, -0.34f, -0.75f, -0.75f, -0.75f)
            reflectiveCurveToRelative(-0.75f, 0.34f, -0.75f, 0.75f)
            close()
        }
    }.also { _roundedAttachFile = it }

private var _roundedAttachFile: ImageVector? = null

internal val Icons.Rounded.ChevronRight: ImageVector
    get() = _roundedChevronRight ?: materialIcon(
        name = "Rounded.ChevronRight",
    ) {
        materialPath {
            moveTo(9.29f, 6.71f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineTo(13.17f, 12f)
            lineToRelative(-3.88f, 3.88f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(4.59f, -4.59f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineTo(10.7f, 6.7f)
            curveToRelative(-0.38f, -0.38f, -1.02f, -0.38f, -1.41f, 0.01f)
            close()
        }
    }.also { _roundedChevronRight = it }

private var _roundedChevronRight: ImageVector? = null

internal val Icons.Rounded.Collections: ImageVector
    get() = _roundedCollections ?: materialIcon(
        name = "Rounded.Collections",
    ) {
        materialPath {
            moveTo(22f, 16f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            lineTo(8f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            close()
            moveTo(11.4f, 12.53f)
            lineToRelative(1.63f, 2.18f)
            lineToRelative(2.58f, -3.22f)
            curveToRelative(0.2f, -0.25f, 0.58f, -0.25f, 0.78f, 0f)
            lineToRelative(2.96f, 3.7f)
            curveToRelative(0.26f, 0.33f, 0.03f, 0.81f, -0.39f, 0.81f)
            lineTo(9f, 16f)
            curveToRelative(-0.41f, 0f, -0.65f, -0.47f, -0.4f, -0.8f)
            lineToRelative(2f, -2.67f)
            curveToRelative(0.2f, -0.26f, 0.6f, -0.26f, 0.8f, 0f)
            close()
            moveTo(2f, 7f)
            verticalLineToRelative(13f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(13f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(5f, 20f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(4f, 7f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            close()
        }
    }.also { _roundedCollections = it }

private var _roundedCollections: ImageVector? = null

internal val Icons.Rounded.Description: ImageVector
    get() = _roundedDescription ?: materialIcon(
        name = "Rounded.Description",
    ) {
        materialPath {
            moveTo(14.59f, 2.59f)
            curveToRelative(-0.38f, -0.38f, -0.89f, -0.59f, -1.42f, -0.59f)
            lineTo(6f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
            lineTo(18f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 8.83f)
            curveToRelative(0f, -0.53f, -0.21f, -1.04f, -0.59f, -1.41f)
            lineToRelative(-4.82f, -4.83f)
            close()
            moveTo(15f, 18f)
            lineTo(9f, 18f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(15f, 14f)
            lineTo(9f, 14f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(13f, 8f)
            lineTo(13f, 3.5f)
            lineTo(18.5f, 9f)
            lineTo(14f, 9f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            close()
        }
    }.also { _roundedDescription = it }

private var _roundedDescription: ImageVector? = null

internal val Icons.Rounded.DesktopWindows: ImageVector
    get() = _roundedDesktopWindows ?: materialIcon(
        name = "Rounded.DesktopWindows",
    ) {
        materialPath {
            moveTo(21f, 2f)
            lineTo(3f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(2f)
            lineTo(9f, 20f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-1f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(7f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(23f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 16f)
            lineTo(4f, 16f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(3f, 5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            close()
        }
    }.also { _roundedDesktopWindows = it }

private var _roundedDesktopWindows: ImageVector? = null

internal val Icons.Rounded.DragHandle: ImageVector
    get() = _roundedDragHandle ?: materialIcon(
        name = "Rounded.DragHandle",
    ) {
        materialPath {
            moveTo(19f, 9f)
            horizontalLineTo(5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(14f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(5f, 15f)
            horizontalLineToRelative(14f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineTo(5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
        }
    }.also { _roundedDragHandle = it }

private var _roundedDragHandle: ImageVector? = null

internal val Icons.Rounded.ExpandMore: ImageVector
    get() = _roundedExpandMore ?: materialIcon(
        name = "Rounded.ExpandMore",
    ) {
        materialPath {
            moveTo(15.88f, 9.29f)
            lineTo(12f, 13.17f)
            lineTo(8.12f, 9.29f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(4.59f, 4.59f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(4.59f, -4.59f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.38f, -1.03f, -0.39f, -1.42f, 0f)
            close()
        }
    }.also { _roundedExpandMore = it }

private var _roundedExpandMore: ImageVector? = null

internal val Icons.Rounded.Extension: ImageVector
    get() = _roundedExtension ?: materialIcon(
        name = "Rounded.Extension",
    ) {
        materialPath {
            moveTo(20.5f, 11f)
            horizontalLineTo(19f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3.5f)
            curveTo(13f, 2.12f, 11.88f, 1f, 10.5f, 1f)
            reflectiveCurveTo(8f, 2.12f, 8f, 3.5f)
            verticalLineTo(5f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            verticalLineToRelative(3.8f)
            horizontalLineTo(3.5f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f)
            reflectiveCurveToRelative(-1.21f, 2.7f, -2.7f, 2.7f)
            horizontalLineTo(2f)
            verticalLineTo(20f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(3.8f)
            verticalLineToRelative(-1.5f)
            curveToRelative(0f, -1.49f, 1.21f, -2.7f, 2.7f, -2.7f)
            reflectiveCurveToRelative(2.7f, 1.21f, 2.7f, 2.7f)
            verticalLineTo(22f)
            horizontalLineTo(17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(1.5f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            reflectiveCurveTo(21.88f, 11f, 20.5f, 11f)
            close()
        }
    }.also { _roundedExtension = it }

private var _roundedExtension: ImageVector? = null

internal val Icons.Rounded.FlashOn: ImageVector
    get() = _roundedFlashOn ?: materialIcon(
        name = "Rounded.FlashOn",
    ) {
        materialPath {
            moveTo(7f, 3f)
            verticalLineToRelative(9f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(7.15f)
            curveToRelative(0f, 0.51f, 0.67f, 0.69f, 0.93f, 0.25f)
            lineToRelative(5.19f, -8.9f)
            curveToRelative(0.39f, -0.67f, -0.09f, -1.5f, -0.86f, -1.5f)
            horizontalLineTo(13f)
            lineToRelative(2.49f, -6.65f)
            curveToRelative(0.25f, -0.65f, -0.23f, -1.35f, -0.93f, -1.35f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
        }
    }.also { _roundedFlashOn = it }

private var _roundedFlashOn: ImageVector? = null

internal val Icons.Rounded.FolderOpen: ImageVector
    get() = _roundedFolderOpen ?: materialIcon(
        name = "Rounded.FolderOpen",
    ) {
        materialPath {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-1.41f, -1.41f)
            curveTo(10.21f, 4.21f, 9.7f, 4f, 9.17f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 18f)
            lineTo(5f, 18f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(4f, 9f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(14f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(8f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            close()
        }
    }.also { _roundedFolderOpen = it }

private var _roundedFolderOpen: ImageVector? = null

internal val Icons.Rounded.FolderShared: ImageVector
    get() = _roundedFolderShared ?: materialIcon(
        name = "Rounded.FolderShared",
    ) {
        materialPath {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-1.41f, -1.41f)
            curveTo(10.21f, 4.21f, 9.7f, 4f, 9.17f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(15f, 9f)
            curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            close()
            moveTo(19f, 17f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -1.33f, 2.67f, -2f, 4f, -2f)
            reflectiveCurveToRelative(4f, 0.67f, 4f, 2f)
            verticalLineToRelative(1f)
            close()
        }
    }.also { _roundedFolderShared = it }

private var _roundedFolderShared: ImageVector? = null

internal val Icons.Rounded.GridView: ImageVector
    get() = _roundedGridView ?: materialIcon(
        name = "Rounded.GridView",
    ) {
        materialPath {
            moveTo(5f, 11f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(4f)
            curveTo(3f, 10.1f, 3.9f, 11f, 5f, 11f)
            close()
        }
        materialPath {
            moveTo(5f, 21f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(4f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
            close()
        }
        materialPath {
            moveTo(13f, 5f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f)
            curveTo(13.9f, 3f, 13f, 3.9f, 13f, 5f)
            close()
        }
        materialPath {
            moveTo(15f, 21f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(4f)
            curveTo(13f, 20.1f, 13.9f, 21f, 15f, 21f)
            close()
        }
    }.also { _roundedGridView = it }

private var _roundedGridView: ImageVector? = null

internal val Icons.Rounded.Input: ImageVector
    get() = _roundedInput ?: materialIcon(
        name = "Rounded.Input",
    ) {
        materialPath {
            moveTo(21f, 3.01f)
            lineTo(3f, 3.01f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            lineTo(1f, 8f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            lineTo(3f, 5.99f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(12.03f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            lineTo(4f, 19.02f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(3f, 16f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3.01f)
            curveToRelative(0f, 1.09f, 0.89f, 1.98f, 1.98f, 1.98f)
            lineTo(21f, 20.99f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(23f, 5.01f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(11.85f, 15.15f)
            lineToRelative(2.79f, -2.79f)
            curveToRelative(0.2f, -0.2f, 0.2f, -0.51f, 0f, -0.71f)
            lineToRelative(-2.79f, -2.79f)
            curveToRelative(-0.31f, -0.32f, -0.85f, -0.1f, -0.85f, 0.35f)
            lineTo(11f, 11f)
            lineTo(2f, 11f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(9f)
            verticalLineToRelative(1.79f)
            curveToRelative(0f, 0.45f, 0.54f, 0.67f, 0.85f, 0.36f)
            close()
        }
    }.also { _roundedInput = it }

private var _roundedInput: ImageVector? = null

internal val Icons.Rounded.Keyboard: ImageVector
    get() = _roundedKeyboard ?: materialIcon(
        name = "Rounded.Keyboard",
    ) {
        materialPath {
            moveTo(20f, 5f)
            lineTo(4f, 5f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 17f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(11f, 8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 8f)
            close()
            moveTo(11f, 11f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(8f, 8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(8f, 10f)
            lineTo(8f, 8f)
            close()
            moveTo(8f, 11f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(8f, 13f)
            verticalLineToRelative(-2f)
            close()
            moveTo(7f, 13f)
            lineTo(5f, 13f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 10f)
            lineTo(5f, 10f)
            lineTo(5f, 8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 17f)
            lineTo(9f, 17f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(16f, 13f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(16f, 10f)
            horizontalLineToRelative(-2f)
            lineTo(14f, 8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 13f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 10f)
            horizontalLineToRelative(-2f)
            lineTo(17f, 8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _roundedKeyboard = it }

private var _roundedKeyboard: ImageVector? = null

internal val Icons.Rounded.Language: ImageVector
    get() = _roundedLanguage ?: materialIcon(
        name = "Rounded.Language",
    ) {
        materialPath {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(18.92f, 8f)
            horizontalLineToRelative(-2.95f)
            curveToRelative(-0.32f, -1.25f, -0.78f, -2.45f, -1.38f, -3.56f)
            curveToRelative(1.84f, 0.63f, 3.37f, 1.91f, 4.33f, 3.56f)
            close()
            moveTo(12f, 4.04f)
            curveToRelative(0.83f, 1.2f, 1.48f, 2.53f, 1.91f, 3.96f)
            horizontalLineToRelative(-3.82f)
            curveToRelative(0.43f, -1.43f, 1.08f, -2.76f, 1.91f, -3.96f)
            close()
            moveTo(4.26f, 14f)
            curveTo(4.1f, 13.36f, 4f, 12.69f, 4f, 12f)
            reflectiveCurveToRelative(0.1f, -1.36f, 0.26f, -2f)
            horizontalLineToRelative(3.38f)
            curveToRelative(-0.08f, 0.66f, -0.14f, 1.32f, -0.14f, 2f)
            reflectiveCurveToRelative(0.06f, 1.34f, 0.14f, 2f)
            lineTo(4.26f, 14f)
            close()
            moveTo(5.08f, 16f)
            horizontalLineToRelative(2.95f)
            curveToRelative(0.32f, 1.25f, 0.78f, 2.45f, 1.38f, 3.56f)
            curveToRelative(-1.84f, -0.63f, -3.37f, -1.9f, -4.33f, -3.56f)
            close()
            moveTo(8.03f, 8f)
            lineTo(5.08f, 8f)
            curveToRelative(0.96f, -1.66f, 2.49f, -2.93f, 4.33f, -3.56f)
            curveTo(8.81f, 5.55f, 8.35f, 6.75f, 8.03f, 8f)
            close()
            moveTo(12f, 19.96f)
            curveToRelative(-0.83f, -1.2f, -1.48f, -2.53f, -1.91f, -3.96f)
            horizontalLineToRelative(3.82f)
            curveToRelative(-0.43f, 1.43f, -1.08f, 2.76f, -1.91f, 3.96f)
            close()
            moveTo(14.34f, 14f)
            lineTo(9.66f, 14f)
            curveToRelative(-0.09f, -0.66f, -0.16f, -1.32f, -0.16f, -2f)
            reflectiveCurveToRelative(0.07f, -1.35f, 0.16f, -2f)
            horizontalLineToRelative(4.68f)
            curveToRelative(0.09f, 0.65f, 0.16f, 1.32f, 0.16f, 2f)
            reflectiveCurveToRelative(-0.07f, 1.34f, -0.16f, 2f)
            close()
            moveTo(14.59f, 19.56f)
            curveToRelative(0.6f, -1.11f, 1.06f, -2.31f, 1.38f, -3.56f)
            horizontalLineToRelative(2.95f)
            curveToRelative(-0.96f, 1.65f, -2.49f, 2.93f, -4.33f, 3.56f)
            close()
            moveTo(16.36f, 14f)
            curveToRelative(0.08f, -0.66f, 0.14f, -1.32f, 0.14f, -2f)
            reflectiveCurveToRelative(-0.06f, -1.34f, -0.14f, -2f)
            horizontalLineToRelative(3.38f)
            curveToRelative(0.16f, 0.64f, 0.26f, 1.31f, 0.26f, 2f)
            reflectiveCurveToRelative(-0.1f, 1.36f, -0.26f, 2f)
            horizontalLineToRelative(-3.38f)
            close()
        }
    }.also { _roundedLanguage = it }

private var _roundedLanguage: ImageVector? = null

internal val Icons.Rounded.Layers: ImageVector
    get() = _roundedLayers ?: materialIcon(
        name = "Rounded.Layers",
    ) {
        materialPath {
            moveTo(12.6f, 18.06f)
            curveToRelative(-0.36f, 0.28f, -0.87f, 0.28f, -1.23f, 0f)
            lineToRelative(-6.15f, -4.78f)
            curveToRelative(-0.36f, -0.28f, -0.86f, -0.28f, -1.22f, 0f)
            curveToRelative(-0.51f, 0.4f, -0.51f, 1.17f, 0f, 1.57f)
            lineToRelative(6.76f, 5.26f)
            curveToRelative(0.72f, 0.56f, 1.73f, 0.56f, 2.46f, 0f)
            lineToRelative(6.76f, -5.26f)
            curveToRelative(0.51f, -0.4f, 0.51f, -1.17f, 0f, -1.57f)
            lineToRelative(-0.01f, -0.01f)
            curveToRelative(-0.36f, -0.28f, -0.86f, -0.28f, -1.22f, 0f)
            lineToRelative(-6.15f, 4.79f)
            close()
            moveTo(13.23f, 15.04f)
            lineToRelative(6.76f, -5.26f)
            curveToRelative(0.51f, -0.4f, 0.51f, -1.18f, 0f, -1.58f)
            lineToRelative(-6.76f, -5.26f)
            curveToRelative(-0.72f, -0.56f, -1.73f, -0.56f, -2.46f, 0f)
            lineTo(4.01f, 8.21f)
            curveToRelative(-0.51f, 0.4f, -0.51f, 1.18f, 0f, 1.58f)
            lineToRelative(6.76f, 5.26f)
            curveToRelative(0.72f, 0.56f, 1.74f, 0.56f, 2.46f, -0.01f)
            close()
        }
    }.also { _roundedLayers = it }

private var _roundedLayers: ImageVector? = null

internal val Icons.Rounded.Link: ImageVector
    get() = _roundedLink ?: materialIcon(
        name = "Rounded.Link",
    ) {
        materialPath {
            moveTo(17f, 7f)
            horizontalLineToRelative(-3f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(3f)
            curveToRelative(1.65f, 0f, 3f, 1.35f, 3f, 3f)
            reflectiveCurveToRelative(-1.35f, 3f, -3f, 3f)
            horizontalLineToRelative(-3f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(3f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            reflectiveCurveTo(19.76f, 7f, 17f, 7f)
            close()
            moveTo(8f, 12f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineTo(9f)
            curveTo(8.45f, 11f, 8f, 11.45f, 8f, 12f)
            close()
            moveTo(10f, 15f)
            horizontalLineTo(7f)
            curveToRelative(-1.65f, 0f, -3f, -1.35f, -3f, -3f)
            reflectiveCurveToRelative(1.35f, -3f, 3f, -3f)
            horizontalLineToRelative(3f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineTo(7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            horizontalLineToRelative(3f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            curveTo(11f, 15.45f, 10.55f, 15f, 10f, 15f)
            close()
        }
    }.also { _roundedLink = it }

private var _roundedLink: ImageVector? = null

internal val Icons.Rounded.LockOpen: ImageVector
    get() = _roundedLockOpen ?: materialIcon(
        name = "Rounded.LockOpen",
    ) {
        materialPath {
            moveTo(12f, 13f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(18f, 8f)
            horizontalLineToRelative(-1f)
            lineTo(17f, 6f)
            curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
            curveToRelative(-2.28f, 0f, -4.27f, 1.54f, -4.84f, 3.75f)
            curveToRelative(-0.14f, 0.54f, 0.18f, 1.08f, 0.72f, 1.22f)
            curveToRelative(0.53f, 0.14f, 1.08f, -0.18f, 1.22f, -0.72f)
            curveTo(9.44f, 3.93f, 10.63f, 3f, 12f, 3f)
            curveToRelative(1.65f, 0f, 3f, 1.35f, 3f, 3f)
            verticalLineToRelative(2f)
            lineTo(6f, 8f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 10f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(18f, 19f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            lineTo(7f, 20f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-8f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(10f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(8f)
            close()
        }
    }.also { _roundedLockOpen = it }

private var _roundedLockOpen: ImageVector? = null

internal val Icons.Rounded.Mic: ImageVector
    get() = _roundedMic ?: materialIcon(
        name = "Rounded.Mic",
    ) {
        materialPath {
            moveTo(12f, 14f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            lineTo(15f, 5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            close()
            moveTo(17.91f, 11f)
            curveToRelative(-0.49f, 0f, -0.9f, 0.36f, -0.98f, 0.85f)
            curveTo(16.52f, 14.2f, 14.47f, 16f, 12f, 16f)
            reflectiveCurveToRelative(-4.52f, -1.8f, -4.93f, -4.15f)
            curveToRelative(-0.08f, -0.49f, -0.49f, -0.85f, -0.98f, -0.85f)
            curveToRelative(-0.61f, 0f, -1.09f, 0.54f, -1f, 1.14f)
            curveToRelative(0.49f, 3f, 2.89f, 5.35f, 5.91f, 5.78f)
            lineTo(11f, 20f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-2.08f)
            curveToRelative(3.02f, -0.43f, 5.42f, -2.78f, 5.91f, -5.78f)
            curveToRelative(0.1f, -0.6f, -0.39f, -1.14f, -1f, -1.14f)
            close()
        }
    }.also { _roundedMic = it }

private var _roundedMic: ImageVector? = null

internal val Icons.Rounded.MonitorHeart: ImageVector
    get() = _roundedMonitorHeart ?: materialIcon(
        name = "Rounded.MonitorHeart",
    ) {
        materialPath {
            moveTo(15.11f, 12.45f)
            lineTo(14f, 10.24f)
            lineToRelative(-3.11f, 6.21f)
            curveTo(10.73f, 16.79f, 10.38f, 17f, 10f, 17f)
            reflectiveCurveToRelative(-0.73f, -0.21f, -0.89f, -0.55f)
            lineTo(7.38f, 13f)
            horizontalLineTo(2f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(-6f)
            curveTo(15.62f, 13f, 15.27f, 12.79f, 15.11f, 12.45f)
            close()
        }
        materialPath {
            moveTo(20f, 4f)
            horizontalLineTo(4f)
            curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(6f)
            curveToRelative(0.38f, 0f, 0.73f, 0.21f, 0.89f, 0.55f)
            lineTo(10f, 13.76f)
            lineToRelative(3.11f, -6.21f)
            curveToRelative(0.34f, -0.68f, 1.45f, -0.68f, 1.79f, 0f)
            lineTo(16.62f, 11f)
            horizontalLineTo(22f)
            verticalLineTo(6f)
            curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f)
            close()
        }
    }.also { _roundedMonitorHeart = it }

private var _roundedMonitorHeart: ImageVector? = null

internal val Icons.Rounded.Nfc: ImageVector
    get() = _roundedNfc ?: materialIcon(
        name = "Rounded.Nfc",
    ) {
        materialPath {
            moveTo(20f, 2f)
            lineTo(4f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 20f)
            lineTo(5f, 20f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(4f, 5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(14f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            close()
            moveTo(16f, 6f)
            horizontalLineToRelative(-3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(2.28f)
            curveToRelative(-0.6f, 0.35f, -1f, 0.98f, -1f, 1.72f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            curveToRelative(0f, -0.74f, -0.4f, -1.38f, -1f, -1.72f)
            lineTo(13f, 8f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(7f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            lineTo(9f, 16f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(8f, 8f)
            horizontalLineToRelative(1f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(8f, 6f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(8f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(18f, 8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _roundedNfc = it }

private var _roundedNfc: ImageVector? = null

internal val Icons.Rounded.NightsStay: ImageVector
    get() = _roundedNightsStay ?: materialIcon(
        name = "Rounded.NightsStay",
    ) {
        materialPath {
            moveTo(11.1f, 12.08f)
            curveToRelative(-2f, -3.88f, -0.92f, -7.36f, 0.07f, -9.27f)
            curveToRelative(0.19f, -0.36f, -0.12f, -0.77f, -0.53f, -0.72f)
            curveTo(5.62f, 2.77f, 1.78f, 7.16f, 1.99f, 12.41f)
            curveToRelative(0.01f, 0f, 0.01f, 0f, 0.01f, 0.01f)
            curveTo(2.62f, 12.15f, 3.29f, 12f, 4f, 12f)
            curveToRelative(1.66f, 0f, 3.18f, 0.83f, 4.1f, 2.15f)
            curveTo(9.77f, 14.63f, 11f, 16.17f, 11f, 18f)
            curveToRelative(0f, 1.52f, -0.87f, 2.83f, -2.12f, 3.51f)
            curveToRelative(0.98f, 0.32f, 2.03f, 0.5f, 3.11f, 0.5f)
            curveToRelative(3.13f, 0f, 5.92f, -1.44f, 7.76f, -3.69f)
            curveToRelative(0.26f, -0.32f, 0.04f, -0.79f, -0.37f, -0.82f)
            curveTo(16.89f, 17.37f, 13.1f, 15.97f, 11.1f, 12.08f)
            close()
        }
        materialPath {
            moveTo(7f, 16f)
            lineToRelative(-0.18f, 0f)
            curveTo(6.4f, 14.84f, 5.3f, 14f, 4f, 14f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            curveToRelative(0.62f, 0f, 2.49f, 0f, 3f, 0f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            curveTo(9f, 16.9f, 8.1f, 16f, 7f, 16f)
            close()
        }
    }.also { _roundedNightsStay = it }

private var _roundedNightsStay: ImageVector? = null

internal val Icons.Rounded.NoteAdd: ImageVector
    get() = _roundedNoteAdd ?: materialIcon(
        name = "Rounded.NoteAdd",
    ) {
        materialPath {
            moveTo(14.59f, 2.59f)
            curveToRelative(-0.38f, -0.38f, -0.89f, -0.59f, -1.42f, -0.59f)
            lineTo(6f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
            lineTo(18f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 8.83f)
            curveToRelative(0f, -0.53f, -0.21f, -1.04f, -0.59f, -1.41f)
            lineToRelative(-4.82f, -4.83f)
            close()
            moveTo(15f, 16f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-2f)
            lineTo(9f, 16f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(13f, 8f)
            lineTo(13f, 3.5f)
            lineTo(18.5f, 9f)
            lineTo(14f, 9f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            close()
        }
    }.also { _roundedNoteAdd = it }

private var _roundedNoteAdd: ImageVector? = null

internal val Icons.Rounded.OpenInNew: ImageVector
    get() = _roundedOpenInNew ?: materialIcon(
        name = "Rounded.OpenInNew",
    ) {
        materialPath {
            moveTo(18f, 19f)
            horizontalLineTo(6f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(6f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(5f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineTo(5f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            close()
            moveTo(14f, 4f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(2.59f)
            lineToRelative(-9.13f, 9.13f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineTo(19f, 6.41f)
            verticalLineTo(9f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineTo(4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
        }
    }.also { _roundedOpenInNew = it }

private var _roundedOpenInNew: ImageVector? = null

internal val Icons.Rounded.Palette: ImageVector
    get() = _roundedPalette ?: materialIcon(
        name = "Rounded.Palette",
    ) {
        materialPath {
            moveTo(12f, 2f)
            curveTo(6.49f, 2f, 2f, 6.49f, 2f, 12f)
            reflectiveCurveToRelative(4.49f, 10f, 10f, 10f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            curveToRelative(0f, -0.61f, -0.23f, -1.2f, -0.64f, -1.67f)
            curveToRelative(-0.08f, -0.1f, -0.13f, -0.21f, -0.13f, -0.33f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            horizontalLineTo(16f)
            curveToRelative(3.31f, 0f, 6f, -2.69f, 6f, -6f)
            curveTo(22f, 6.04f, 17.51f, 2f, 12f, 2f)
            close()
            moveTo(17.5f, 13f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            curveTo(19f, 12.33f, 18.33f, 13f, 17.5f, 13f)
            close()
            moveTo(14.5f, 9f)
            curveTo(13.67f, 9f, 13f, 8.33f, 13f, 7.5f)
            curveTo(13f, 6.67f, 13.67f, 6f, 14.5f, 6f)
            reflectiveCurveTo(16f, 6.67f, 16f, 7.5f)
            curveTo(16f, 8.33f, 15.33f, 9f, 14.5f, 9f)
            close()
            moveTo(5f, 11.5f)
            curveTo(5f, 10.67f, 5.67f, 10f, 6.5f, 10f)
            reflectiveCurveTo(8f, 10.67f, 8f, 11.5f)
            curveTo(8f, 12.33f, 7.33f, 13f, 6.5f, 13f)
            reflectiveCurveTo(5f, 12.33f, 5f, 11.5f)
            close()
            moveTo(11f, 7.5f)
            curveTo(11f, 8.33f, 10.33f, 9f, 9.5f, 9f)
            reflectiveCurveTo(8f, 8.33f, 8f, 7.5f)
            curveTo(8f, 6.67f, 8.67f, 6f, 9.5f, 6f)
            reflectiveCurveTo(11f, 6.67f, 11f, 7.5f)
            close()
        }
    }.also { _roundedPalette = it }

private var _roundedPalette: ImageVector? = null

internal val Icons.Rounded.People: ImageVector
    get() = _roundedPeople ?: materialIcon(
        name = "Rounded.People",
    ) {
        materialPath {
            moveTo(16f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(17.66f, 5f, 16f, 5f)
            reflectiveCurveToRelative(-3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(9.66f, 5f, 8f, 5f)
            reflectiveCurveTo(5f, 6.34f, 5f, 8f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 13f)
            curveToRelative(-2.33f, 0f, -7f, 1.17f, -7f, 3.5f)
            lineTo(1f, 18f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(12f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-1.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
            moveTo(16f, 13f)
            curveToRelative(-0.29f, 0f, -0.62f, 0.02f, -0.97f, 0.05f)
            curveToRelative(0.02f, 0.01f, 0.03f, 0.03f, 0.04f, 0.04f)
            curveToRelative(1.14f, 0.83f, 1.93f, 1.94f, 1.93f, 3.41f)
            lineTo(17f, 18f)
            curveToRelative(0f, 0.35f, -0.07f, 0.69f, -0.18f, 1f)
            lineTo(22f, 19f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-1.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
        }
    }.also { _roundedPeople = it }

private var _roundedPeople: ImageVector? = null

internal val Icons.Rounded.PhoneDisabled: ImageVector
    get() = _roundedPhoneDisabled ?: materialIcon(
        name = "Rounded.PhoneDisabled",
    ) {
        materialPath {
            moveTo(14.54f, 17.37f)
            curveToRelative(-2.63f, 2.08f, -5.89f, 3.39f, -9.45f, 3.61f)
            curveToRelative(-1.13f, 0.07f, -2.07f, -0.87f, -2.07f, -2f)
            verticalLineToRelative(-1.73f)
            curveToRelative(-0.01f, -1.01f, 0.75f, -1.86f, 1.76f, -1.98f)
            lineToRelative(2.54f, -0.29f)
            curveToRelative(0.61f, -0.07f, 1.21f, 0.14f, 1.64f, 0.57f)
            lineToRelative(1.84f, 1.84f)
            curveToRelative(0.81f, -0.41f, 1.59f, -0.9f, 2.31f, -1.45f)
            lineTo(2.1f, 4.93f)
            curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(0f, 0f)
            curveToRelative(0.39f, -0.39f, 1.03f, -0.39f, 1.42f, 0f)
            lineTo(20.49f, 20.5f)
            curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0f, 1.41f)
            reflectiveCurveToRelative(-1.02f, 0.39f, -1.41f, 0f)
            lineTo(14.54f, 17.37f)
            close()
            moveTo(17.39f, 10.8f)
            lineToRelative(-1.85f, -1.85f)
            curveToRelative(-0.43f, -0.43f, -0.64f, -1.03f, -0.57f, -1.64f)
            lineToRelative(0.29f, -2.52f)
            curveToRelative(0.12f, -1.01f, 0.97f, -1.77f, 1.99f, -1.77f)
            horizontalLineToRelative(1.73f)
            curveToRelative(1.13f, 0f, 2.07f, 0.94f, 2f, 2.07f)
            curveToRelative(-0.22f, 3.57f, -1.54f, 6.83f, -3.62f, 9.47f)
            lineToRelative(-1.43f, -1.43f)
            curveTo(16.48f, 12.4f, 16.97f, 11.62f, 17.39f, 10.8f)
            close()
        }
    }.also { _roundedPhoneDisabled = it }

private var _roundedPhoneDisabled: ImageVector? = null

internal val Icons.Rounded.PhotoCamera: ImageVector
    get() = _roundedPhotoCamera ?: materialIcon(
        name = "Rounded.PhotoCamera",
    ) {
        materialPath {
            moveTo(12f, 12f)
            moveToRelative(-3f, 0f)
            arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
            arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
        }
        materialPath {
            moveTo(20f, 4f)
            horizontalLineToRelative(-3.17f)
            lineToRelative(-1.24f, -1.35f)
            curveToRelative(-0.37f, -0.41f, -0.91f, -0.65f, -1.47f, -0.65f)
            lineTo(9.88f, 2f)
            curveToRelative(-0.56f, 0f, -1.1f, 0.24f, -1.48f, 0.65f)
            lineTo(7.17f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 17f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
            reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
            reflectiveCurveToRelative(-2.24f, 5f, -5f, 5f)
            close()
        }
    }.also { _roundedPhotoCamera = it }

private var _roundedPhotoCamera: ImageVector? = null

internal val Icons.Rounded.PhotoLibrary: ImageVector
    get() = _roundedPhotoLibrary ?: materialIcon(
        name = "Rounded.PhotoLibrary",
    ) {
        materialPath {
            moveTo(22f, 16f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            lineTo(8f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            close()
            moveTo(11.4f, 12.53f)
            lineToRelative(1.63f, 2.18f)
            lineToRelative(2.58f, -3.22f)
            curveToRelative(0.2f, -0.25f, 0.58f, -0.25f, 0.78f, 0f)
            lineToRelative(2.96f, 3.7f)
            curveToRelative(0.26f, 0.33f, 0.03f, 0.81f, -0.39f, 0.81f)
            lineTo(9f, 16f)
            curveToRelative(-0.41f, 0f, -0.65f, -0.47f, -0.4f, -0.8f)
            lineToRelative(2f, -2.67f)
            curveToRelative(0.2f, -0.26f, 0.6f, -0.26f, 0.8f, 0f)
            close()
            moveTo(2f, 7f)
            verticalLineToRelative(13f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(13f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(5f, 20f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            lineTo(4f, 7f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            close()
        }
    }.also { _roundedPhotoLibrary = it }

private var _roundedPhotoLibrary: ImageVector? = null

internal val Icons.Rounded.Print: ImageVector
    get() = _roundedPrint ?: materialIcon(
        name = "Rounded.Print",
    ) {
        materialPath {
            moveTo(19f, 8f)
            lineTo(5f, 8f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            close()
            moveTo(15f, 19f)
            lineTo(9f, 19f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            close()
            moveTo(19f, 12f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(17f, 3f)
            lineTo(7f, 3f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(10f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(18f, 4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
        }
    }.also { _roundedPrint = it }

private var _roundedPrint: ImageVector? = null


internal val Icons.Rounded.Save: ImageVector
    get() = _roundedSave ?: materialIcon(
        name = "Rounded.Save",
    ) {
        materialPath {
            moveTo(17.59f, 3.59f)
            curveToRelative(-0.38f, -0.38f, -0.89f, -0.59f, -1.42f, -0.59f)
            lineTo(5f, 3f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 7.83f)
            curveToRelative(0f, -0.53f, -0.21f, -1.04f, -0.59f, -1.41f)
            lineToRelative(-2.82f, -2.83f)
            close()
            moveTo(12f, 19f)
            curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f)
            reflectiveCurveToRelative(1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f)
            close()
            moveTo(13f, 9f)
            lineTo(7f, 9f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            horizontalLineToRelative(6f)
            curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            close()
        }
    }.also { _roundedSave = it }

private var _roundedSave: ImageVector? = null

internal val Icons.Rounded.Security: ImageVector
    get() = _roundedSecurity ?: materialIcon(
        name = "Rounded.Security",
    ) {
        materialPath {
            moveTo(11.19f, 1.36f)
            lineToRelative(-7f, 3.11f)
            curveTo(3.47f, 4.79f, 3f, 5.51f, 3f, 6.3f)
            verticalLineTo(11f)
            curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9f, 12f)
            curveToRelative(5.16f, -1.26f, 9f, -6.45f, 9f, -12f)
            verticalLineTo(6.3f)
            curveToRelative(0f, -0.79f, -0.47f, -1.51f, -1.19f, -1.83f)
            lineToRelative(-7f, -3.11f)
            curveToRelative(-0.51f, -0.23f, -1.11f, -0.23f, -1.62f, 0f)
            close()
            moveTo(12f, 11.99f)
            horizontalLineToRelative(7f)
            curveToRelative(-0.53f, 4.12f, -3.28f, 7.79f, -7f, 8.94f)
            verticalLineTo(12f)
            horizontalLineTo(5f)
            verticalLineTo(6.3f)
            lineToRelative(7f, -3.11f)
            verticalLineToRelative(8.8f)
            close()
        }
    }.also { _roundedSecurity = it }

private var _roundedSecurity: ImageVector? = null

internal val Icons.Rounded.Sort: ImageVector
    get() = _roundedSort ?: materialIcon(
        name = "Rounded.Sort",
    ) {
        materialPath {
            moveTo(4f, 18f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 16f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
            moveTo(3f, 7f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 6f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(4f, 13f)
            horizontalLineToRelative(10f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 11f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
        }
    }.also { _roundedSort = it }

private var _roundedSort: ImageVector? = null

internal val Icons.Rounded.TextFields: ImageVector
    get() = _roundedTextFields ?: materialIcon(
        name = "Rounded.TextFields",
    ) {
        materialPath {
            moveTo(2.5f, 5.5f)
            curveTo(2.5f, 6.33f, 3.17f, 7f, 4f, 7f)
            horizontalLineToRelative(3.5f)
            verticalLineToRelative(10.5f)
            curveToRelative(0f, 0.83f, 0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            verticalLineTo(7f)
            horizontalLineTo(14f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveTo(14.83f, 4f, 14f, 4f)
            horizontalLineTo(4f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            close()
            moveTo(20f, 9f)
            horizontalLineToRelative(-6f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveTo(13.17f, 12f, 14f, 12f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(5.5f)
            curveToRelative(0f, 0.83f, 0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            verticalLineTo(12f)
            horizontalLineTo(20f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveTo(20.83f, 9f, 20f, 9f)
            close()
        }
    }.also { _roundedTextFields = it }

private var _roundedTextFields: ImageVector? = null

internal val Icons.Rounded.TouchApp: ImageVector
    get() = _roundedTouchApp ?: materialIcon(
        name = "Rounded.TouchApp",
    ) {
        materialPath {
            moveTo(8.79f, 9.24f)
            verticalLineTo(5.5f)
            curveToRelative(0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
            reflectiveCurveToRelative(2.5f, 1.12f, 2.5f, 2.5f)
            verticalLineToRelative(3.74f)
            curveToRelative(1.21f, -0.81f, 2f, -2.18f, 2f, -3.74f)
            curveToRelative(0f, -2.49f, -2.01f, -4.5f, -4.5f, -4.5f)
            reflectiveCurveToRelative(-4.5f, 2.01f, -4.5f, 4.5f)
            curveTo(6.79f, 7.06f, 7.58f, 8.43f, 8.79f, 9.24f)
            close()
            moveTo(14.29f, 11.71f)
            curveToRelative(-0.28f, -0.14f, -0.58f, -0.21f, -0.89f, -0.21f)
            horizontalLineToRelative(-0.61f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(10.74f)
            lineToRelative(-3.44f, -0.72f)
            curveToRelative(-0.37f, -0.08f, -0.76f, 0.04f, -1.03f, 0.31f)
            curveToRelative(-0.43f, 0.44f, -0.43f, 1.14f, 0f, 1.58f)
            lineToRelative(4.01f, 4.01f)
            curveTo(9.71f, 21.79f, 10.22f, 22f, 10.75f, 22f)
            horizontalLineToRelative(6.1f)
            curveToRelative(1f, 0f, 1.84f, -0.73f, 1.98f, -1.72f)
            lineToRelative(0.63f, -4.47f)
            curveToRelative(0.12f, -0.85f, -0.32f, -1.69f, -1.09f, -2.07f)
            lineTo(14.29f, 11.71f)
            close()
        }
    }.also { _roundedTouchApp = it }

private var _roundedTouchApp: ImageVector? = null

internal val Icons.Rounded.Tune: ImageVector
    get() = _roundedTune ?: materialIcon(
        name = "Rounded.Tune",
    ) {
        materialPath {
            moveTo(3f, 18f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-2f)
            lineTo(4f, 17f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(3f, 6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(9f)
            lineTo(13f, 5f)
            lineTo(4f, 5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(13f, 20f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(7f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-7f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            close()
            moveTo(7f, 10f)
            verticalLineToRelative(1f)
            lineTo(4f, 11f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            close()
            moveTo(21f, 12f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            close()
            moveTo(16f, 9f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(17f, 7f)
            horizontalLineToRelative(3f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-3f)
            lineTo(17f, 4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            close()
        }
    }.also { _roundedTune = it }

private var _roundedTune: ImageVector? = null

internal val Icons.Rounded.Videocam: ImageVector
    get() = _roundedVideocam ?: materialIcon(
        name = "Rounded.Videocam",
    ) {
        materialPath {
            moveTo(17f, 10.5f)
            verticalLineTo(7f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(4f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(12f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-3.5f)
            lineToRelative(2.29f, 2.29f)
            curveToRelative(0.63f, 0.63f, 1.71f, 0.18f, 1.71f, -0.71f)
            verticalLineTo(8.91f)
            curveToRelative(0f, -0.89f, -1.08f, -1.34f, -1.71f, -0.71f)
            lineTo(17f, 10.5f)
            close()
        }
    }.also { _roundedVideocam = it }

private var _roundedVideocam: ImageVector? = null

internal val Icons.Rounded.VpnKey: ImageVector
    get() = _roundedVpnKey ?: materialIcon(
        name = "Rounded.VpnKey",
    ) {
        materialPath {
            moveTo(12.65f, 10f)
            curveTo(11.7f, 7.31f, 8.9f, 5.5f, 5.77f, 6.12f)
            curveToRelative(-2.29f, 0.46f, -4.15f, 2.29f, -4.63f, 4.58f)
            curveTo(0.32f, 14.57f, 3.26f, 18f, 7f, 18f)
            curveToRelative(2.61f, 0f, 4.83f, -1.67f, 5.65f, -4f)
            horizontalLineTo(17f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-8.35f)
            close()
            moveTo(7f, 14f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            close()
        }
    }.also { _roundedVpnKey = it }

private var _roundedVpnKey: ImageVector? = null

internal val Icons.Rounded.VpnLock: ImageVector
    get() = _roundedVpnLock ?: materialIcon(
        name = "Rounded.VpnLock",
    ) {
        materialPath {
            moveTo(19.92f, 11f)
            curveToRelative(0.44f, 3.63f, -1.52f, 5.85f, -2.02f, 6.39f)
            curveTo(17.64f, 16.58f, 16.9f, 16f, 16f, 16f)
            horizontalLineToRelative(-1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(2.46f)
            curveTo(14.05f, 2.16f, 13.05f, 2f, 12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            curveToRelative(5.73f, 0f, 10.51f, -4.86f, 9.95f, -11f)
            horizontalLineTo(19.92f)
            close()
            moveTo(11f, 19.93f)
            curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f)
            curveToRelative(0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
            lineTo(9f, 15f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            verticalLineTo(19.93f)
            close()
            moveTo(22f, 4f)
            verticalLineTo(3.11f)
            curveToRelative(0f, -1f, -0.68f, -1.92f, -1.66f, -2.08f)
            curveTo(19.08f, 0.82f, 18f, 1.79f, 18f, 3f)
            verticalLineToRelative(1f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineTo(5f)
            curveTo(23f, 4.45f, 22.55f, 4f, 22f, 4f)
            close()
            moveTo(21f, 4f)
            horizontalLineToRelative(-2f)
            verticalLineTo(3f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            verticalLineTo(4f)
            close()
        }
    }.also { _roundedVpnLock = it }

private var _roundedVpnLock: ImageVector? = null

internal val Icons.Rounded.Wallpaper: ImageVector
    get() = _roundedWallpaper ?: materialIcon(
        name = "Rounded.Wallpaper",
    ) {
        materialPath {
            moveTo(4f, 5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(5f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            lineTo(4f, 5f)
            close()
            moveTo(9.61f, 13.49f)
            lineToRelative(-2.96f, 3.7f)
            curveToRelative(-0.26f, 0.33f, -0.03f, 0.81f, 0.39f, 0.81f)
            lineTo(17f, 18f)
            curveToRelative(0.41f, 0f, 0.65f, -0.47f, 0.4f, -0.8f)
            lineToRelative(-2f, -2.67f)
            curveToRelative(-0.2f, -0.27f, -0.6f, -0.27f, -0.8f, 0f)
            lineToRelative(-1.63f, 2.18f)
            lineToRelative(-2.58f, -3.22f)
            curveToRelative(-0.2f, -0.25f, -0.58f, -0.25f, -0.78f, 0f)
            close()
            moveTo(17f, 8.5f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveTo(14f, 7.67f, 14f, 8.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveTo(17f, 9.33f, 17f, 8.5f)
            close()
            moveTo(20f, 2f)
            horizontalLineToRelative(-6f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(5f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 19f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineToRelative(-5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(5f)
            close()
            moveTo(3f, 13f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(5f, 20f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
        }
    }.also { _roundedWallpaper = it }

private var _roundedWallpaper: ImageVector? = null

internal val Icons.Rounded.WarningAmber: ImageVector
    get() = _roundedWarningAmber ?: materialIcon(
        name = "Rounded.WarningAmber",
    ) {
        materialPath {
            moveTo(12f, 5.99f)
            lineTo(19.53f, 19f)
            lineTo(4.47f, 19f)
            lineTo(12f, 5.99f)
            moveTo(2.74f, 18f)
            curveToRelative(-0.77f, 1.33f, 0.19f, 3f, 1.73f, 3f)
            horizontalLineToRelative(15.06f)
            curveToRelative(1.54f, 0f, 2.5f, -1.67f, 1.73f, -3f)
            lineTo(13.73f, 4.99f)
            curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0f)
            lineTo(2.74f, 18f)
            close()
            moveTo(11f, 11f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            close()
            moveTo(11f, 16f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _roundedWarningAmber = it }

private var _roundedWarningAmber: ImageVector? = null

internal val Icons.Rounded.Widgets: ImageVector
    get() = _roundedWidgets ?: materialIcon(
        name = "Rounded.Widgets",
    ) {
        materialPath {
            moveTo(13f, 14f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-6f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(4f, 21f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(4f, 13f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            close()
            moveTo(3f, 4f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(11f, 4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(4f, 3f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(15.95f, 2.4f)
            lineTo(11.7f, 6.64f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(4.25f, 4.25f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(4.25f, -4.25f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineTo(17.37f, 2.4f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0f)
            close()
        }
    }.also { _roundedWidgets = it }

private var _roundedWidgets: ImageVector? = null

internal val Icons.AutoMirrored.Rounded.Sort: ImageVector
    get() = _autoMirroredSort ?: materialIcon(
        name = "AutoMirrored.Rounded.Sort",
        autoMirror = true,
    ) {
        materialPath {
            moveTo(4f, 18f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 16f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
            moveTo(3f, 7f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 6f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            close()
            moveTo(4f, 13f)
            horizontalLineToRelative(10f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineTo(4f, 11f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
        }
    }.also { _autoMirroredSort = it }

private var _autoMirroredSort: ImageVector? = null
