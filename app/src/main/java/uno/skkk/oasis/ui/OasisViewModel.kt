package uno.skkk.oasis.ui

import android.app.Application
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
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisUser
import uno.skkk.oasis.data.OasisWallet

class OasisViewModel(application: Application) : AndroidViewModel(application) {
    private val session = OasisSession(application.applicationContext)
    private val api = OasisApi { session.token }

    private val _state = MutableStateFlow(
        OasisUiState(
            tokenPresent = session.token != null,
            user = session.userOrNull(),
        ),
    )
    val state: StateFlow<OasisUiState> = _state.asStateFlow()
    private var loading = false

    init {
        if (session.token != null) refresh()
    }

    fun reloadSession() {
        val present = session.token != null
        _state.update {
            it.copy(
                tokenPresent = present,
                user = session.userOrNull(),
                error = null,
                actionMessage = null,
            )
        }
        if (present) refresh()
    }

    fun refresh() {
        if (session.token == null) {
            _state.update { it.copy(tokenPresent = false, loading = false, refreshing = false) }
            return
        }
        if (loading) return
        loading = true
        _state.update {
            it.copy(
                tokenPresent = true,
                loading = it.devices.isEmpty() && it.score == null,
                refreshing = it.devices.isNotEmpty() || it.score != null,
                error = null,
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { loadSnapshot() }
            loading = false
            val tokenAlive = session.token != null
            _state.update { current ->
                current.copy(
                    loading = false,
                    refreshing = false,
                    tokenPresent = tokenAlive,
                    user = result.user ?: current.user ?: session.userOrNull(),
                    devices = result.devices ?: current.devices,
                    score = result.score ?: current.score,
                    orders = result.orders ?: current.orders,
                    wallet = result.wallet ?: current.wallet,
                    error = result.error,
                )
            }
        }
    }

    private data class SnapshotResult(
        val user: OasisUser? = null,
        val devices: List<OasisDevice>? = null,
        val score: OasisScore? = null,
        val orders: List<OasisOrder>? = null,
        val wallet: OasisWallet? = null,
        val error: String? = null,
    )

    private fun loadSnapshot(): SnapshotResult {
        val errors = mutableListOf<String>()
        val user = runCatching { api.fetchViewInfo() }
            .onFailure { errors += "用户信息：${it.message}" }
            .getOrNull()
        val devices = runCatching { api.fetchDevices() }
            .onFailure { errors += "设备：${it.message}" }
            .getOrNull()
        val score = runCatching { api.fetchScore() }
            .onFailure { errors += "积分：${it.message}" }
            .getOrNull()
        val orders = runCatching { api.fetchOrders() }
            .onFailure { errors += "订单：${it.message}" }
            .getOrNull()
        val wallet = runCatching { api.fetchWallet() }
            .getOrNull()
        return SnapshotResult(
            user = user,
            devices = devices,
            score = score,
            orders = orders,
            wallet = wallet,
            error = errors.takeIf { it.isNotEmpty() }?.joinToString("\n"),
        )
    }

    fun startDevice(device: OasisDevice) = runDeviceAction(device, start = true)

    fun stopDevice(device: OasisDevice) = runDeviceAction(device, start = false)

    private fun runDeviceAction(device: OasisDevice, start: Boolean) {
        if (_state.value.busyDeviceId != null) return
        val label = if (start) "启动" else "停止"
        _state.update { it.copy(busyDeviceId = device.id, error = null, actionMessage = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { if (start) api.startDevice(device.id) else api.stopDevice(device.id) }
            }
            if (result.isSuccess) {
                _state.update { current ->
                    current.copy(
                        busyDeviceId = null,
                        devices = current.devices.map {
                            if (it.id == device.id) it.copy(running = start) else it
                        },
                        actionMessage = "已发送${label}指令",
                    )
                }
                delay(1200)
                refresh()
            } else {
                _state.update {
                    it.copy(
                        busyDeviceId = null,
                        error = "设备${label}失败：${result.exceptionOrNull()?.message ?: "未知错误"}",
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _state.update { it.copy(actionMessage = null) }
    }

    fun logout() {
        session.clear()
        _state.value = OasisUiState(tokenPresent = false)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OasisViewModel(application) as T
        }
    }
}
