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
import uno.skkk.oasis.data.OasisLoginState
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisUser
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.ScoreMission
import java.time.LocalDate
import kotlin.random.Random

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

    private val _loginState = MutableStateFlow(OasisLoginState())
    val loginState: StateFlow<OasisLoginState> = _loginState.asStateFlow()
    private var loading = false
    private var lastScoreSubmitAt = 0L

    init {
        if (session.token != null) refresh() else refreshCaptcha()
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
        if (present) refresh() else refreshCaptcha()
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
                    wallets = result.wallets ?: current.wallets,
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
        val wallets: List<OasisWallet>? = null,
        val error: String? = null,
    )

    private fun loadSnapshot(): SnapshotResult {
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
        val orders = runCatching { api.fetchOrders() }
            .onFailure { errors += "订单：${it.message}" }
            .getOrNull()
        val wallets = runCatching { api.fetchWallets() }
            .onFailure { errors += "钱包：${it.message}" }
            .getOrNull()
        return SnapshotResult(
            user = user,
            devices = devices,
            score = score,
            orders = orders,
            wallet = wallets?.firstOrNull(),
            wallets = wallets,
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
        if (System.currentTimeMillis() - lastScoreSubmitAt < 30_000L) {
            _state.update { it.copy(scoreMessage = "30 秒后再试") }
            return
        }
        lastScoreSubmitAt = System.currentTimeMillis()
        _state.update { it.copy(scoreBusy = true, scoreMessage = null) }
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
        if (score.remaining(mission) <= 0) {
            _state.update { it.copy(scoreMessage = "任务已完成") }
            return
        }
        if (mission.score <= 0) return
        if (mission.refId == "1705776998") {
            _state.update { it.copy(scoreMessage = "需在官方 App 完成激励视频") }
            return
        }
        if (System.currentTimeMillis() - lastScoreSubmitAt < 30_000L) {
            _state.update { it.copy(scoreMessage = "30 秒后再试") }
            return
        }
        lastScoreSubmitAt = System.currentTimeMillis()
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

    fun logout() {
        session.clear()
        _state.value = OasisUiState(tokenPresent = false)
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

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OasisViewModel(application) as T
        }
    }
}
