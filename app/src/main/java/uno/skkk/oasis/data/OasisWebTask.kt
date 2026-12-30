package uno.skkk.oasis.data

/** 官方 H5 任务 URL 组装（与官方 BaseTaskFragment.M/R 的占位符替换规则一致）。 */
object OasisWebTask {
    const val CHANNEL_ID = "100011"

    fun buildUrl(
        mission: ScoreMission,
        userId: String,
        oaid: String,
        channelId: String = CHANNEL_ID,
    ): String? {
        if (!OasisMissionPolicy.isWebTask(mission)) return null
        val raw = mission.url.trim()
        if (raw.isEmpty()) return null
        val base = if (raw.startsWith("http://") || raw.startsWith("https://")) {
            raw
        } else {
            "https://$raw"
        }
        return base
            .replace("\${user_id}", userId.trim())
            .replace("\${imei}", oaid.trim())
            .replace("\${oaid}", oaid.trim())
            .replace("\${refId}", mission.refId)
            .replace("\${cid}", channelId)
    }
}
