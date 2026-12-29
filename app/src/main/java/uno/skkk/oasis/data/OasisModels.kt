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

data class ScoreMission(
    val refId: String,
    val name: String,
    val score: Int,
    val limit: Int,
)

data class OasisScore(
    val validScore: Int = 0,
    val totalScore: Int = 0,
    val missions: List<ScoreMission> = emptyList(),
    val dailyAdId: String = "",
    val dailyBaseScore: Int = 0,
    val weekMask: Int = 0,
    val limits: Map<String, Int> = emptyMap(),
) {
    val moneyText: String get() = "≈¥${String.format("%.2f", validScore / 1000.0)}"

    fun remaining(mission: ScoreMission): Int {
        val limit = limits[mission.refId] ?: mission.limit
        return limit.coerceAtLeast(0)
    }
}

data class OasisOrder(
    val id: String,
    val message: String,
    val payment: Double = 0.0,
    val ctime: Long = 0L,
    val status: Int = 0,
)

data class OasisWallet(
    val total: Double = 0.0,
    val cash: Double = 0.0,
    val gift: Double = 0.0,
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
)
