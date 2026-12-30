/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.regular.AlertBadge
import io.github.composefluent.icons.regular.Apps
import io.github.composefluent.icons.regular.AppsList
import io.github.composefluent.icons.regular.Archive
import io.github.composefluent.icons.regular.ArrowCircleDown
import io.github.composefluent.icons.regular.ArrowClockwise
import io.github.composefluent.icons.regular.ArrowDownload
import io.github.composefluent.icons.regular.ArrowForward
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ArrowRight
import io.github.composefluent.icons.regular.ArrowSplit
import io.github.composefluent.icons.regular.ArrowSwap
import io.github.composefluent.icons.regular.Badge
import io.github.composefluent.icons.regular.BookOpen
import io.github.composefluent.icons.regular.Bot
import io.github.composefluent.icons.regular.Box
import io.github.composefluent.icons.regular.Blur
import io.github.composefluent.icons.regular.BranchFork
import io.github.composefluent.icons.regular.Bug
import io.github.composefluent.icons.regular.Calculator
import io.github.composefluent.icons.regular.Cloud
import io.github.composefluent.icons.regular.Certificate
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.CheckmarkCircle
import io.github.composefluent.icons.regular.ChevronDown
import io.github.composefluent.icons.regular.Color
import io.github.composefluent.icons.regular.ChevronLeft
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.ChevronUp
import io.github.composefluent.icons.regular.ClipboardCheckmark
import io.github.composefluent.icons.regular.Clock
import io.github.composefluent.icons.regular.CloudSync
import io.github.composefluent.icons.regular.Code
import io.github.composefluent.icons.regular.Copy
import io.github.composefluent.icons.regular.Cube
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Desktop
import io.github.composefluent.icons.regular.DeveloperBoard
import io.github.composefluent.icons.regular.Dismiss
import io.github.composefluent.icons.regular.DocumentBulletList
import io.github.composefluent.icons.regular.DocumentText
import io.github.composefluent.icons.regular.Drop
import io.github.composefluent.icons.regular.Edit
import io.github.composefluent.icons.regular.ErrorCircle
import io.github.composefluent.icons.regular.Eye
import io.github.composefluent.icons.regular.EyeOff
import io.github.composefluent.icons.regular.Filter
import io.github.composefluent.icons.regular.Fingerprint
import io.github.composefluent.icons.regular.Folder
import io.github.composefluent.icons.regular.FolderOpen
import io.github.composefluent.icons.regular.FolderZip
import io.github.composefluent.icons.regular.Gauge
import io.github.composefluent.icons.regular.GiftCard
import io.github.composefluent.icons.regular.Gavel
import io.github.composefluent.icons.regular.Globe
import io.github.composefluent.icons.regular.Heart
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.Home
import io.github.composefluent.icons.regular.Info
import io.github.composefluent.icons.regular.Key
import io.github.composefluent.icons.regular.Layer
import io.github.composefluent.icons.regular.Lightbulb
import io.github.composefluent.icons.regular.Link
import io.github.composefluent.icons.regular.Location
import io.github.composefluent.icons.regular.LockClosed
import io.github.composefluent.icons.regular.Mail
import io.github.composefluent.icons.regular.Map
import io.github.composefluent.icons.regular.MoreHorizontal
import io.github.composefluent.icons.regular.MoreVertical
import io.github.composefluent.icons.regular.Navigation
import io.github.composefluent.icons.regular.NumberSymbol
import io.github.composefluent.icons.regular.Open
import io.github.composefluent.icons.regular.Options
import io.github.composefluent.icons.regular.Organization
import io.github.composefluent.icons.regular.PeopleTeam
import io.github.composefluent.icons.regular.PersonSupport
import io.github.composefluent.icons.regular.PersonCircle
import io.github.composefluent.icons.regular.Phone
import io.github.composefluent.icons.regular.PhoneUpdate
import io.github.composefluent.icons.regular.Pin
import io.github.composefluent.icons.regular.PaintBrush
import io.github.composefluent.icons.regular.PlayCircle
import io.github.composefluent.icons.regular.ReceiptMoney
import io.github.composefluent.icons.regular.ScanQrCode
import io.github.composefluent.icons.regular.Subtract
import io.github.composefluent.icons.regular.PlugConnected
import io.github.composefluent.icons.regular.PuzzlePiece
import io.github.composefluent.icons.regular.QuestionCircle
import io.github.composefluent.icons.regular.Save
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.Send
import io.github.composefluent.icons.regular.Server
import io.github.composefluent.icons.regular.Settings
import io.github.composefluent.icons.regular.Share
import io.github.composefluent.icons.regular.Shield
import io.github.composefluent.icons.regular.ShieldCheckmark
import io.github.composefluent.icons.regular.ShieldDismiss
import io.github.composefluent.icons.regular.ShieldError
import io.github.composefluent.icons.regular.ShieldKeyhole
import io.github.composefluent.icons.regular.Sparkle
import io.github.composefluent.icons.regular.Star
import io.github.composefluent.icons.regular.Storage
import io.github.composefluent.icons.regular.StyleGuide
import io.github.composefluent.icons.regular.Timer
import io.github.composefluent.icons.regular.Warning
import io.github.composefluent.icons.regular.Wallet
import io.github.composefluent.icons.regular.WeatherMoon
import io.github.composefluent.icons.regular.Wifi1
import io.github.composefluent.icons.regular.WindowDevTools
import io.github.composefluent.icons.regular.Wrench
import io.github.composefluent.icons.filled.Apps as FilledApps
import io.github.composefluent.icons.filled.AppsList as FilledAppsList
import io.github.composefluent.icons.filled.CheckmarkCircle as FilledCheckmarkCircle
import io.github.composefluent.icons.filled.DeveloperBoard as FilledDeveloperBoard
import io.github.composefluent.icons.filled.ErrorCircle as FilledErrorCircle
import io.github.composefluent.icons.filled.History as FilledHistory
import io.github.composefluent.icons.filled.Home as FilledHome
import io.github.composefluent.icons.filled.Info as FilledInfo
import io.github.composefluent.icons.filled.PeopleTeam as FilledPeopleTeam
import io.github.composefluent.icons.filled.Phone as FilledPhone
import io.github.composefluent.icons.filled.Search as FilledSearch
import io.github.composefluent.icons.filled.Settings as FilledSettings
import io.github.composefluent.icons.filled.Shield as FilledShield
import io.github.composefluent.icons.filled.ShieldCheckmark as FilledShieldCheckmark
import io.github.composefluent.icons.filled.ShieldDismiss as FilledShieldDismiss
import io.github.composefluent.icons.filled.ShieldError as FilledShieldError
import io.github.composefluent.icons.filled.Warning as FilledWarning

/**
 * Resolves known Material icon vectors to their Windows 11 Segoe Fluent equivalents from
 * `compose-fluent:fluent-icons-extended`; custom artwork and unmapped vectors are returned as-is.
 */
internal fun resolveFluentIcon(icon: ImageVector, filled: Boolean = false): ImageVector {
    val shortName = icon.name.substringAfterLast('.')
    if (filled) {
        when (shortName) {
            "Home", "HomeOutline" -> return Icons.Filled.FilledHome
            "Settings", "SettingsOutline", "SettingsSuggest" -> return Icons.Filled.FilledSettings
            "Shield", "Security" -> return Icons.Filled.FilledShield
            "VerifiedUser", "Policy", "AdminPanelSettings" -> return Icons.Filled.FilledShieldCheckmark
            "Apps" -> return Icons.Filled.FilledApps
            "List", "FormatListBulleted" -> return Icons.Filled.FilledAppsList
            "Info" -> return Icons.Filled.FilledInfo
            "PhoneAndroid", "Smartphone" -> return Icons.Filled.FilledPhone
            "Search" -> return Icons.Filled.FilledSearch
            "History", "Schedule" -> return Icons.Filled.FilledHistory
            "Group", "People" -> return Icons.Filled.FilledPeopleTeam
            "DeveloperBoard", "Memory" -> return Icons.Filled.FilledDeveloperBoard
        }
    }
    return when (shortName) {
        "AccountCircle", "Person" -> Icons.Regular.PersonCircle
        "AccountBalanceWallet" -> Icons.Regular.Wallet
        "AccountTree" -> Icons.Regular.Organization
        "Add" -> Icons.Regular.Add
        "AdminPanelSettings", "Policy", "VerifiedUser" -> Icons.Regular.ShieldCheckmark
        "Android" -> Icons.Regular.Bot
        "Apps" -> Icons.Regular.Apps
        "ArrowBack", "KeyboardArrowLeft" -> Icons.Regular.ArrowLeft
        "ArrowDropDown", "ExpandMore", "KeyboardArrowDown" -> Icons.Regular.ChevronDown
        "ArrowForward" -> Icons.Regular.ArrowForward
        "ArrowRight", "ChevronRight", "KeyboardArrowRight" -> Icons.Regular.ChevronRight
        "ChevronLeft" -> Icons.Regular.ChevronLeft
        "ExpandLess", "KeyboardArrowUp" -> Icons.Regular.ChevronUp
        "Badge" -> Icons.Regular.Badge
        "BugReport" -> Icons.Regular.Bug
        "Build", "Construction" -> Icons.Regular.Wrench
        "Cable", "Usb" -> Icons.Regular.PlugConnected
        "Calculate" -> Icons.Regular.Calculator
        "CallSplit" -> Icons.Regular.ArrowSplit
        "Check", "Done" -> Icons.Regular.Checkmark
        "CheckCircle", "CheckCircleOutline", "Verified" -> Icons.Regular.CheckmarkCircle
        "Close", "Clear", "Cancel" -> Icons.Regular.Dismiss
        "CloudSync" -> Icons.Regular.CloudSync
        "Cloud" -> Icons.Regular.Cloud
        "Code" -> Icons.Regular.Code
        "CompareArrows", "SyncAlt" -> Icons.Regular.ArrowSwap
        "ContentCopy" -> Icons.Regular.Copy
        "CrisisAlert" -> Icons.Regular.ShieldError
        "Delete", "DeleteOutline" -> Icons.Regular.Delete
        "Devices" -> Icons.Regular.Desktop
        "Description", "Source", "Article" -> Icons.Regular.DocumentText
        "Details" -> Icons.Regular.DocumentBulletList
        "DeveloperBoard", "Memory" -> Icons.Regular.DeveloperBoard
        "DeveloperMode", "Terminal" -> Icons.Regular.WindowDevTools
        "DisplaySettings", "Tune" -> Icons.Regular.Options
        "Dns" -> Icons.Regular.Server
        "Edit" -> Icons.Regular.Edit
        "Email", "MailOutline" -> Icons.Regular.Mail
        "Error", "ErrorOutline" -> Icons.Regular.ErrorCircle
        "Extension" -> Icons.Regular.PuzzlePiece
        "FactCheck" -> Icons.Regular.ClipboardCheckmark
        "FileDownload", "Download" -> Icons.Regular.ArrowDownload
        "FilterList" -> Icons.Regular.Filter
        "Fingerprint" -> Icons.Regular.Fingerprint
        "Folder" -> Icons.Regular.Folder
        "FolderOpen" -> Icons.Regular.FolderOpen
        "FolderZip" -> Icons.Regular.FolderZip
        "Gavel" -> Icons.Regular.Gavel
        "GppBad", "RemoveModerator" -> Icons.Regular.ShieldDismiss
        "Group", "People" -> Icons.Regular.PeopleTeam
        "Favorite", "FavoriteBorder" -> Icons.Regular.Heart
        "GiftCard", "Redeem" -> Icons.Regular.GiftCard
        "History" -> Icons.Regular.History
        "Home", "HomeOutline" -> Icons.Regular.Home
        "Hub" -> Icons.Regular.BranchFork
        "Info", "InfoOutline" -> Icons.Regular.Info
        "Inventory2" -> Icons.Regular.Box
        "Key", "VpnKey" -> Icons.Regular.Key
        "Language", "Public" -> Icons.Regular.Globe
        "Layers" -> Icons.Regular.Layer
        "Link" -> Icons.Regular.Link
        "List", "FormatListBulleted" -> Icons.Regular.AppsList
        "LocationOn" -> Icons.Regular.Location
        "Lock", "LockOutline" -> Icons.Regular.LockClosed
        "Map" -> Icons.Regular.Map
        "Menu", "MenuOpen" -> Icons.Regular.Navigation
        "MenuBook" -> Icons.Regular.BookOpen
        "MoreHoriz" -> Icons.Regular.MoreHorizontal
        "MoreVert" -> Icons.Regular.MoreVertical
        "Palette" -> Icons.Regular.PaintBrush
        "Style" -> Icons.Regular.StyleGuide
        "ColorLens" -> Icons.Regular.Color
        "BlurOn" -> Icons.Regular.Blur
        "DarkMode" -> Icons.Regular.WeatherMoon
        "PlayCircle" -> Icons.Regular.PlayCircle
        "PushPin" -> Icons.Regular.Pin
        "QrCodeScanner" -> Icons.Regular.ScanQrCode
        "ReceiptLong" -> Icons.Regular.ReceiptMoney
        "Remove" -> Icons.Regular.Subtract
        "SupportAgent" -> Icons.Regular.PersonSupport
        "WaterDrop" -> Icons.Regular.Drop
        "NetworkCheck", "SettingsEthernet", "Wifi" -> Icons.Regular.Wifi1
        "NewReleases", "AutoAwesome" -> Icons.Regular.Sparkle
        "NotificationsActive", "Notifications" -> Icons.Regular.AlertBadge
        "OpenInNew" -> Icons.Regular.Open
        "PhoneAndroid", "Smartphone" -> Icons.Regular.Phone
        "PrivacyTip" -> Icons.Regular.ShieldKeyhole
        "QuestionMark", "Help", "HelpOutline" -> Icons.Regular.QuestionCircle
        "Refresh", "Update", "Sync" -> Icons.Regular.ArrowClockwise
        "Save" -> Icons.Regular.Save
        "Schedule" -> Icons.Regular.Clock
        "Search" -> Icons.Regular.Search
        "Security", "Shield" -> Icons.Regular.Shield
        "Send" -> Icons.Regular.Send
        "Settings", "SettingsOutline", "SettingsSuggest" -> Icons.Regular.Settings
        "Share" -> Icons.Regular.Share
        "Speed" -> Icons.Regular.Gauge
        "Star", "StarBorder", "Stars" -> Icons.Regular.Star
        "Storage" -> Icons.Regular.Storage
        "SystemUpdate" -> Icons.Regular.PhoneUpdate
        "Tag" -> Icons.Regular.NumberSymbol
        "Timer" -> Icons.Regular.Timer
        "TipsAndUpdates", "Lightbulb" -> Icons.Regular.Lightbulb
        "VerticalAlignBottom" -> Icons.Regular.ArrowCircleDown
        "ViewInAr" -> Icons.Regular.Cube
        "Visibility" -> Icons.Regular.Eye
        "VisibilityOff" -> Icons.Regular.EyeOff
        "Warning", "WarningAmber" -> Icons.Regular.Warning
        "WorkspacePremium" -> Icons.Regular.Certificate
        else -> icon
    }
}
