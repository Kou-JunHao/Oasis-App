/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfIcon

// Glasmio 0.1.6 loads bundled symbols asynchronously. Its cold fallback for
// checkmark.shield is a bare checkmark. Keep this security glyph outlined and
// stable from the first frame, without depending on the symbol cache.
private val OutlinedShieldCheck by lazy {
    ImageVector.Builder("GlasmioOutlinedShieldCheck", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.65f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 2f)
            curveTo(9.1f, 3.4f, 5.9f, 4.4f, 4f, 5.5f)
            lineTo(4f, 11.7f)
            curveTo(4f, 16.2f, 7.1f, 19.4f, 12f, 22f)
            curveTo(16.9f, 19.4f, 20f, 16.2f, 20f, 11.7f)
            lineTo(20f, 5.5f)
            curveTo(18.1f, 4.4f, 14.9f, 3.4f, 12f, 2f)
            close()
            moveTo(8.3f, 11.8f)
            lineTo(11f, 14.6f)
            lineTo(15.8f, 8.9f)
        }
    }.build()
}

/** Resolve known Material vectors to equivalent bundled symbols; retain custom artwork. */
@Composable
internal fun GlasmioAdaptiveIcon(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color,
    size: Dp = 24.dp,
) {
    val symbol = when (icon.name.substringAfterLast('.')) {
        "AccountCircle" -> "person.crop.circle"
        "AccountTree" -> "point.3.connected.trianglepath.dotted"
        "AdminPanelSettings" -> "person.badge.shield.checkmark"
        "Apps" -> "square.grid.3x3"
        "ArrowForward" -> "arrow.forward"
        "Badge" -> "person.text.rectangle"
        "BugReport" -> "ladybug"
        "Cable" -> "cable.connector"
        "Calculate" -> "plus.forwardslash.minus"
        "Check" -> "checkmark"
        "CheckCircle" -> "checkmark.circle"
        "CheckCircleOutline" -> "checkmark.circle"
        "Code" -> "chevron.left.forwardslash.chevron.right"
        "CrisisAlert" -> "exclamationmark.shield"
        "DeveloperBoard" -> "cpu"
        "DeveloperMode" -> "iphone"
        "DisplaySettings", "Tune" -> "slider.horizontal.3"
        "Dns" -> "server.rack"
        "Email" -> "envelope"
        "ErrorOutline" -> "exclamationmark.circle"
        "Extension" -> "puzzlepiece.extension"
        "FileDownload" -> "arrow.down.to.line"
        "Fingerprint" -> "touchid"
        "Folder" -> "folder"
        "FolderOpen" -> "folder"
        "FolderZip" -> "archivebox"
        "Gavel" -> "hammer"
        "GppBad" -> "xmark.shield"
        "Home" -> "house"
        "HomeOutline" -> "house"
        "Hub" -> "point.3.connected.trianglepath.dotted"
        "Info" -> "info.circle"
        "Inventory2" -> "archivebox"
        "Key" -> "key"
        "Language" -> "globe"
        "Layers" -> "square.stack"
        "LocationOn" -> "mappin.and.ellipse"
        "Lock" -> "lock"
        "Map" -> "map"
        "Memory" -> "memorychip"
        "NetworkCheck" -> "network"
        "NewReleases" -> "sparkles"
        "NotificationsActive" -> "bell.badge"
        "PhoneAndroid" -> "iphone"
        "Policy" -> "checkmark.shield"
        "PrivacyTip" -> "shield.lefthalf.filled"
        "QuestionMark" -> "questionmark.circle"
        "Refresh" -> "arrow.clockwise"
        "Schedule" -> "clock"
        "Search" -> "magnifyingglass"
        "Security" -> "shield"
        "Send" -> "paperplane"
        "Settings" -> "gearshape"
        "SettingsEthernet" -> "network"
        "SettingsOutline" -> "gearshape"
        "SettingsSuggest" -> "gearshape"
        "Shield" -> "shield"
        "Storage" -> "externaldrive"
        "SyncAlt" -> "arrow.left.arrow.right"
        "SystemUpdate" -> "arrow.down.app"
        "Timer" -> "timer"
        "TipsAndUpdates" -> "lightbulb"
        "Update" -> "arrow.clockwise"
        "Verified" -> "checkmark.seal"
        "VerifiedUser" -> "checkmark.shield"
        "VerticalAlignBottom" -> "arrow.down.to.line"
        "ViewInAr" -> "cube"
        "Visibility" -> "eye"
        "VisibilityOff" -> "eye.slash"
        "VpnKey" -> "key"
        "Warning" -> "exclamationmark.triangle"
        "WarningAmber" -> "exclamationmark.triangle"
        "Wifi" -> "wifi"
        "CloudSync" -> "arrow.triangle.2.circlepath.icloud"
        "Speed" -> "speedometer"
        "Tag" -> "number"
        "ContentCopy" -> "doc.on.doc"
        "Description", "Source" -> "doc.text"
        "Build" -> "wrench"
        "AccountBalanceWallet" -> "wallet.pass"
        "ArrowBack", "KeyboardArrowLeft" -> "arrow.backward"
        "AutoAwesome" -> "sparkles"
        "BlurOn" -> "camera.filters"
        "Close", "Clear" -> "xmark"
        "Cloud" -> "cloud"
        "ColorLens", "Palette" -> "paintpalette"
        "Style" -> "paintbrush"
        "DarkMode" -> "moon"
        "Delete", "DeleteOutline" -> "trash"
        "Devices" -> "desktopcomputer"
        "Edit" -> "pencil"
        "Favorite" -> "heart"
        "FilterList" -> "line.3.horizontal.decrease"
        "HelpOutline", "Help" -> "questionmark.circle"
        "History" -> "clock.arrow.circlepath"
        "KeyboardArrowDown" -> "chevron.down"
        "KeyboardArrowRight" -> "chevron.right"
        "KeyboardArrowUp" -> "chevron.up"
        "MoreVert" -> "ellipsis"
        "Person" -> "person"
        "PlayCircle" -> "play.circle"
        "PushPin" -> "pin"
        "QrCodeScanner" -> "qrcode.viewfinder"
        "ReceiptLong" -> "receipt"
        "Redeem" -> "gift"
        "Remove" -> "minus"
        "Star" -> "star"
        "Stars" -> "star.fill"
        "SupportAgent" -> "headphones"
        "WaterDrop" -> "drop.fill"
        else -> null
    }
    if (symbol == "checkmark.shield") {
        Icon(OutlinedShieldCheck, contentDescription, modifier.size(size), tint)
    } else if (symbol == null) {
        Icon(icon, contentDescription, modifier, tint)
    } else {
        Layout(
            modifier = modifier.size(size),
            content = {
                SfIcon(
                    symbol,
                    contentDescription,
                    tint = tint,
                    size = size,
                    mirrored = symbol == "arrow.forward",
                )
            },
        ) { measurables, constraints ->
            // Measure the symbol in its natural slot and scale it to the caller's slot.
            // A normal Layout also supports intrinsic measurement in two-column fact cards.
            val natural = size.roundToPx().coerceAtLeast(1)
            val width = natural.coerceIn(constraints.minWidth, constraints.maxWidth)
            val height = natural.coerceIn(constraints.minHeight, constraints.maxHeight)
            val placeable = measurables.single().measure(Constraints.fixed(natural, natural))
            val scale = minOf(width, height).toFloat() / natural
            layout(width, height) {
                placeable.placeWithLayer((width - natural) / 2, (height - natural) / 2) {
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }
}
