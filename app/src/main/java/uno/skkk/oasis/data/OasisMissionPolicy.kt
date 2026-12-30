package uno.skkk.oasis.data

/** 任务在官方 App 中的完成渠道与当前客户端的可用性。 */
enum class OasisMissionAction(val label: String) {
    UnavailableSsv("暂不可用"),
    OpenWeb("去完成"),
    DirectClaim("直接领取"),
    OfficialAppOnly("需官方 App"),
    QuotaReached("明天再来"),
}

data class OasisMissionAvailability(
    val action: OasisMissionAction,
    val officialMethod: String,
    val reason: String,
    val supported: Boolean = false,
)

object OasisMissionPolicy {
    const val REF_REWARDED_VIDEO = "1705776998"
    const val REF_FULL_AD = "popsreen"
    const val REF_MM_YUANWEI = "mm_yuanwei"
    const val REF_YUYUETUI_NEWS = "yuyuetui_2"
    const val REF_YUYUETUI_BIZ = "yuyuetui_3"
    const val APPLY_SPECIAL = 9
    const val APPLY_DAILY = 8

    fun isSsv(mission: ScoreMission): Boolean =
        mission.refId == REF_REWARDED_VIDEO

    /** 无需广告凭证、官方 score-send 可直接入账的任务（全屏广告 popsreen，实测有效）。 */
    fun isDirectClaim(mission: ScoreMission): Boolean =
        mission.refId == REF_FULL_AD && mission.score > 0

    /** 官方通过 WebActivity + H5 JS 桥完成、无需官方广告 SDK 的网页任务。 */
    fun isWebTask(mission: ScoreMission): Boolean =
        mission.refId == REF_YUYUETUI_NEWS || mission.refId == REF_YUYUETUI_BIZ

    fun officialMethod(mission: ScoreMission): String = when (mission.refId) {
        REF_REWARDED_VIDEO -> "观看官方激励视频广告（SSV）"
        REF_FULL_AD -> "官方积分接口直接领取（无需观看广告）"
        REF_MM_YUANWEI -> "打开官方「玩赚广告」任务页"
        REF_YUYUETUI_NEWS -> "打开官方 H5「看资讯」任务页"
        REF_YUYUETUI_BIZ -> "打开官方 H5「逛一逛」任务页（支付宝小程序）"
        else -> if (mission.url.isNotBlank()) "打开官方任务页面" else "通过官方任务渠道完成"
    }

    fun officialDetail(mission: ScoreMission): String = when (mission.refId) {
        REF_REWARDED_VIDEO ->
            "官方 App 调用激励视频广告 SDK，用户完整观看并收到服务端奖励回调（SSV）后，才提交积分。"
        REF_FULL_AD ->
            "官方 App 展示全屏广告后提交积分；Oasis 直接调用同一官方 score-send 接口，不展示广告，服务端固定发放 +10 积分，每日 3 次。"
        REF_MM_YUANWEI ->
            "官方 App 通过玩赚广告专用任务页打开并完成广告任务，由官方渠道回传结果后发分。"
        REF_YUYUETUI_NEWS, REF_YUYUETUI_BIZ ->
            "官方 App 在 WebView 中打开任务 H5，并附带用户、设备标识与渠道参数；完成后由官方链路发分。"
        else ->
            if (mission.url.isNotBlank()) "官方 App 打开任务页面：${mission.url}" else "该任务需要官方 App 的任务渠道支持。"
    }

    fun availability(mission: ScoreMission, progress: Int, total: Int): OasisMissionAvailability {
        if (isSsv(mission)) {
            val method = officialMethod(mission)
            return OasisMissionAvailability(
                action = OasisMissionAction.UnavailableSsv,
                officialMethod = method,
                reason = "该任务依赖官方广告 SDK / SSV 验证，当前版本未集成，暂不可用。",
            )
        }
        val method = officialMethod(mission)
        if (total > 0 && progress >= total) {
            return OasisMissionAvailability(
                action = OasisMissionAction.QuotaReached,
                officialMethod = method,
                reason = "今日次数已用完，明天再来。",
            )
        }
        if (isDirectClaim(mission)) {
            return OasisMissionAvailability(
                action = OasisMissionAction.DirectClaim,
                officialMethod = method,
                reason = "无需观看广告，点击即可领取；服务端固定发放 +${mission.score} 积分，每日 3 次，与签到共享 30 秒提交间隔。",
                supported = true,
            )
        }
        if (isWebTask(mission) && mission.url.isNotBlank()) {
            return OasisMissionAvailability(
                action = OasisMissionAction.OpenWeb,
                officialMethod = method,
                reason = "在应用内打开官方任务页，按页面提示完成后积分由官方页面发放。",
                supported = true,
            )
        }
        return OasisMissionAvailability(
            action = OasisMissionAction.OfficialAppOnly,
            officialMethod = method,
            reason = "该任务需要${officialMethod(mission)}的官方环境，当前版本不提供直接提交，请前往官方 App 完成。",
        )
    }
}
