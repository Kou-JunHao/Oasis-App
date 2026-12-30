package uno.skkk.oasis.data

data class OasisUser(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val avatar: String = "",
    val useScore: Int? = null,
    val payPwd: String = "",
    val collectionInfo: OasisCollectionInfo? = null,
)

data class OasisCollectionInfo(
    val type: Int = 0,
    val accType: Int = 0,
    val status: Int = 0,
    val oid: String = "",
    val pkName: String = "",
    val pkPn: String = "",
    val bkName: String = "",
    val bkNo: String = "",
    val bkCode: String = "",
    val holder: String = "",
    val socialCode: String = "",
    val socialName: String = "",
) {
    val isAlipay: Boolean get() = type == 3

    fun paymentMethodLabel(): String = when (type) {
        1 -> "微信"
        2 -> "微信银行卡"
        3 -> "支付宝"
        4 -> "支付宝银行卡"
        5 -> "杉德银行卡"
        else -> "未配置"
    }

    fun accountLabel(): String = pkPn.ifBlank { bkNo }.ifBlank { oid }.ifBlank { "未填写" }
}

data class OasisAgreementChannel(
    val type: Int,
    val name: String,
    val description: String = "",
    val seq: Int = 0,
    val id: String = "",
)

data class OasisAgreementSign(
    val sign: String = "",
    val status: Int = 0,
    val type: Int = 0,
    val appId: String = "",
    val code: String = "",
    val orderId: String = "",
    val liabilityId: String = "",
)

data class OasisPayChannel(
    val type: Int,
    val name: String,
    val description: String = "",
    val activity: String = "",
    val imageUrl: String = "",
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

    fun remaining(mission: ScoreMission): Int =
        (missionTotal(mission) - missionProgress(mission)).coerceAtLeast(0)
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
    val category: Int = 0,
    val type: Int = 0,
    val direction: Int = 1,
    val utime: Long = 0L,
    val endpointName: String = "",
    val deviceName: String = "",
)

data class OasisOrderProduct(
    val id: String = "",
    val name: String = "",
    val count: Int = 1,
    val price: Double = 0.0,
    val originalPrice: Double? = null,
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
    /**
     * 订单统一按创建时间倒序展示（最新在前）；创建时间缺失时回退更新时间。
     * 不按状态/更新时间重排，避免已取消或改状态的旧订单被顶到最前。
     */
    fun sortedNewestFirst(orders: List<OasisOrder>): List<OasisOrder> =
        orders.sortedWith(
            compareByDescending<OasisOrder> { it.ctime.takeIf { created -> created > 0L } ?: it.utime }
                .thenByDescending { it.utime }
                .thenByDescending { it.id },
        )

    /** 仅未付款(1)与待确认(2)允许尝试取消；已付款/已完成订单不提供入口。 */
    fun canCancel(status: Int): Boolean = status == 1 || status == 2

    fun canCancel(order: OasisOrder): Boolean =
        canCancel(order.status, order.direction)

    fun canCancel(status: Int, direction: Int): Boolean =
        direction != 2 && canCancel(status)

    /** 仅正向、未付款订单可在应用内发起支付。 */
    fun canPay(order: OasisOrder): Boolean =
        canPay(order.status, order.direction)

    fun canPay(status: Int, direction: Int = 1): Boolean =
        direction != 2 && status == 1

    /** 官方对「待确认/付款失败」显示“确认支付”，这里用于刷新/核对支付结果。 */
    fun canConfirmPayment(order: OasisOrder): Boolean =
        canConfirmPayment(order.status, order.direction)

    fun canConfirmPayment(status: Int, direction: Int = 1): Boolean =
        direction != 2 && (status == 2 || status == 4)

    /** 对齐官方 PaymentStatus + 退款方向：退款单 status=3 显示“已退款”，否则“退款中”。 */
    fun displayStatusText(status: Int, direction: Int = 1): String {
        if (direction == 2) return if (status == 3) "已退款" else "退款中"
        return when (status) {
            1 -> "未付款"
            2 -> "待确认"
            3 -> "已付款"
            4 -> "付款失败"
            5 -> "核算中"
            9 -> "已取消"
            else -> "状态 $status"
        }
    }

    /** 对齐官方 PaymentType 枚举描述。 */
    fun paymentTypeLabel(type: Int): String = when (type) {
        11, 12, 13 -> "微信支付"
        21, 22, 23, 24 -> "支付宝"
        31 -> "翼支付"
        41, 43 -> "云闪付"
        51 -> "招商银行"
        52 -> "农行支付"
        91 -> "商家钱包"
        92 -> "余额"
        93 -> "一卡通"
        else -> if (type == 0) "未知支付方式" else "其他支付（$type）"
    }

    /** 对齐官方 ProductType 枚举描述。 */
    fun productCategoryLabel(category: Int): String = when (category) {
        1 -> "钱包充值"
        2 -> "家政服务"
        3 -> "E袋洗"
        4 -> "零售商品"
        5 -> "押金"
        6 -> "设备消费"
        7 -> "设备充值"
        9 -> "VIP会员卡"
        10 -> "权益商品"
        11 -> "缴费服务"
        12 -> "积分抽奖"
        else -> "其他订单"
    }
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
    val utime: Long = 0L,
    val direction: Int = 1,
    val discount: Double = 0.0,
    val note: String = "",
    val endpointName: String = "",
    val deviceName: String = "",
    val products: List<OasisOrderProduct> = emptyList(),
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
    /** 积分获取（签到/任务）共享 30 秒冷却的结束时间戳；0 表示无冷却。 */
    val scoreCooldownUntil: Long = 0L,
    val deviceListBusy: Boolean = false,
    val accountBusy: Boolean = false,
    val accountMessage: String? = null,
    val scoreRecords: List<OasisScoreRecord> = emptyList(),
    val recordsLoading: Boolean = false,
    val recordsError: String? = null,
    val autoCheckUpdate: Boolean = true,
    val updateChannel: OasisUpdateChannel = OasisUpdateChannel.STABLE,
    val updateChecking: Boolean = false,
    val updateInfo: OasisUpdateInfo? = null,
    val updateMessage: String? = null,
    val updateDownloading: Boolean = false,
    val updateProgress: Int? = null,
    val updateDownloadError: String? = null,
    val toastMessage: String? = null,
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
