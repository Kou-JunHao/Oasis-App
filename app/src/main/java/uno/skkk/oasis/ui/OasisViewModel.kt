package uno.skkk.oasis.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisAuthBus
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisDeviceAction
import uno.skkk.oasis.data.OasisDeviceControlPolicy
import uno.skkk.oasis.data.OasisDeviceGroup
import uno.skkk.oasis.data.OasisDeviceStore
import uno.skkk.oasis.data.OasisDemoData
import uno.skkk.oasis.data.OasisLoginState
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisUser
import uno.skkk.oasis.data.OasisUpdateChecker
import uno.skkk.oasis.data.OasisUpdateChannel
import uno.skkk.oasis.data.OasisUpdateInstaller
import uno.skkk.oasis.data.OasisMirrorStore
import uno.skkk.oasis.data.OasisOrderPolicy
import uno.skkk.oasis.data.OasisMissionPolicy
import uno.skkk.oasis.data.OasisMissionAction
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.BuildConfig
import java.io.File
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

private const val DEVICE_ACTION_CONFIRM_ATTEMPTS = 6
private const val DEVICE_ACTION_CONFIRM_DELAY_MS = 700L
private const val DEVICE_ACTION_MESSAGE_MS = 3000L
private const val SCORE_COOLDOWN_MS = 30_000L
private const val KEY_LAST_SCORE_SUBMIT_AT = "last_score_submit_at"

class OasisViewModel(
    application: Application,
    private val demoMode: Boolean = false,
) : AndroidViewModel(application) {
    private val session = OasisSession(application.applicationContext)
    private val prefs = application.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE)
    private val deviceStore = OasisDeviceStore(application.applicationContext)
    private val initialDeviceLocal by lazy { deviceStore.load() }
    private val api = OasisApi { session.token }
    private val sessionExpiryHandled = AtomicBoolean(false)
    private val authExpiredHandler: () -> Unit = { handleAuthExpired() }
    private val startupUpdateNotice: String? = if (demoMode) {
        null
    } else {
        OasisUpdateInstaller.consumeStartupResult(application.applicationContext, BuildConfig.VERSION_NAME)
    }

    private val _state = MutableStateFlow(
        if (demoMode) {
            OasisDemoData.uiState()
        } else {
            OasisUiState(
                tokenPresent = session.token != null,
                user = session.userOrNull(),
                autoCheckUpdate = prefs.getBoolean("auto_check_update", true),
                updateChannel = OasisUpdateChannel.fromStorage(prefs.getString("update_channel", null)),
                scoreCooldownUntil = prefs.getLong(KEY_LAST_SCORE_SUBMIT_AT, 0L).let { submitted ->
                    if (submitted > 0L) submitted + SCORE_COOLDOWN_MS else 0L
                },
                deviceGroups = initialDeviceLocal.groups,
                deviceGroupMap = initialDeviceLocal.groupMap,
                deviceNotes = initialDeviceLocal.notes,
                pinnedDeviceIds = initialDeviceLocal.pinnedIds,
                walletOrder = prefs.getString("wallet_order", "").orEmpty()
                    .split('\u001F').filter { it.isNotBlank() },
                toastMessage = startupUpdateNotice,
            )
        },
    )
    val state: StateFlow<OasisUiState> = _state.asStateFlow()

    private val _loginState = MutableStateFlow(OasisLoginState())
    val loginState: StateFlow<OasisLoginState> = _loginState.asStateFlow()
    private var loading = false
    private var pollingDevices = false
    private var lastScoreSubmitAt = prefs.getLong(KEY_LAST_SCORE_SUBMIT_AT, 0L)

    init {
        if (!demoMode) {
            OasisAuthBus.onExpired = authExpiredHandler
            registerInstallResultReceiver()
            if (session.token != null) refresh() else refreshCaptcha()
            if (_state.value.autoCheckUpdate) checkUpdate(manual = false)
        }
    }

    fun reloadSession() {
        if (demoMode) return
        val present = session.token != null
        if (present) sessionExpiryHandled.set(false)
        _state.update {
            it.copy(
                tokenPresent = present,
                user = session.userOrNull(),
                error = null,
                actionMessage = null,
            )
        }
        if (present) refresh() else refreshCaptcha()
    }

    fun refresh(silent: Boolean = false) {
        if (demoMode) return
        if (session.token == null) {
            _state.update { it.copy(tokenPresent = false, loading = false, refreshing = false) }
            return
        }
        if (loading || _state.value.busyDeviceId != null) return
        loading = true
        if (!silent) {
            _state.update {
                it.copy(
                    tokenPresent = true,
                    loading = it.devices.isEmpty() && it.score == null,
                    refreshing = it.devices.isNotEmpty() || it.score != null,
                    error = null,
                )
            }
        }
        viewModelScope.launch {
            val orderFilterAtLoad = _state.value.orderFilterStatus
            val result = withContext(Dispatchers.IO) { loadSnapshot(orderFilterAtLoad) }
            loading = false
            val tokenAlive = session.token != null
            _state.update { current ->
                val filterMatches = orderFilterAtLoad == current.orderFilterStatus
                val orderedWallets = orderWalletsForState(
                    result.wallets ?: current.wallets,
                    current.walletOrder,
                )
                if (filterMatches) loadedOrdersPage = 0
                current.copy(
                    loading = false,
                    refreshing = false,
                    tokenPresent = tokenAlive,
                    user = result.user?.let { fresh ->
                        if (fresh.useScore == null) {
                            fresh.copy(useScore = current.user?.useScore ?: session.userOrNull()?.useScore ?: 0)
                        } else {
                            fresh
                        }
                    } ?: current.user ?: session.userOrNull(),
                    devices = result.devices?.let { mergeFetchedDevices(current, it) } ?: current.devices,
                    score = result.score ?: current.score,
                    orders = if (filterMatches) {
                        result.orders?.let(OasisOrderPolicy::sortedNewestFirst) ?: current.orders
                    } else {
                        current.orders
                    },
                    wallet = orderedWallets.firstOrNull() ?: result.wallet ?: current.wallet,
                    wallets = orderedWallets,
                    error = if (silent) current.error else result.error,
                    ordersTotal = if (filterMatches) result.ordersTotal ?: current.ordersTotal else current.ordersTotal,
                )
            }
        }
    }

    fun pollDevices() {
        if (demoMode) return
        if (session.token == null || loading || pollingDevices || _state.value.busyDeviceId != null) return
        pollingDevices = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { api.fetchDevices() } }
            pollingDevices = false
            result.getOrNull()?.let { fresh ->
                _state.update { current ->
                    current.copy(devices = mergeFetchedDevices(current, fresh))
                }
            }
        }
    }

    fun setOrderFilterStatus(status: Int?) {
        if (_state.value.orderFilterStatus == status) return
        loadedOrdersPage = 0
        _state.update {
            it.copy(
                orderFilterStatus = status,
                orders = emptyList(),
                ordersTotal = 0,
                ordersLoadingMore = false,
                orderCancelMessage = null,
                refreshing = true,
                error = null,
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.fetchOrdersPage(0, 20, status) }
            }
            val pageData = result.getOrNull()
            _state.update { state ->
                if (state.orderFilterStatus != status) return@update state
                if (pageData != null) {
                    state.copy(
                        orders = OasisOrderPolicy.sortedNewestFirst(pageData.orders),
                        ordersTotal = pageData.total,
                        refreshing = false,
                    )
                } else {
                    state.copy(
                        refreshing = false,
                        error = result.exceptionOrNull()?.message ?: "加载订单失败",
                    )
                }
            }
        }
    }

    fun clearOrderCancelMessage() {
        _state.update { it.copy(orderCancelMessage = null) }
    }

    fun cancelOrder(order: OasisOrder) {
        val current = _state.value
        if (current.cancellingOrderId != null) return
        if (!OasisOrderPolicy.canCancel(order)) {
            _state.update { it.copy(orderCancelMessage = "当前订单状态不可取消") }
            return
        }
        _state.update {
            it.copy(cancellingOrderId = order.id, orderCancelMessage = null)
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.cancelOrder(order.id) }
            }
            if (result.isSuccess) {
                _state.update { s ->
                    s.copy(
                        cancellingOrderId = null,
                        orderCancelMessage = "订单已取消",
                        orders = s.orders.map { item ->
                            if (item.id == order.id) item.copy(status = 9) else item
                        },
                    )
                }
                refresh(silent = true)
            } else {
                _state.update {
                    it.copy(
                        cancellingOrderId = null,
                        orderCancelMessage = result.exceptionOrNull()?.message ?: "取消订单失败",
                    )
                }
            }
        }
    }

    private var loadedOrdersPage = 0

    fun loadMoreOrders() {
        val current = _state.value
        if (current.ordersLoadingMore || current.orders.size >= current.ordersTotal) return
        val nextPage = loadedOrdersPage + 1
        val filterAtRequest = current.orderFilterStatus
        _state.update { it.copy(ordersLoadingMore = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.fetchOrdersPage(nextPage, 20, filterAtRequest) }
            }
            val pageData = result.getOrNull()
            if (pageData != null) {
                loadedOrdersPage = nextPage
                _state.update { state ->
                    if (state.orderFilterStatus != filterAtRequest) {
                        return@update state.copy(ordersLoadingMore = false)
                    }
                    val existingIds = state.orders.map { it.id }.toSet()
                    state.copy(
                        orders = OasisOrderPolicy.sortedNewestFirst(
                            state.orders + pageData.orders.filterNot { it.id in existingIds },
                        ),
                        ordersTotal = pageData.total,
                        ordersLoadingMore = false,
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        ordersLoadingMore = false,
                        error = result.exceptionOrNull()?.message ?: "加载订单失败",
                    )
                }
            }
        }
    }

    private fun orderWalletsForState(
        wallets: List<OasisWallet>,
        order: List<String>,
    ): List<OasisWallet> {
        if (wallets.isEmpty() || order.isEmpty()) return wallets
        val rank = order.withIndex().associate { it.value to it.index }
        val ordered = wallets.filter { it.id in rank }.sortedBy { rank[it.id] }
        val rest = wallets.filterNot { it.id in rank }
        return ordered + rest
    }

    fun moveWallet(walletId: String, direction: Int) {
        val current = _state.value.wallets
        if (current.size < 2) return
        val ids = current.map { it.id }.toMutableList()
        val index = ids.indexOf(walletId)
        val target = index + direction
        if (index < 0 || target !in ids.indices) return
        val moved = ids.removeAt(index)
        ids.add(target, moved)
        saveWalletOrder(ids)
    }

    fun resetWalletOrder() {
        prefs.edit().remove("wallet_order").apply()
        val reset = _state.value.wallets.sortedByDescending { it.total }
        _state.update {
            it.copy(walletOrder = emptyList(), wallets = reset, wallet = reset.firstOrNull() ?: it.wallet)
        }
    }

    private fun saveWalletOrder(ids: List<String>) {
        prefs.edit().putString("wallet_order", ids.joinToString("\u001F")).apply()
        val current = _state.value
        val ordered = orderWalletsForState(current.wallets, ids)
        _state.update {
            it.copy(walletOrder = ids, wallets = ordered, wallet = ordered.firstOrNull() ?: it.wallet)
        }
    }

    private data class SnapshotResult(
        val user: OasisUser? = null,
        val devices: List<OasisDevice>? = null,
        val score: OasisScore? = null,
        val orders: List<OasisOrder>? = null,
        val ordersTotal: Int? = null,
        val wallet: OasisWallet? = null,
        val wallets: List<OasisWallet>? = null,
        val error: String? = null,
    )

private fun loadSnapshot(orderFilterStatus: Int?): SnapshotResult {
        val errors = mutableListOf<String>()
        val user = runCatching { api.fetchViewInfo() }
            .onFailure { errors += "用户信息：${it.message}" }
            .getOrNull()
        if (user != null) runCatching { session.saveProfile(user) }
        val devices = runCatching { api.fetchDevices() }
            .onFailure { errors += "设备：${it.message}" }
            .getOrNull()
        val score = runCatching { api.fetchScore() }
            .onFailure { errors += "积分：${it.message}" }
            .getOrNull()
    val ordersPage = runCatching { api.fetchOrdersPage(0, 20, orderFilterStatus) }
        .onFailure { errors += "订单：${it.message}" }
        .getOrNull()
        val wallets = runCatching { api.fetchWallets() }
            .onFailure { errors += "钱包：${it.message}" }
            .getOrNull()
        return SnapshotResult(
            user = user,
            devices = devices,
            score = score,
            orders = ordersPage?.orders,
            ordersTotal = ordersPage?.total,
            wallet = wallets?.firstOrNull(),
            wallets = wallets,
            error = errors.takeIf { it.isNotEmpty() }?.joinToString("\n"),
        )
    }

    fun startDevice(device: OasisDevice) = runDeviceAction(device, start = true)

    fun stopDevice(device: OasisDevice) = runDeviceAction(device, start = false)

    private fun runDeviceAction(device: OasisDevice, start: Boolean) {
        val current = _state.value
        if (current.busyDeviceId != null) return
        val latest = current.devices.firstOrNull { it.id == device.id } ?: device
        val action = if (start) OasisDeviceAction.Start else OasisDeviceAction.Stop
        val blocked = OasisDeviceControlPolicy.blockReason(latest, action)
        if (blocked != null) {
            _state.update { it.copy(error = blocked, actionMessage = null) }
            return
        }
        val label = action.label
        val previousRunning = latest.running
        _state.update { state ->
            state.copy(
                busyDeviceId = device.id,
                error = null,
                actionMessage = null,
                devices = state.devices.map { item ->
                    if (item.id == device.id) item.copy(running = start) else item
                },
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { if (start) api.startDevice(device.id) else api.stopDevice(device.id) }
            }
            if (result.isFailure) {
                _state.update { state ->
                    state.copy(
                        busyDeviceId = null,
                        devices = state.devices.map { item ->
                            if (item.id == device.id) item.copy(running = previousRunning) else item
                        },
                        error = "设备${label}失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
                return@launch
            }

            var confirmed = false
            for (attempt in 0 until DEVICE_ACTION_CONFIRM_ATTEMPTS) {
                if (attempt > 0) delay(DEVICE_ACTION_CONFIRM_DELAY_MS)
                val fresh = withContext(Dispatchers.IO) {
                    runCatching { api.fetchDevices() }.getOrNull()
                } ?: continue
                val target = fresh.firstOrNull { it.id == device.id } ?: continue
                if (target.running == start) {
                    confirmed = true
                    _state.update { state ->
                        state.copy(devices = fresh, busyDeviceId = null)
                    }
                    break
                }
                // 指令已受理但设备状态尚未切换：保留本设备的乐观状态，只同步其它设备信息。
                _state.update { state ->
                    state.copy(
                        devices = fresh.map { item ->
                            if (item.id == device.id) item.copy(running = start) else item
                        },
                    )
                }
            }

            val message = if (confirmed) {
                "设备${label}成功"
            } else {
                "已发送${label}指令，等待设备状态更新"
            }
            _state.update { state ->
                state.copy(busyDeviceId = null, actionMessage = message)
            }
            scheduleClearActionMessage(message)
        }
    }

    private fun scheduleClearActionMessage(message: String) {
        viewModelScope.launch {
            delay(DEVICE_ACTION_MESSAGE_MS)
            _state.update { state ->
                if (state.actionMessage == message) state.copy(actionMessage = null) else state
            }
        }
    }

    /** 全量刷新或 15 秒轮询与设备指令并行时，保留操作中设备的乐观 running 状态。 */
    private fun mergeFetchedDevices(current: OasisUiState, fresh: List<OasisDevice>): List<OasisDevice> {
        val busyId = current.busyDeviceId ?: return fresh
        val pending = current.devices.firstOrNull { it.id == busyId } ?: return fresh
        return fresh.map { item ->
            if (item.id == busyId) item.copy(running = pending.running) else item
        }
    }

    fun clearActionMessage() {
        _state.update { it.copy(actionMessage = null) }
    }

    fun updateNickname(rawName: String) {
        val name = rawName.trim()
        if (name.isEmpty()) {
            _state.update { it.copy(accountMessage = "昵称不能为空") }
            return
        }
        if (name.length > 20) {
            _state.update { it.copy(accountMessage = "昵称最多 20 个字符") }
            return
        }
        if (_state.value.accountBusy) return
        _state.update { it.copy(accountBusy = true, accountMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.updateNickname(name) }
            }
            if (result.isSuccess) {
                val currentUser = _state.value.user ?: session.userOrNull() ?: OasisUser()
                val updated = currentUser.copy(name = name)
                session.saveProfile(updated)
                val message = "昵称已更新"
                _state.update {
                    it.copy(
                        accountBusy = false,
                        user = updated,
                        accountMessage = message,
                    )
                }
                scheduleClearAccountMessage(message)
            } else {
                _state.update {
                    it.copy(
                        accountBusy = false,
                        accountMessage = "修改昵称失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
            }
        }
    }

    private fun scheduleClearAccountMessage(message: String) {
        viewModelScope.launch {
            delay(DEVICE_ACTION_MESSAGE_MS)
            _state.update { state ->
                if (state.accountMessage == message) state.copy(accountMessage = null) else state
            }
        }
    }

    fun updateUseScore(enabled: Boolean) {
        if (_state.value.accountBusy) return
        _state.update { it.copy(accountBusy = true, accountMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.updateUseScore(enabled) }
            }
            if (result.isSuccess) {
                val currentUser = _state.value.user ?: session.userOrNull() ?: OasisUser()
                val updated = currentUser.copy(useScore = if (enabled) 1 else 0)
                session.saveUseScore(enabled)
                val message = if (enabled) "已开启积分抵扣" else "已关闭积分抵扣"
                _state.update {
                    it.copy(
                        accountBusy = false,
                        user = updated,
                        accountMessage = message,
                    )
                }
                scheduleClearAccountMessage(message)
            } else {
                _state.update {
                    it.copy(
                        accountBusy = false,
                        accountMessage = "修改积分抵扣设置失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
            }
        }
    }

    fun updatePayPassword(newPassword: String, oldPassword: String?) {
        if (_state.value.accountBusy) return
        if (newPassword.length != 6 || newPassword.any { !it.isDigit() }) {
            _state.update { it.copy(accountMessage = "新交易密码需为 6 位数字") }
            return
        }
        if (!oldPassword.isNullOrBlank() && (oldPassword.length != 6 || oldPassword.any { !it.isDigit() })) {
            _state.update { it.copy(accountMessage = "原交易密码需为 6 位数字") }
            return
        }
        _state.update { it.copy(accountBusy = true, accountMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.updatePayPassword(newPassword, oldPassword?.takeIf { it.isNotBlank() }) }
            }
            if (result.isSuccess) {
                val currentUser = _state.value.user ?: session.userOrNull() ?: OasisUser()
                val updated = currentUser.copy(payPwd = "Y")
                session.saveProfile(updated)
                val message = "交易密码已更新"
                _state.update {
                    it.copy(
                        accountBusy = false,
                        user = updated,
                        accountMessage = message,
                    )
                }
                scheduleClearAccountMessage(message)
            } else {
                _state.update {
                    it.copy(
                        accountBusy = false,
                        accountMessage = "修改交易密码失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
            }
        }
    }

    fun resetPayPassword() {
        if (_state.value.accountBusy) return
        _state.update { it.copy(accountBusy = true, accountMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.resetPayPassword() }
            }
            if (result.isSuccess) {
                val currentUser = _state.value.user ?: session.userOrNull() ?: OasisUser()
                session.saveProfile(currentUser.copy(payPwd = "Y"))
                val message = "交易密码已重置，新密码将通过短信发送至绑定手机号"
                _state.update {
                    it.copy(
                        accountBusy = false,
                        user = currentUser.copy(payPwd = "Y"),
                        accountMessage = message,
                    )
                }
                scheduleClearAccountMessage(message)
            } else {
                _state.update {
                    it.copy(
                        accountBusy = false,
                        accountMessage = "重置交易密码失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
            }
        }
    }

    private fun persistDeviceLocal() {
        val current = _state.value
        deviceStore.save(
            groups = current.deviceGroups,
            groupMap = current.deviceGroupMap,
            notes = current.deviceNotes,
            pinnedIds = current.pinnedDeviceIds,
        )
    }

    fun setActiveGroup(groupId: String) {
        val valid = groupId == "all" || _state.value.deviceGroups.any { it.id == groupId }
        _state.update { it.copy(activeGroupId = if (valid) groupId else "all") }
    }

    fun setDeviceSearchQuery(query: String) {
        _state.update { it.copy(deviceSearchQuery = query) }
    }

    fun clearGroupMessage() {
        _state.update { it.copy(groupMessage = null) }
    }

    fun createGroup(name: String): Boolean {
        val trimmed = name.trim()
        val current = _state.value
        if (trimmed.isEmpty()) {
            _state.update { it.copy(groupMessage = "分组名称不能为空") }
            return false
        }
        if (current.deviceGroups.any { it.name.equals(trimmed, ignoreCase = true) }) {
            _state.update { it.copy(groupMessage = "分组名称已存在") }
            return false
        }
        val group = OasisDeviceGroup(
            id = System.currentTimeMillis().toString(),
            name = trimmed,
            sortOrder = current.deviceGroups.size,
        )
        _state.update { it.copy(deviceGroups = it.deviceGroups + group, groupMessage = null) }
        persistDeviceLocal()
        return true
    }

    fun renameGroup(groupId: String, name: String): Boolean {
        val trimmed = name.trim()
        val current = _state.value
        val group = current.deviceGroups.firstOrNull { it.id == groupId } ?: return false
        if (group.isDefault) {
            _state.update { it.copy(groupMessage = "默认分组不可重命名") }
            return false
        }
        if (trimmed.isEmpty()) {
            _state.update { it.copy(groupMessage = "分组名称不能为空") }
            return false
        }
        if (current.deviceGroups.any { it.id != groupId && it.name.equals(trimmed, ignoreCase = true) }) {
            _state.update { it.copy(groupMessage = "分组名称已存在") }
            return false
        }
        _state.update {
            it.copy(
                deviceGroups = it.deviceGroups.map { item ->
                    if (item.id == groupId) item.copy(name = trimmed) else item
                },
                groupMessage = null,
            )
        }
        persistDeviceLocal()
        return true
    }

    fun deleteGroup(groupId: String) {
        if (groupId == "default") return
        val current = _state.value
        if (current.deviceGroups.none { it.id == groupId }) return
        _state.update { state ->
            state.copy(
                deviceGroups = state.deviceGroups.filterNot { it.id == groupId },
                deviceGroupMap = state.deviceGroupMap.mapValues { (_, value) ->
                    if (value == groupId) "default" else value
                },
                activeGroupId = if (state.activeGroupId == groupId) "all" else state.activeGroupId,
                groupMessage = null,
            )
        }
        persistDeviceLocal()
    }

    fun assignDeviceToGroup(deviceId: String, groupId: String) {
        val validId = groupId.takeIf { id -> _state.value.deviceGroups.any { it.id == id } } ?: "default"
        _state.update { it.copy(deviceGroupMap = it.deviceGroupMap + (deviceId to validId)) }
        persistDeviceLocal()
    }

    fun setDeviceNote(deviceId: String, note: String) {
        val normalized = note.trim().take(30)
        _state.update { state ->
            val updated = state.deviceNotes.toMutableMap()
            if (normalized.isEmpty()) updated.remove(deviceId) else updated[deviceId] = normalized
            state.copy(deviceNotes = updated)
        }
        persistDeviceLocal()
    }

    fun togglePinDevice(deviceId: String) {
        val pinned = _state.value.pinnedDeviceIds.toMutableList()
        if (!pinned.remove(deviceId)) pinned.add(deviceId)
        _state.update { it.copy(pinnedDeviceIds = pinned) }
        persistDeviceLocal()
    }

    fun addDevice(deviceId: String) {
        val cleaned = deviceId.trim().lowercase()
        if (!cleaned.matches(Regex("[0-9a-z]{12,16}"))) {
            _state.update { it.copy(actionMessage = "设备 ID 应为 12-16 位字母数字") }
            return
        }
        if (_state.value.deviceListBusy) return
        _state.update { it.copy(deviceListBusy = true, actionMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { api.addDevice(cleaned) } }
            if (result.isSuccess) {
                _state.update { it.copy(deviceListBusy = false, actionMessage = "设备已添加") }
                delay(300)
                refresh()
            } else {
                _state.update {
                    it.copy(deviceListBusy = false, actionMessage = result.exceptionOrNull()?.message ?: "添加设备失败")
                }
            }
        }
    }

    fun removeDevice(device: OasisDevice) {
        if (_state.value.deviceListBusy) return
        _state.update { it.copy(deviceListBusy = true, actionMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { api.removeDevice(device.id) } }
            if (result.isSuccess) {
                _state.update {
                    it.copy(
                        deviceListBusy = false,
                        devices = it.devices.filterNot { item -> item.id == device.id },
                        actionMessage = "设备已移除",
                    )
                }
                delay(300)
                refresh()
            } else {
                _state.update {
                    it.copy(deviceListBusy = false, actionMessage = result.exceptionOrNull()?.message ?: "移除设备失败")
                }
            }
        }
    }

    fun signIn() {
        val current = _state.value
        val score = current.score ?: return
        if (current.scoreBusy) return
        val uid = current.user?.id.orEmpty()
        if (uid.isBlank() || score.dailyAdId.isBlank()) {
            _state.update { it.copy(scoreMessage = "无法获取签到信息") }
            return
        }
        val weekday = LocalDate.now().dayOfWeek.value
        if ((score.weekMask and (1 shl (weekday - 1))) != 0) {
            _state.update { it.copy(scoreMessage = "今日已签到") }
            return
        }
        val cooldownRemaining = lastScoreSubmitAt + SCORE_COOLDOWN_MS - System.currentTimeMillis()
        if (cooldownRemaining > 0L) {
            val seconds = ((cooldownRemaining + 999L) / 1000L).toInt()
            _state.update { it.copy(scoreMessage = "请 ${seconds} 秒后再试") }
            return
        }
        beginScoreCooldown()
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.submitSignIn(score.dailyAdId, score.dailyBaseScore, weekday, uid) }
            }
            val submitted = result.getOrNull()
            if (submitted != null) {
                _state.update {
                    it.copy(
                        scoreBusy = false,
                        scoreMessage = if (submitted.gained > 0) {
                            "签到成功 +${submitted.gained}"
                        } else {
                            submitted.message
                        },
                    )
                }
            } else {
                _state.update {
                    it.copy(scoreBusy = false, scoreMessage = result.exceptionOrNull()?.message ?: "签到失败")
                }
            }
            delay(800)
            refresh()
        }
    }

    fun executeTask(mission: ScoreMission) {
        val current = _state.value
        val score = current.score ?: return
        if (current.scoreBusy) return
        val uid = current.user?.id.orEmpty()
        if (uid.isBlank()) {
            _state.update { it.copy(scoreMessage = "无法获取账号 UID") }
            return
        }
        val availability = OasisMissionPolicy.availability(
            mission = mission,
            progress = score.missionProgress(mission),
            total = score.missionTotal(mission),
        )
        if (availability.action == OasisMissionAction.OpenWeb) {
            _state.update { it.copy(scoreMessage = "请在任务页面内完成官方任务") }
            return
        }
        if (!availability.supported) {
            _state.update { it.copy(scoreMessage = availability.reason) }
            return
        }
        if (score.remaining(mission) <= 0) {
            _state.update { it.copy(scoreMessage = "任务已完成") }
            return
        }
        if (mission.score <= 0) return
        if (mission.refId == "1705776998") {
            _state.update { it.copy(scoreMessage = "需在官方 App 完成激励视频") }
            return
        }
        val cooldownRemaining = lastScoreSubmitAt + SCORE_COOLDOWN_MS - System.currentTimeMillis()
        if (cooldownRemaining > 0L) {
            val seconds = ((cooldownRemaining + 999L) / 1000L).toInt()
            _state.update { it.copy(scoreMessage = "请 ${seconds} 秒后再试") }
            return
        }
        beginScoreCooldown()
        _state.update { it.copy(scoreBusy = true, scoreMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.submitTask(mission, uid) }
            }
            val submitted = result.getOrNull()
            if (submitted != null) {
                _state.update {
                    it.copy(
                        scoreBusy = false,
                        scoreMessage = if (submitted.gained > 0) {
                            "+${submitted.gained} 积分"
                        } else {
                            submitted.message
                        },
                    )
                }
            } else {
                _state.update {
                    it.copy(scoreBusy = false, scoreMessage = result.exceptionOrNull()?.message ?: "任务提交失败")
                }
            }
            delay(800)
            refresh()
        }
    }

    fun clearScoreMessage() {
        _state.update { it.copy(scoreMessage = null) }
    }

    private fun beginScoreCooldown() {
        val now = System.currentTimeMillis()
        lastScoreSubmitAt = now
        prefs.edit().putLong(KEY_LAST_SCORE_SUBMIT_AT, now).apply()
        _state.update {
            it.copy(
                scoreBusy = true,
                scoreMessage = null,
                scoreCooldownUntil = now + SCORE_COOLDOWN_MS,
            )
        }
    }

    fun loadScoreRecords() {
        if (_state.value.recordsLoading) return
        _state.update { it.copy(recordsLoading = true, recordsError = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.fetchScoreRecords(page = 0, size = 50) }
            }
            val records = result.getOrNull()
            _state.update {
                it.copy(
                    recordsLoading = false,
                    scoreRecords = records ?: it.scoreRecords,
                    recordsError = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun setAutoCheckUpdate(enabled: Boolean) {
        prefs.edit().putBoolean("auto_check_update", enabled).apply()
        _state.update { it.copy(autoCheckUpdate = enabled) }
    }

    fun setUpdateChannel(channel: OasisUpdateChannel) {
        if (_state.value.updateDownloading) return
        prefs.edit().putString("update_channel", channel.storageValue).apply()
        _state.update {
            it.copy(
                updateChannel = channel,
                updateInfo = null,
                updateMessage = null,
                updateDownloadError = null,
            )
        }
    }

    fun showToast(message: String) {
        _state.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _state.update {
            it.copy(
                toastMessage = null,
                scoreMessage = null,
                accountMessage = null,
                actionMessage = null,
                orderCancelMessage = null,
                updateMessage = null,
            )
        }
    }

    fun clearAccountMessage() {
        _state.update { it.copy(accountMessage = null) }
    }

    fun clearUpdateMessage() {
        _state.update { it.copy(updateMessage = null, updateDownloadError = null) }
    }

    fun dismissUpdate() {
        if (_state.value.updateDownloading) return
        _state.update {
            it.copy(
                updateInfo = null,
                updateMessage = null,
                updateProgress = null,
                updateDownloadError = null,
            )
        }
    }

    fun checkUpdate(manual: Boolean = true) {
        if (_state.value.updateChecking || _state.value.updateDownloading) return
        _state.update { it.copy(updateChecking = true, updateMessage = null, updateDownloadError = null) }
        viewModelScope.launch {
            val appContext = getApplication<Application>()
            val channel = _state.value.updateChannel
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val mirrors = OasisMirrorStore.allMirrors(appContext)
                    val selectedMirror = OasisMirrorStore.selectedMirror(appContext)
                    OasisUpdateChecker.check(
                        selectedMirror = selectedMirror,
                        allMirrors = mirrors,
                        channel = channel,
                    )
                }
            }
            val info = result.getOrNull()
            _state.update {
                if (it.updateChannel != channel) {
                    return@update it.copy(updateChecking = false)
                }
                it.copy(
                    updateChecking = false,
                    updateInfo = when {
                        info != null -> info
                        manual -> null
                        else -> it.updateInfo
                    },
                    updateMessage = when {
                        result.isFailure -> if (manual) "检查失败：${result.exceptionOrNull()?.message ?: "网络错误"}" else null
                        info == null -> if (manual) "当前已是最新版本" else null
                        else -> null
                    },
                )
            }
        }
    }

    private var installResultReceiverRegistered = false
    private val installResultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val app = getApplication<Application>()
            val success = intent?.getBooleanExtra(OasisUpdateInstaller.EXTRA_SUCCESS, false) ?: false
            val message = intent?.getStringExtra(OasisUpdateInstaller.EXTRA_MESSAGE)
                ?.takeIf { it.isNotBlank() }
                ?: if (success) "安装成功" else "安装失败"
            OasisUpdateInstaller.clearStoredResult(app)
            _state.update {
                it.copy(
                    updateDownloading = false,
                    updateProgress = null,
                    updateMessage = message,
                    updateDownloadError = if (success) null else message,
                    toastMessage = message,
                )
            }
        }
    }

    private fun registerInstallResultReceiver() {
        if (installResultReceiverRegistered) return
        ContextCompat.registerReceiver(
            getApplication(),
            installResultReceiver,
            IntentFilter(OasisUpdateInstaller.ACTION_INSTALL_RESULT),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        installResultReceiverRegistered = true
    }

    fun downloadUpdate() {
        val info = _state.value.updateInfo ?: return
        if (_state.value.updateDownloading) return
        if (info.downloadUrl.isBlank()) {
            val message = "没有可用的安装包"
            _state.update { it.copy(updateDownloadError = message, toastMessage = message) }
            return
        }
        val app = getApplication<Application>()
        if (!OasisUpdateInstaller.canStartInstall(app)) {
            val opened = OasisUpdateInstaller.openInstallPermissionSettings(app)
            val message = if (opened) "请允许安装未知应用后重试" else "无法打开安装权限设置"
            _state.update { it.copy(updateDownloadError = message, toastMessage = message) }
            return
        }
        val cached = OasisUpdateInstaller.cachedApk(app, info.tagName)
        if (OasisUpdateInstaller.isApkFile(cached)) {
            installUpdate(cached, info.tagName)
            return
        }
        _state.update {
            it.copy(
                updateDownloading = true,
                updateProgress = 0,
                updateDownloadError = null,
                updateMessage = "开始下载…",
                toastMessage = "开始下载…",
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    OasisUpdateInstaller.download(app, info.downloadUrl, info.tagName) { percent ->
                        _state.update { current ->
                            if (current.updateDownloading) current.copy(updateProgress = percent) else current
                        }
                    }
                }
            }
            val file = result.getOrNull()
            if (file != null) {
                _state.update { it.copy(updateDownloading = false, updateProgress = 100) }
                installUpdate(file, info.tagName)
            } else {
                val message = "下载失败：${result.exceptionOrNull()?.message ?: "网络错误"}"
                _state.update {
                    it.copy(
                        updateDownloading = false,
                        updateProgress = null,
                        updateDownloadError = message,
                        toastMessage = message,
                    )
                }
            }
        }
    }

    private fun installUpdate(file: File, version: String) {
        val app = getApplication<Application>()
        if (!OasisUpdateInstaller.canStartInstall(app)) {
            val opened = OasisUpdateInstaller.openInstallPermissionSettings(app)
            val message = if (opened) "请允许安装未知应用后重试" else "无法打开安装权限设置"
            _state.update { it.copy(updateDownloadError = message, toastMessage = message) }
            return
        }
        runCatching { OasisUpdateInstaller.install(app, file, version) }
            .onSuccess {
                val message = "已调起安装，请在系统界面确认"
                _state.update {
                    it.copy(
                        updateInfo = null,
                        updateDownloading = false,
                        updateProgress = null,
                        updateDownloadError = null,
                        updateMessage = message,
                        toastMessage = message,
                    )
                }
            }
            .onFailure { error ->
                file.delete()
                val message = "无法启动安装：${error.message ?: "未知错误"}"
                _state.update {
                    it.copy(
                        updateDownloading = false,
                        updateProgress = null,
                        updateDownloadError = message,
                        toastMessage = message,
                    )
                }
            }
    }

    private fun handleAuthExpired() {
        if (session.token == null) return
        if (!sessionExpiryHandled.compareAndSet(false, true)) return
        session.clear()
        viewModelScope.launch(Dispatchers.Main.immediate) {
            val local = deviceStore.load()
            val message = "登录状态已过期，请重新登录"
            _state.value = OasisUiState(
                tokenPresent = false,
                autoCheckUpdate = prefs.getBoolean("auto_check_update", true),
                updateChannel = OasisUpdateChannel.fromStorage(prefs.getString("update_channel", null)),
                scoreCooldownUntil = if (lastScoreSubmitAt > 0L) lastScoreSubmitAt + SCORE_COOLDOWN_MS else 0L,
                deviceGroups = local.groups,
                deviceGroupMap = local.groupMap,
                deviceNotes = local.notes,
                pinnedDeviceIds = local.pinnedIds,
                walletOrder = prefs.getString("wallet_order", "").orEmpty()
                    .split('\u001F').filter { it.isNotBlank() },
                toastMessage = message,
            )
            _loginState.value = OasisLoginState(notice = message)
            refreshCaptcha()
        }
    }

    override fun onCleared() {
        if (installResultReceiverRegistered) {
            runCatching { getApplication<Application>().unregisterReceiver(installResultReceiver) }
        }
        installResultReceiverRegistered = false
        if (OasisAuthBus.onExpired === authExpiredHandler) {
            OasisAuthBus.onExpired = null
        }
        super.onCleared()
    }

    fun logout() {
        sessionExpiryHandled.set(false)
        session.clear()
        val local = deviceStore.load()
        _state.value = OasisUiState(
            tokenPresent = false,
            autoCheckUpdate = prefs.getBoolean("auto_check_update", true),
            updateChannel = OasisUpdateChannel.fromStorage(prefs.getString("update_channel", null)),
            scoreCooldownUntil = if (lastScoreSubmitAt > 0L) lastScoreSubmitAt + SCORE_COOLDOWN_MS else 0L,
            deviceGroups = local.groups,
            deviceGroupMap = local.groupMap,
            deviceNotes = local.notes,
            pinnedDeviceIds = local.pinnedIds,
            walletOrder = prefs.getString("wallet_order", "").orEmpty()
                .split('\u001F').filter { it.isNotBlank() },
        )
        _loginState.value = OasisLoginState()
        refreshCaptcha()
    }

    fun updateLoginPhone(value: String) {
        _loginState.update { it.copy(phone = value.filter(Char::isDigit).take(11), error = null) }
    }

    fun updateCaptchaCode(value: String) {
        _loginState.update { it.copy(captchaCode = value.trim().take(8), error = null) }
    }

    fun updateSmsCode(value: String) {
        _loginState.update { it.copy(smsCode = value.filter(Char::isDigit).take(8), error = null) }
    }

    fun clearLoginMessage() {
        _loginState.update { it.copy(error = null, notice = null) }
    }

    fun refreshCaptcha() {
        if (_loginState.value.captchaLoading) return
        val s = Random.nextDouble()
        _loginState.update {
            it.copy(captchaLoading = true, captchaS = s, captchaCode = "", error = null)
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.fetchCaptcha(s, System.currentTimeMillis()) }
            }
            val bytes = result.getOrNull()
            _loginState.update {
                it.copy(
                    captchaLoading = false,
                    captchaBytes = bytes ?: it.captchaBytes,
                    error = result.exceptionOrNull()?.let { e -> "验证码加载失败：${e.message ?: "未知错误"}" },
                )
            }
        }
    }

    fun requestSmsCode() {
        val login = _loginState.value
        if (login.sendingSms || login.smsCountdown > 0) return
        if (login.phone.length != 11) {
            _loginState.update { it.copy(error = "请输入 11 位手机号") }
            return
        }
        if (login.captchaCode.isBlank()) {
            _loginState.update { it.copy(error = "请输入图形验证码") }
            return
        }
        _loginState.update { it.copy(sendingSms = true, error = null, notice = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.sendSmsCode(login.captchaS, login.phone, login.captchaCode) }
            }
            if (result.isSuccess) {
                _loginState.update { it.copy(sendingSms = false, notice = "验证码已发送", smsCountdown = 60) }
                while (_loginState.value.smsCountdown > 0) {
                    delay(1000)
                    _loginState.update { it.copy(smsCountdown = (it.smsCountdown - 1).coerceAtLeast(0)) }
                }
            } else {
                _loginState.update {
                    it.copy(sendingSms = false, error = result.exceptionOrNull()?.message ?: "验证码发送失败")
                }
                refreshCaptcha()
            }
        }
    }

    fun login() {
        val login = _loginState.value
        if (login.loggingIn) return
        if (login.phone.length != 11) {
            _loginState.update { it.copy(error = "请输入 11 位手机号") }
            return
        }
        if (login.smsCode.isBlank()) {
            _loginState.update { it.copy(error = "请输入短信验证码") }
            return
        }
        _loginState.update { it.copy(loggingIn = true, error = null, notice = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { api.login(login.phone, login.smsCode) }
            }
            val logged = result.getOrNull()
            if (logged != null) {
                sessionExpiryHandled.set(false)
                session.saveLogin(logged.token, logged.uid, login.phone)
                _loginState.value = OasisLoginState()
                _state.value = OasisUiState(tokenPresent = true, user = session.userOrNull(), loading = true)
                refresh()
            } else {
                _loginState.update {
                    it.copy(loggingIn = false, error = result.exceptionOrNull()?.message ?: "登录失败")
                }
                refreshCaptcha()
            }
        }
    }

    class Factory(
        private val application: Application,
        private val demoMode: Boolean = false,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OasisViewModel(application, demoMode) as T
        }
    }
}
