package uno.skkk.oasis.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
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
import io.github.xiaotong6666.uihelper.mode.UiMode
import kotlinx.coroutines.delay
import uno.skkk.oasis.OasisApplication
import uno.skkk.oasis.BuildConfig
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisMirrorStore
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.ui.screens.DeviceDetailScreen
import uno.skkk.oasis.ui.screens.ComplianceScreen
import uno.skkk.oasis.ui.screens.DisclaimerBody
import uno.skkk.oasis.ui.screens.DisclaimerGate
import uno.skkk.oasis.ui.screens.LicensesBody
import uno.skkk.oasis.ui.screens.ScoreRecordsScreen
import uno.skkk.oasis.ui.screens.ScannerScreen
import uno.skkk.oasis.ui.screens.RechargeScreen
import uno.skkk.oasis.ui.screens.HelpScreen
import uno.skkk.oasis.ui.screens.GitHubMirrorScreen
import uno.skkk.oasis.ui.screens.InAppWebScreen
import uno.skkk.oasis.ui.screens.InAppWebTarget
import uno.skkk.oasis.ui.screens.LegalWebScreen
import uno.skkk.oasis.ui.screens.MissionDetailScreen
import uno.skkk.oasis.ui.screens.OasisLegalPage
import uno.skkk.oasis.ui.screens.OasisToastHost
import uno.skkk.oasis.ui.screens.LocalOasisPredictiveBackEnabled
import uno.skkk.oasis.ui.screens.OrderDetailScreen
import uno.skkk.oasis.ui.screens.ScoreExchangeScreen
import uno.skkk.oasis.ui.screens.WalletDetailScreen
import uno.skkk.oasis.ui.screens.AccountSettingsScreen
import uno.skkk.oasis.ui.screens.AppearanceSettingsScreen
import uno.skkk.oasis.ui.screens.ClientVersionScreen
import uno.skkk.oasis.ui.screens.SignInScreen
import uno.skkk.oasis.ui.screens.AboutScreen
import uno.skkk.oasis.ui.screens.SupportAuthorScreen
import uno.skkk.oasis.ui.screens.SupportScreen
import uno.skkk.oasis.ui.screens.TaskCenterScreen
import uno.skkk.oasis.ui.screens.UpdateSettingsScreen
import uno.skkk.oasis.ui.screens.WaterCardsScreen
import uno.skkk.oasis.ui.screens.WebTaskScreen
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
fun OasisApp(
    demoMode: Boolean = false,
    demoStyle: String? = null,
    initialPage: String? = null,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val application = context.applicationContext as Application
    val prefs = remember(application) { application.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE) }
    val uriHandler = LocalUriHandler.current
    val appearanceStore = remember(application) { OasisAppearanceStore(application) }
    val appearance by appearanceStore.state.collectAsStateWithLifecycle()
    val viewModel: OasisViewModel = viewModel(factory = OasisViewModel.Factory(application, demoMode))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    var detailDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var compliancePage by remember { mutableStateOf<String?>(null) }
    var showScoreRecords by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var addDialogSignal by remember { mutableIntStateOf(0) }
    var rechargeWallet by remember { mutableStateOf<OasisWallet?>(null) }
    var walletDetail by remember { mutableStateOf<OasisWallet?>(null) }
    var showExchange by remember { mutableStateOf(false) }
    var orderDetail by remember { mutableStateOf<OasisOrder?>(null) }
    var detailMission by remember { mutableStateOf<ScoreMission?>(null) }
    var showMirrors by remember { mutableStateOf(false) }
    var settingsPage by remember { mutableStateOf<String?>(null) }
    var showSignIn by remember { mutableStateOf(false) }
    var showTaskCenter by remember { mutableStateOf(false) }
    var showWaterCards by remember { mutableStateOf(false) }
    var webTaskMission by remember { mutableStateOf<ScoreMission?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var helpWebTarget by remember { mutableStateOf<InAppWebTarget?>(null) }
    var legalWebPage by remember { mutableStateOf<OasisLegalPage?>(null) }
    var showLoginUpdateSettings by remember { mutableStateOf(false) }
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var pendingOpenPage by remember { mutableStateOf(initialPage) }
    var disclaimerAccepted by remember {
        mutableStateOf(demoMode || prefs.getBoolean("disclaimer_accepted", false))
    }
    LaunchedEffect(state.tokenPresent) {
        if (!state.tokenPresent) {
            detailDevice = null
            compliancePage = null
            showScoreRecords = false
            showScanner = false
            rechargeWallet = null
            walletDetail = null
            showExchange = false
            orderDetail = null
            detailMission = null
            showMirrors = false
            settingsPage = null
            showSignIn = false
            showTaskCenter = false
            showWaterCards = false
            webTaskMission = null
            showHelp = false
            helpWebTarget = null
            legalWebPage = null
        } else {
            showLoginUpdateSettings = false
        }
    }
    LaunchedEffect(state.tokenPresent, pendingOpenPage) {
        if (!state.tokenPresent || pendingOpenPage == null) return@LaunchedEffect
        when (pendingOpenPage) {
            "signin" -> {
                selectedIndex = 1
                showSignIn = true
            }
            "tasks" -> {
                selectedIndex = 1
                showTaskCenter = true
            }
            "wallet" -> selectedIndex = 1
            "settings" -> selectedIndex = 3
        }
        pendingOpenPage = null
    }
    LaunchedEffect(state.orderCancelMessage) {
        if (state.orderCancelMessage == "订单已取消") {
            orderDetail = null
        }
    }
    LaunchedEffect(showScoreRecords, state.tokenPresent) {
        if (showScoreRecords && state.tokenPresent) viewModel.loadScoreRecords()
    }
    LaunchedEffect(state.devices, state.deviceNotes) {
        if (!demoMode && state.devices.isNotEmpty()) {
            WidgetIntegration.syncDefaultDevice(application, state.devices, state.deviceNotes)
        }
    }
    LaunchedEffect(state.tokenPresent) {
        if (!demoMode) WidgetIntegration.refreshWidgets(application)
    }
    LaunchedEffect(state.score, state.wallets, state.tokenPresent) {
        if (!demoMode && state.tokenPresent) {
            WidgetIntegration.syncPointsWidget(application, state.score, state.wallets)
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, state.tokenPresent) {
        if (demoMode || !state.tokenPresent) return@LaunchedEffect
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
    val demoUiMode = remember(demoStyle) {
        when (demoStyle?.lowercase()) {
            "material" -> UiMode.Material
            "miuix" -> UiMode.Miuix
            "fluent" -> UiMode.Fluent
            "glasmio" -> UiMode.Glasmio
            else -> null
        }
    }
    val effectiveStyle = demoUiMode ?: appearance.style
    val visualStyle = if (demoUiMode != UiMode.Miuix && appearance.miuixStyle == OasisMiuixStyle.Os3) {
        MiuixVisualStyle.Os3
    } else {
        MiuixVisualStyle.Os4
    }

    CompositionLocalProvider(
        LocalMiuixVisualStyle provides visualStyle,
        LocalOasisPredictiveBackEnabled provides appearance.predictiveBack,
        LocalFluentCoolMicaState provides FluentCoolMicaState(
            enabled = appearance.fluentCoolMica,
            onEnabledChange = appearanceStore::setFluentCoolMica,
        ),
    ) {
        OasisTheme(
            darkTheme = darkTheme,
            uiMode = effectiveStyle,
            dynamicColor = appearance.dynamicColor,
            seedColor = androidx.compose.ui.graphics.Color(appearance.seedColor),
            paletteStyle = appearance.paletteStyle,
            colorSpec = appearance.colorSpec,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OasisThemeTokens.palette.groupedBackground),
            ) {
                OasisToastHost(
                    message = state.toastMessage
                        ?: state.scoreMessage
                        ?: state.accountMessage
                        ?: state.actionMessage
                        ?: state.orderCancelMessage
                        ?: state.updateMessage,
                    onDismiss = viewModel::clearToast,
                )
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
                        progress = state.updateProgress,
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
                    if (showLoginUpdateSettings) {
                        if (showMirrors) {
                            GitHubMirrorScreen(onBack = { showMirrors = false })
                            return@Box
                        }
                        UpdateSettingsScreen(
                            autoCheckUpdate = state.autoCheckUpdate,
                            updateChannel = state.updateChannel,
                            updateChecking = state.updateChecking,
                            mirrorName = OasisMirrorStore.selectedMirror(application).name,
                            onBack = { showLoginUpdateSettings = false },
                            onAutoCheckUpdateChange = viewModel::setAutoCheckUpdate,
                            onUpdateChannelChange = viewModel::setUpdateChannel,
                            onOpenMirrors = { showMirrors = true },
                            onCheckUpdate = { viewModel.checkUpdate(manual = true) },
                        )
                        return@Box
                    }
                    LoginScreen(
                        state = loginState,
                        onPhoneChange = viewModel::updateLoginPhone,
                        onCaptchaChange = viewModel::updateCaptchaCode,
                        onSmsChange = viewModel::updateSmsCode,
                        onRefreshCaptcha = viewModel::refreshCaptcha,
                        onRequestSms = viewModel::requestSmsCode,
                        onLogin = viewModel::login,
                        onOpenSettings = { showLoginUpdateSettings = true },
                    )
                    return@Box
                }
                val openLegalPage = legalWebPage
                if (openLegalPage != null) {
                    LegalWebScreen(
                        page = openLegalPage,
                        onBack = { legalWebPage = null },
                    )
                    return@Box
                }
                val currentCompliancePage = compliancePage
                if (currentCompliancePage != null) {
                    ComplianceScreen(
                        title = if (currentCompliancePage == "licenses") "开源许可" else "免责声明",
                        onBack = { compliancePage = null },
                        horizontalPadding = 16.dp,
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
                    val target = helpWebTarget
                    if (target != null) {
                        InAppWebScreen(
                            title = target.title,
                            url = target.url,
                            onBack = { helpWebTarget = null },
                        )
                    } else {
                        HelpScreen(
                            onBack = {
                                showHelp = false
                                helpWebTarget = null
                            },
                            onOpenWeb = { title, url ->
                                helpWebTarget = InAppWebTarget(title = title, url = url)
                            },
                        )
                    }
                    return@Box
                }
                val openWebTask = webTaskMission
                if (openWebTask != null) {
                    WebTaskScreen(
                        mission = openWebTask,
                        user = state.user,
                        score = state.score,
                        onBack = { webTaskMission = null },
                        onScoreUpdated = { viewModel.refresh() },
                    )
                    return@Box
                }
                val openMission = detailMission
                if (openMission != null) {
                    val activeScore = state.score
                    MissionDetailScreen(
                        mission = openMission,
                        progress = activeScore?.missionProgress(openMission) ?: 0,
                        total = activeScore?.missionTotal(openMission)
                            ?: kotlin.math.abs(openMission.limit),
                        onBack = { detailMission = null },
  onOpenWebTask = { webTaskMission = openMission },
  claiming = state.scoreBusy,
  onDirectClaim = { viewModel.executeTask(openMission) },
  cooldownUntil = state.scoreCooldownUntil,
  )
                    return@Box
                }
                val openWalletDetail = walletDetail
                if (openWalletDetail != null) {
                    WalletDetailScreen(
                        wallet = openWalletDetail,
                        onBack = { walletDetail = null },
                        onRecharge = {
                            walletDetail = null
                            rechargeWallet = openWalletDetail
                        },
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
                val openOrder = orderDetail
                if (openOrder != null) {
                    OrderDetailScreen(
                        order = openOrder,
                        cancelling = state.cancellingOrderId == openOrder.id,
                        cancelMessage = state.orderCancelMessage,
                        onBack = {
                            orderDetail = null
                            viewModel.clearOrderCancelMessage()
                        },
                        onCancel = { viewModel.cancelOrder(openOrder) },
                        onOrderChanged = { viewModel.refresh(silent = true) },
                    )
                    return@Box
                }
                if (showExchange) {
                    val exchangeWallets = state.wallets.ifEmpty { listOfNotNull(state.wallet) }
                    ScoreExchangeScreen(
                        wallets = exchangeWallets,
                        availableScore = state.score?.validScore ?: 0,
                        initialWallet = exchangeWallets.firstOrNull(),
                        onBack = { showExchange = false },
                        onChanged = { viewModel.refresh() },
                    )
                    return@Box
                }
                if (showMirrors) {
                    GitHubMirrorScreen(onBack = { showMirrors = false })
                    return@Box
                }
                when (settingsPage) {
                    "appearance" -> {
                        AppearanceSettingsScreen(
                            appearance = appearance,
                            onBack = { settingsPage = null },
                            onStyleChange = appearanceStore::setStyle,
                            onDarkModeChange = appearanceStore::setDarkMode,
                            onDynamicColorChange = appearanceStore::setDynamicColor,
                            onFluentCoolMicaChange = appearanceStore::setFluentCoolMica,
                            onMiuixStyleChange = appearanceStore::setMiuixStyle,
                            seedColor = appearance.seedColor,
                            onSeedColorChange = appearanceStore::setSeedColor,
                            onPaletteStyleChange = appearanceStore::setPaletteStyle,
                            onColorSpecChange = appearanceStore::setColorSpec,
                            onPredictiveBackChange = { enabled ->
                                appearanceStore.setPredictiveBack(enabled)
                                OasisApplication.setEnableOnBackInvokedCallback(application.applicationInfo, enabled)
                                activity?.recreate()
                            },
                        )
                        return@Box
                    }
                    "update" -> {
                        UpdateSettingsScreen(
                            autoCheckUpdate = state.autoCheckUpdate,
                            updateChannel = state.updateChannel,
                            updateChecking = state.updateChecking,
                            mirrorName = OasisMirrorStore.selectedMirror(application).name,
                            onBack = { settingsPage = null },
                            onAutoCheckUpdateChange = viewModel::setAutoCheckUpdate,
                            onUpdateChannelChange = viewModel::setUpdateChannel,
                            onOpenMirrors = { showMirrors = true },
                            onCheckUpdate = { viewModel.checkUpdate(manual = true) },
                        )
                        return@Box
                    }
                    "client" -> {
                        ClientVersionScreen(onBack = { settingsPage = null })
                        return@Box
                    }
                    "account" -> {
                        AccountSettingsScreen(
                            state = state,
                            onBack = { settingsPage = null },
                            onReloadSession = viewModel::reloadSession,
                            onLogout = viewModel::logout,
                            onShowMessage = viewModel::showToast,
                            onUpdateNickname = viewModel::updateNickname,
                            onUpdateUseScore = viewModel::updateUseScore,
                            onUpdatePayPassword = viewModel::updatePayPassword,
                            onResetPayPassword = viewModel::resetPayPassword,
                        )
                        return@Box
                    }
                    "support" -> {
                        SupportScreen(
                            onBack = { settingsPage = null },
                            onOpenHelp = {
                                helpWebTarget = null
                                showHelp = true
                            },
                            onOpenPrivacy = {
                                legalWebPage = OasisLegalPage.Privacy
                            },
                            onOpenAgreement = {
                                legalWebPage = OasisLegalPage.Agreement
                            },
                        )
                        return@Box
                    }
                    "about" -> {
                        AboutScreen(
                            onBack = { settingsPage = null },
                            onOpenLicenses = { compliancePage = "licenses" },
                            onOpenDisclaimer = { compliancePage = "disclaimer" },
                        )
                        return@Box
                    }
                    "support_author" -> {
                        SupportAuthorScreen(
                            onBack = { settingsPage = null },
                            onOpenCoffee = {
                                runCatching { uriHandler.openUri("https://buymeacoffee.com/skkk") }
                            },
                        )
                        return@Box
                    }
                }
                if (showSignIn) {
                    SignInScreen(
                        state = state,
                        onBack = { showSignIn = false },
                        onSignIn = viewModel::signIn,
                    )
                    return@Box
                }
                if (showTaskCenter) {
                    TaskCenterScreen(
                        state = state,
                        onBack = { showTaskCenter = false },
                        onOpenMission = { mission -> detailMission = mission },
                        onDirectClaim = viewModel::executeTask,
                    )
                    return@Box
                }
                if (showWaterCards) {
                    WaterCardsScreen(
                        state = state,
                        onBack = { showWaterCards = false },
                        onOpenWalletDetail = { wallet -> walletDetail = wallet },
                        onOpenRecharge = { wallet -> rechargeWallet = wallet },
                        onMoveWallet = viewModel::moveWallet,
                        onResetWalletOrder = viewModel::resetWalletOrder,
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
                            glasmioSymbol = "square.stack",
                            glasmioSelectedSymbol = "square.stack.fill",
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
                        glasmioSymbol = "square.3.layers.3d",
                        glasmioSelectedSymbol = "square.3.layers.3d",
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
                        glasmioSymbol = "clock",
                        glasmioSelectedSymbol = "clock.fill",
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
                        glasmioSymbol = "gearshape",
                        glasmioSelectedSymbol = "gearshape",
                        topBarTitle = "设置",
                        ),
                    )
                }

                AdaptiveNavigationShell(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = { selectedIndex = it },
        topBarMode = if (effectiveStyle == UiMode.Material) {
                        NavigationShellTopBarMode.Scrollable
                    } else {
                        NavigationShellTopBarMode.Collapsed
                    },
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
                    onOpenRecords = { showScoreRecords = true },
                            onOpenSignIn = { showSignIn = true },
                            onOpenTaskCenter = { showTaskCenter = true },
                            onOpenWaterCards = { showWaterCards = true },
                            onOpenExchange = { showExchange = true },
                        )
                        2 -> OrdersScreen(
                            state = state,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            onRefresh = viewModel::refresh,
                            onFilterChange = viewModel::setOrderFilterStatus,
                            onLoadMore = viewModel::loadMoreOrders,
                            onOpenOrderDetail = { order -> orderDetail = order },
                            onClearOrderCancelMessage = viewModel::clearOrderCancelMessage,
                        )
                        3 -> SettingsScreen(
                            state = state,
                            appearance = appearance,
                            contentPadding = contentPadding,
                            pageModifier = pageModifier,
                            mirrorName = OasisMirrorStore.selectedMirror(application).name,
                            onOpenAppearance = { settingsPage = "appearance" },
                            onOpenUpdate = { settingsPage = "update" },
                    onOpenClient = { settingsPage = "client" },
                    onOpenAccount = { settingsPage = "account" },
                    onOpenSupport = { settingsPage = "support" },
                    onOpenAbout = { settingsPage = "about" },
                    onOpenSupportAuthor = { settingsPage = "support_author" },
                    onOpenFeedback = {
                        runCatching { uriHandler.openUri("https://github.com/Kou-JunHao/Oasis-App/issues/new") }
                    },
                    onOpenEmail = {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:skkk@skkk.uno")).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "Oasis ${BuildConfig.VERSION_NAME} 反馈")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "\n\n---\n应用版本：${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                                    "设备：${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}",
                            )
                        }
                        runCatching { context.startActivity(intent) }
                            .onFailure { viewModel.showToast("未找到邮件应用，请发送至 skkk@skkk.uno") }
                    },
                    onOpenGitHub = {
                        runCatching { uriHandler.openUri("https://github.com/Kou-JunHao/Oasis-App") }
                    },
                )
                    }
                }
            }
        }
    }
}
