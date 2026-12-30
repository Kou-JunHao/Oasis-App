package uno.skkk.oasis.data

data class OasisUser(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val avatar: String = "",
)

data class OasisDevice(
    val id: String,
    val name: String,
    val endpointId: String = "",
    val endpointName: String = "",
    val address: String = "",
    val image: String = "",
    val geneStatus: Int = -1,
    val online: Boolean? = null,
    val running: Boolean? = null,
)

data class OasisDeviceGene(
    val totalOut: Double = 0.0,
    val status: Int = 99,
    val mode: Int = 0,
    val velocity: Double = 0.0,
    val pulse: Int = 0,
    val error: Int = 0,
    val offCount: Int = 0,
) {
    val running: Boolean get() = status != 99
    val hasError: Boolean get() = error != 0
}

data class OasisDeviceSub(
    val out: Double = 0.0,
    val status: Int = 0,
) {
    val active: Boolean get() = status != 0
}

data class OasisDeviceRuntime(
    val id: String = "",
    val online: Boolean = false,
    val gene: OasisDeviceGene? = null,
    val subs: List<OasisDeviceSub> = emptyList(),
    val prepay: Boolean = false,
)

data class OasisDeviceGroup(
    val id: String,
    val name: String,
    val deviceIds: List<String> = emptyList(),
    val sortOrder: Int = 0,
    val isDefault: Boolean = false,
)

data class ScoreMission(
    val refId: String,
    val name: String,
    val score: Int,
    val limit: Int,
    val id: String = "",
    val desc: String = "",
    val url: String = "",
    val type: Int = 0,
    val atype: Int = 0,
    val mtype: Int = 0,
    val apply: List<Int> = emptyList(),
    val stype: List<Int> = emptyList(),
    val range: List<Int> = emptyList(),
    val imgs: List<String> = emptyList(),
    val validTime: Int = 0,
)

data class OasisScore(
    val validScore: Int = 0,
    val totalScore: Int = 0,
    val missions: List<ScoreMission> = emptyList(),
    val dailyAdId: String = "",
    val dailyBaseScore: Int = 0,
    val weekMask: Int = 0,
    val limits: Map<String, Int> = emptyMap(),
    val signInRules: List<ScoreSignInRule> = emptyList(),
) {
    val moneyText: String get() = "≈¥${String.format("%.2f", validScore / 1000.0)}"

    /**
     * 与官方 o0.b(refId, mission.limit) 一致：
     * - limits 中无该 refId 时进度为 0；
     * - limit == -1 时回退到任务自身 limit；
     * - 其余情况使用服务端 limits 值。
     */
    fun missionProgress(mission: ScoreMission): Int {
        if (!limits.containsKey(mission.refId)) return 0
        val value = limits[mission.refId] ?: 0
        return if (value == -1) mission.limit else value
    }

    fun missionTotal(mission: ScoreMission): Int = kotlin.math.abs(mission.limit)

    fun missionProgressText(mission: ScoreMission): String =
        "${missionProgress(mission)}/${missionTotal(mission)}"

    fun remaining(mission: ScoreMission): Int = missionProgress(mission).coerceAtLeast(0)
}

data class ScoreSignInRule(
    val weekMask: Int = 0,
    val score: Int = 0,
    val message: String = "",
)

data class OasisOrder(
    val id: String,
    val message: String,
    val payment: Double = 0.0,
    val ctime: Long = 0L,
    val status: Int = 0,
)

data class OasisScoreSubmitResult(
    val success: Boolean,
    val message: String,
    val gained: Int = 0,
)

data class OasisScoreRecord(
    val title: String,
    val score: Int,
    val ctime: Long,
    val type: Int = 0,
)

data class OasisWallet(
    val id: String = "",
    val name: String = "",
    val endpointId: String = "",
    val total: Double = 0.0,
    val cash: Double = 0.0,
    val gift: Double = 0.0,
)

data class OasisRechargeProduct(
    val id: String,
    val name: String,
    val price: Double = 0.0,
    val originPrice: Double? = null,
    val description: String = "",
)

data class OasisOrdersPage(
    val orders: List<OasisOrder>,
    val total: Int,
)

object OasisOrderPolicy {
    /** 仅未付款(1)与待确认(2)允许尝试取消；已付款/已完成订单不提供入口。 */
    fun canCancel(status: Int): Boolean = status == 1 || status == 2
}

data class OasisOrderDetail(
    val id: String = "",
    val message: String = "",
    val payment: Double = 0.0,
    val ctime: Long = 0L,
    val status: Int = 0,
    val category: Int = 0,
    val type: Int = 0,
    val ownerName: String = "",
    val ownerPhone: String = "",
)

data class OasisWalletDetail(
    val id: String = "",
    val name: String = "",
    val total: Double = 0.0,
    val onlineCash: Double = 0.0,
    val onlineGift: Double = 0.0,
    val offlineCash: Double = 0.0,
    val offlineGift: Double = 0.0,
    val updateTime: Long = 0L,
)

data class OasisScoreExchangeResult(
    val success: Boolean,
    val pending: Boolean,
    val message: String,
    val billId: String? = null,
)

data class OasisUiState(
    val tokenPresent: Boolean = false,
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val error: String? = null,
    val actionMessage: String? = null,
    val busyDeviceId: String? = null,
    val user: OasisUser? = null,
    val devices: List<OasisDevice> = emptyList(),
    val score: OasisScore? = null,
    val orders: List<OasisOrder> = emptyList(),
    val wallet: OasisWallet? = null,
    val wallets: List<OasisWallet> = emptyList(),
    val scoreBusy: Boolean = false,
    val scoreMessage: String? = null,
    val deviceListBusy: Boolean = false,
    val scoreRecords: List<OasisScoreRecord> = emptyList(),
    val recordsLoading: Boolean = false,
    val recordsError: String? = null,
    val autoCheckUpdate: Boolean = true,
    val updateChecking: Boolean = false,
    val updateInfo: OasisUpdateInfo? = null,
    val updateMessage: String? = null,
    val updateDownloading: Boolean = false,
    val updateDownloadError: String? = null,
    val deviceGroups: List<OasisDeviceGroup> = emptyList(),
    val deviceGroupMap: Map<String, String> = emptyMap(),
    val deviceNotes: Map<String, String> = emptyMap(),
    val pinnedDeviceIds: List<String> = emptyList(),
    val activeGroupId: String = "all",
    val deviceSearchQuery: String = "",
    val groupMessage: String? = null,
    val orderFilterStatus: Int? = null,
    val ordersTotal: Int = 0,
    val ordersLoadingMore: Boolean = false,
    val walletOrder: List<String> = emptyList(),
    val cancellingOrderId: String? = null,
    val orderCancelMessage: String? = null,
)

data class OasisLoginState(
    val phone: String = "",
    val captchaCode: String = "",
    val smsCode: String = "",
    val captchaBytes: ByteArray? = null,
    val captchaS: Double = 0.5,
    val captchaLoading: Boolean = false,
    val sendingSms: Boolean = false,
    val loggingIn: Boolean = false,
    val smsCountdown: Int = 0,
    val error: String? = null,
    val notice: String? = null,
)
