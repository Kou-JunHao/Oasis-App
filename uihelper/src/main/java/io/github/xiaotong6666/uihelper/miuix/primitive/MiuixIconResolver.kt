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

package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Alarm
import top.yukonga.miuix.kmp.icon.symbol.All
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Device
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Earphones
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Gift
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Backup
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.ContactsCircle
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.DisplayBrightness
import top.yukonga.miuix.kmp.icon.symbol.DoodlePen
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Email
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Forward
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Help
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.MapAlbum
import top.yukonga.miuix.kmp.icon.symbol.MindMap
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Phone
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Promotions
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Remove1
import top.yukonga.miuix.kmp.icon.symbol.RecentTasks
import top.yukonga.miuix.kmp.icon.symbol.Replace
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Scan
import top.yukonga.miuix.kmp.icon.symbol.SearchDevice
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.icon.symbol.Starred
import top.yukonga.miuix.kmp.icon.symbol.Sidebar
import top.yukonga.miuix.kmp.icon.symbol.Stopwatch
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.icon.symbol.Timer
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.ThemeCategories
import top.yukonga.miuix.kmp.icon.symbol.Translate
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.icon.symbol.Update
import top.yukonga.miuix.kmp.icon.symbol.Wallet
import top.yukonga.miuix.kmp.icon.symbol.Wallpaper
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.util.concurrent.ConcurrentHashMap

// The native navigation item API still takes ImageVector; decode used symbols only once.
private val symbolVectors = ConcurrentHashMap<VariableSymbol, ImageVector>()
internal val VariableSymbol.nativeVector: ImageVector
    get() = symbolVectors.computeIfAbsent(this) { it.toImageVector() }

/**
 * Converts app-owned Material icon semantics into the nearest native MIUIX glyph.
 *
 * Host apps can keep one semantic icon model while MIUIX surfaces use native glyphs where the
 * mapping is genuinely equivalent. App-specific semantic icons are intentionally preserved rather
 * than collapsed into a generic MIUIX glyph.
 */
internal fun resolveMiuixIcon(source: ImageVector): ImageVector = nativeSymbol(source.name.substringAfterLast('.'))?.nativeVector ?: source

private fun nativeSymbol(name: String): VariableSymbol? = when (name) {
    "Add" -> MiuixIcons.Symbol.Add
    "AccountCircle", "Badge" -> MiuixIcons.Symbol.ContactsCircle
    "AccountBalanceWallet", "Wallet" -> MiuixIcons.Symbol.Wallet
    "AccountTree", "Hub" -> MiuixIcons.Symbol.MindMap
    "Settings", "SettingsOutline" -> MiuixIcons.Symbol.Settings
    "Android", "PhoneAndroid" -> MiuixIcons.Symbol.Phone
    "Apps" -> MiuixIcons.Symbol.GridView
    "ArrowBack" -> MiuixIcons.Symbol.Back
    "ArrowForward" -> MiuixIcons.Symbol.Forward
    "Build" -> MiuixIcons.Symbol.Tune
    "Cable", "NetworkCheck" -> MiuixIcons.Symbol.Link
    "Calculate" -> MiuixIcons.Symbol.Tasks
    "Category" -> MiuixIcons.Symbol.All
    "Check", "CheckCircle", "CheckCircleOutline", "Verified" -> MiuixIcons.Symbol.Ok
    "Cloud" -> MiuixIcons.Symbol.CloudFill
    "CloudSync" -> MiuixIcons.Symbol.Backup
    "CompareArrows", "SyncAlt" -> MiuixIcons.Symbol.Replace
    "ContentCopy" -> MiuixIcons.Symbol.Copy
    "Close" -> MiuixIcons.Symbol.Close1
    "CrisisAlert", "ErrorOutline", "GppBad", "Warning", "WarningAmber" -> MiuixIcons.Symbol.Report
    "Description", "Document" -> MiuixIcons.Symbol.Document
    "Details" -> MiuixIcons.Symbol.ListView
    "Delete" -> MiuixIcons.Symbol.Delete
    "Devices" -> MiuixIcons.Symbol.Device
    "Dns" -> MiuixIcons.Symbol.SearchDevice
    "Email" -> MiuixIcons.Symbol.Email
    "Edit" -> MiuixIcons.Symbol.Edit
    "ExpandMore" -> MiuixIcons.Symbol.ExpandMore1
    "FactCheck" -> MiuixIcons.Symbol.Tasks
    "FileDownload", "VerticalAlignBottom" -> MiuixIcons.Symbol.Download
    "FilterList" -> MiuixIcons.Symbol.Filter
    "Favorite", "Star", "Stars", "AutoAwesome" -> MiuixIcons.Symbol.Starred
    "Lock" -> MiuixIcons.Symbol.Lock
    "Folder" -> MiuixIcons.Symbol.Folder
    "Home", "HomeOutline" -> MiuixIcons.Symbol.HomeScreen
    "History" -> MiuixIcons.Symbol.RecentTasks
    "HelpOutline" -> MiuixIcons.Symbol.Help
    "Info", "TipsAndUpdates" -> MiuixIcons.Symbol.Info
    "KeyboardArrowRight" -> MiuixIcons.Symbol.ChevronForward
    "Language" -> MiuixIcons.Symbol.Translate
    "Map" -> MiuixIcons.Symbol.MapAlbum
    "MenuBook" -> MiuixIcons.Symbol.Notes
    "Menu", "MenuOpen" -> MiuixIcons.Symbol.Sidebar
    "MoreVert" -> MiuixIcons.Symbol.More
    "NewReleases" -> MiuixIcons.Symbol.Promotions
    "NotificationsActive" -> MiuixIcons.Symbol.Alarm
    "OpenInNew" -> MiuixIcons.Symbol.Forward
    "QuestionMark" -> MiuixIcons.Symbol.Help
    "Palette" -> MiuixIcons.Symbol.ThemeCategories
    "Style" -> MiuixIcons.Symbol.DoodlePen
    "Tune" -> MiuixIcons.Symbol.Tune
    "ColorLens" -> MiuixIcons.Symbol.Theme
    "BlurOn" -> MiuixIcons.Symbol.Wallpaper
    "DarkMode" -> MiuixIcons.Symbol.DisplayBrightness
    "Person" -> MiuixIcons.Symbol.Contacts
    "PlayCircle" -> MiuixIcons.Symbol.Play
    "PushPin" -> MiuixIcons.Symbol.Pin
    "QrCodeScanner" -> MiuixIcons.Symbol.Scan
    "ReceiptLong" -> MiuixIcons.Symbol.Document
    "Redeem" -> MiuixIcons.Symbol.Gift
    "Remove" -> MiuixIcons.Symbol.Remove1
    "Refresh" -> MiuixIcons.Symbol.Refresh
    "Schedule", "Timer" -> MiuixIcons.Symbol.Timer
    "Search" -> MiuixIcons.Symbol.Search
    "Speed" -> MiuixIcons.Symbol.Stopwatch
    "SystemUpdate", "Update" -> MiuixIcons.Symbol.Update
    "SupportAgent" -> MiuixIcons.Symbol.Earphones
    "Translate" -> MiuixIcons.Symbol.Translate
    "Tag" -> MiuixIcons.Symbol.Pin
    "Visibility" -> MiuixIcons.Symbol.Show
    "VisibilityOff" -> MiuixIcons.Symbol.Hide
    else -> null
}
