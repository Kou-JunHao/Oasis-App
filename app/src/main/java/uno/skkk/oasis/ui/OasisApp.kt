package uno.skkk.oasis.ui

import android.app.Application
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.xiaotong6666.uihelper.chrome.AdaptiveNavigationShell
import io.github.xiaotong6666.uihelper.chrome.NavigationShellAction
import io.github.xiaotong6666.uihelper.chrome.NavigationShellItem
import io.github.xiaotong6666.uihelper.chrome.NavigationShellTopBarMode
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.mode.LocalMiuixVisualStyle
import io.github.xiaotong6666.uihelper.mode.MiuixVisualStyle
import kotlinx.coroutines.delay
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.ui.screens.DeviceDetailScreen
import uno.skkk.oasis.ui.screens.ComplianceScreen
import uno.skkk.oasis.ui.screens.DisclaimerBody
import uno.skkk.oasis.ui.screens.DisclaimerGate
import uno.skkk.oasis.ui.screens.LicensesBody
import uno.skkk.oasis.ui.screens.ScoreRecordsScreen
import uno.skkk.oasis.ui.screens.ScannerScreen
import uno.skkk.oasis.ui.screens.RechargeScreen
import uno.skkk.oasis.ui.screens.HelpScreen
import uno.skkk.oasis.ui.screens.UpdateDialog
import uno.skkk.oasis.ui.screens.DevicesScreen
import uno.skkk.oasis.ui.screens.LoginScreen
import uno.skkk.oasis.ui.screens.OrdersScreen
import uno.skkk.oasis.ui.screens.SettingsScreen
import uno.skkk.oasis.ui.screens.WalletScreen
import uno.skkk.oasis.ui.theme.FluentCoolMicaState
import uno.skkk.oasis.ui.theme.LocalFluentCoolMicaState
import uno.skkk.oasis.ui.theme.OasisAppearanceStore
import uno.skkk.oasis.ui.theme.OasisMiuixStyle
import uno.skkk.oasis.ui.theme.OasisTheme
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import uno.skkk.oasis.widget.WidgetIntegration

@Composable
fun OasisApp() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val prefs = remember(application) { application.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE) }
    val uriHandler = LocalUriHandler.current
    val appearanceStore = remember(application) { OasisAppearanceStore(application) }
    val appearance by appearanceStore.state.collectAsStateWithLifecycle()
    val viewModel: OasisViewModel = viewModel(factory = OasisViewModel.Factory(application))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    var detailDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var compliancePage by remember { mutableStateOf<String?>(null) }
    var showScoreRecords by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var addDialogSignal by remember { mutableIntStateOf(0) }
    var rechargeWallet by remember { mutableStateOf<uno.skkk.oasis.data.OasisWallet?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var disclaimerAccepted by remember { mutableStateOf(prefs.getBoolean("disclaimer_accepted", false)) }
    LaunchedEffect(state.tokenPresent) {
        if (!state.tokenPresent) {
            detailDevice = null
            compliancePage = null
            showScoreRecords = false
            showScanner = false
            rechargeWallet = null
            showHelp = false
        }
    }
    LaunchedEffect(showScoreRecords, state.tokenPresent) {
        if (showScoreRecords && state.tokenPresent) viewModel.loadScoreRecords()
    }
    LaunchedEffect(state.devices, state.deviceNotes) {
        if (state.devices.isNotEmpty()) {
            WidgetIntegration.syncDefaultDevice(application, state.devices, state.deviceNotes)
        }
    }
    LaunchedEffect(state.tokenPresent) {
        WidgetIntegration.refreshWidgets(application)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, state.tokenPresent) {
        if (!state.tokenPresent) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(15_000)
                viewModel.pollDevices()
            }
        }
    }

    val darkTheme = when (appearance.darkMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val visualStyle = if (appearance.miuixStyle == OasisMiuixStyle.Os3) {
        MiuixVisualStyle.Os3
    } else {
        MiuixVisualStyle.Os4
    }

    CompositionLocalProvider(
        LocalMiuixVisualStyle provides visualStyle,
        LocalFluentCoolMicaState provides FluentCoolMicaState(
            enabled = appearance.fluentCoolMica,
            onEnabledChange = appearanceStore::setFluentCoolMica,
        ),
    ) {
        OasisTheme(
            darkTheme = darkTheme,
            uiMode = appearance.style,
            dynamicColor = appearance.dynamicColor,
            seedColor = androidx.compose.ui.graphics.Color(appearance.seedColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OasisThemeTokens.palette.groupedBackground),
            ) {
                if (!disclaimerAccepted) {
                    DisclaimerGate(
                        onAccept = {
                            prefs.edit().putBoolean("disclaimer_accepted", true).apply()
                            disclaimerAccepted = true
                        },
                    )
                    return@Box
                }
                val updateInfo = state.updateInfo
                if (updateInfo != null) {
                    UpdateDialog(
                        info = updateInfo,
                        downloading = state.updateDownloading,
                        error = state.updateDownloadError,
                        onDismiss = viewModel::dismissUpdate,
                        onDownload = viewModel::downloadUpdate,
                        onOpenRelease = {
                            viewModel.dismissUpdate()
                            if (updateInfo.htmlUrl.isNotBlank()) uriHandler.openUri(updateInfo.htmlUrl)
                        },
                    )
                }
                if (!state.tokenPresent) {
                    LoginScreen(
                        state = loginState,
                        onPhoneChange = viewModel::updateLoginPhone,
                        onCaptchaChange = viewModel::updateCaptchaCode,
                        onSmsChange = viewModel::updateSmsCode,
                        onRefreshCaptcha = viewModel::refreshCaptcha,
                        onRequestSms = viewModel::requestSmsCode,
                        onLogin = viewModel::login,
                    )
                    return@Box
                }
                val currentCompliancePage = compliancePage
                if (currentCompliancePage != null) {
                    ComplianceScreen(
                        title = if (currentCompliancePage == "licenses") "开源许可" else "免责声明",
                        onBack = { compliancePage = null },
                    ) {
                        if (currentCompliancePage == "licenses") LicensesBody() else DisclaimerBody()
                    }
                    return@Box
                }
                if (showScoreRecords) {
                    ScoreRecordsScreen(
                        state = state,
                        onBack = { showScoreRecords = false },
                        onRefresh = viewModel::loadScoreRecords,
                    )
                    return@Box
                }
                if (showScanner) {
                    ScannerScreen(
                        onBack = { showScanner = false },
                        onScanned = { deviceId ->
                            showScanner = false
                            viewModel.addDevice(deviceId)
                        },
                    )
                    return@Box
                }
                if (showHelp) {
                    HelpScreen(
                        onBack = { showHelp = false },
                        onOpenUrl = { url -> uriHandler.openUri(url) },
                    )
                    return@Box
                }
                val walletToRecharge = rechargeWallet
                if (walletToRecharge != null) {
                    RechargeScreen(
                        wallets = state.wallets.ifEmpty { listOfNotNull(state.wallet) },
                        initialWallet = walletToRecharge,
                        ownerId = state.user?.id.orEmpty(),
                        onBack = { rechargeWallet = null },
                        onPaid = { viewModel.refresh() },
                    )
                    return@Box
                }
                val openDevice = detailDevice
                if (openDevice != null) {
                    DeviceDetailScreen(
                        device = openDevice,
                        onBack = { detailDevice = null },
                        onRemove = {
                            detailDevice = null
                            viewModel.removeDevice(openDevice)
                        },
                    )
                    return@Box
                }

                val items = remember(viewModel) {
                    listOf(
                        NavigationShellItem(
                            title = "设备",
                            icon = Icons.Rounded.Devices,
                            topBarTitle = "设备",
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    AdaptiveFilledIconButton(
                                        onClick = { showScanner = true },
                                        miuixGlassTopBar = true,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        AdaptiveIcon(
                                            imageVector = Icons.Rounded.QrCodeScanner,
                                            contentDescription = "扫码添加",
                                            modifier = Modifier.size(20.dp),
                                            tint = adaptiveOnSurfaceColor(),
                                        )
                                    }
                                    AdaptiveFilledIconButton(
                                        onClick = { addDialogSignal++ },
                                        miuixGlassTopBar = true,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        AdaptiveIcon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "添加设备",
                                            modifier = Modifier.size(20.dp),
                                            tint = adaptiveOnSurfaceColor(),
                                        )
                                    }
                                    AdaptiveFilledIconButton(
                                        onClick = { viewModel.refresh() },
                                        miuixGlassTopBar = true,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        AdaptiveIcon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "刷新",
                                            modifier = Modifier.size(20.dp),
                                            tint = adaptiveOnSurfaceColor(),
                                        )
                                    }
                                }
                            },
                        ),
                        NavigationShellItem(
                            title = "钱包",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            topBarTitle = "钱包",
                            action = NavigationShellAction(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "刷新",
                                onClick = { viewModel.refresh() },
                            ),
                        ),
                        NavigationShellItem(
                            title = "订单",
                            icon = Icons.Rounded.ReceiptLong,
                            topBarTitle = "订单",
                            action = NavigationShellAction(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "刷新",
                                onClick = { viewModel.refresh() },
                            ),
                        ),
                        NavigationShellItem(
                            title = "设置",
                            icon = Icons.Rounded.Settings,
                            topBarTitle = "设置",
                        ),
                    )
                }

                AdaptiveNavigationShell(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = { selectedIndex = it },
                    topBarMode = NavigationShellTopBarMode.Collapsed,
                    modifier = Modifier.fillMaxSize(),
                ) { pageIndex, contentPadding, _, pageModifier ->
                    when (pageIndex) {
                        0 -> DevicesScreen(
                            state = state,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            onRefresh = viewModel::refresh,
                            onStart = viewModel::startDevice,
                            onStop = viewModel::stopDevice,
                            onOpenDevice = { detailDevice = it },
                            onAddDevice = viewModel::addDevice,
                            onOpenScanner = { showScanner = true },
                            openAddDialogSignal = addDialogSignal,
                            onSearchQueryChange = viewModel::setDeviceSearchQuery,
                            onSelectGroup = viewModel::setActiveGroup,
                            onCreateGroup = viewModel::createGroup,
                            onRenameGroup = viewModel::renameGroup,
                            onDeleteGroup = viewModel::deleteGroup,
                            onClearGroupMessage = viewModel::clearGroupMessage,
                            onSetNote = { device, note -> viewModel.setDeviceNote(device.id, note) },
                            onTogglePin = { device -> viewModel.togglePinDevice(device.id) },
                            onAssignGroup = { device, groupId ->
                                viewModel.assignDeviceToGroup(device.id, groupId)
                            },
                            onRemoveDevice = viewModel::removeDevice,
                        )
                        1 -> WalletScreen(
                            state = state,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            onRefresh = viewModel::refresh,
                            onSignIn = viewModel::signIn,
                            onExecuteTask = viewModel::executeTask,
                            onClearScoreMessage = viewModel::clearScoreMessage,
                            onOpenRecords = { showScoreRecords = true },
                            onOpenRecharge = { wallet -> rechargeWallet = wallet },
                            onMoveWallet = viewModel::moveWallet,
                            onResetWalletOrder = viewModel::resetWalletOrder,
                        )
                        2 -> OrdersScreen(
                            state = state,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            onRefresh = viewModel::refresh,
                            onFilterChange = viewModel::setOrderFilterStatus,
                            onLoadMore = viewModel::loadMoreOrders,
                            onCancelOrder = viewModel::cancelOrder,
                            onClearOrderCancelMessage = viewModel::clearOrderCancelMessage,
                        )
                        3 -> SettingsScreen(
                            state = state,
                            appearance = appearance,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            onStyleChange = appearanceStore::setStyle,
                            onDarkModeChange = appearanceStore::setDarkMode,
                            onDynamicColorChange = appearanceStore::setDynamicColor,
                            onFluentCoolMicaChange = appearanceStore::setFluentCoolMica,
                            onMiuixStyleChange = appearanceStore::setMiuixStyle,
                            onReloadSession = viewModel::reloadSession,
                            onLogout = viewModel::logout,
                            onOpenPrivacy = {
                                uriHandler.openUri("https://cloud.hnkzy.com/h5/#/pages/app/clause")
                            },
                            onOpenAgreement = {
                                uriHandler.openUri("https://cloud.hnkzy.com/h5/#/pages/app/agreement")
                            },
                            onOpenLicenses = { compliancePage = "licenses" },
                            onOpenDisclaimer = { compliancePage = "disclaimer" },
                            onOpenHelp = { showHelp = true },
                            autoCheckUpdate = state.autoCheckUpdate,
                            updateChecking = state.updateChecking,
                            updateMessage = state.updateMessage,
                            onAutoCheckUpdateChange = viewModel::setAutoCheckUpdate,
                            onCheckUpdate = { viewModel.checkUpdate(manual = true) },
                            onClearUpdateMessage = viewModel::clearUpdateMessage,
                            seedColor = appearance.seedColor,
                            onSeedColorChange = appearanceStore::setSeedColor,
                        )
                    }
                }
            }
        }
    }
}
