package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisMissionPolicyTest {
    private val video = ScoreMission(
        refId = "1705776998",
        name = "观看视频，领取积分",
        score = 30,
        limit = 5,
        desc = "每完成一个任务,得30积分",
        apply = listOf(8),
    )
    private val fullAd = ScoreMission(
        refId = "popsreen",
        name = "观看广告，获取积分",
        score = 10,
        limit = 3,
        apply = listOf(8),
    )
    private val news = ScoreMission(
        refId = "yuyuetui_2",
        name = "看资讯,领积分",
        score = 0,
        limit = 1,
        url = "yyz.nwiztech.com/#/redirect?detail=news",
        apply = listOf(8),
    )
    private val special = ScoreMission(
        refId = "mm_yuanwei",
        name = "玩赚广告，赚取积分",
        score = 0,
        limit = 1,
        url = "appdown.yuanweiep.com/h5page/#/app",
        apply = listOf(9),
    )

    @Test
    fun progressMatchesOfficialLimitRules() {
        val score = OasisScore(
            missions = listOf(special, news, video, fullAd),
            limits = mapOf(
                "1705776998" to 1,
                "popsreen" to -1,
            ),
        )
        assertEquals(1, score.missionProgress(video))
        assertEquals(5, score.missionTotal(video))
        assertEquals("1/5", score.missionProgressText(video))

        // 服务端返回 -1 时回退到任务自身 limit
        assertEquals(3, score.missionProgress(fullAd))
        assertEquals("3/3", score.missionProgressText(fullAd))

        // limits 中没有 refId 时官方 o0.b 返回 0
        assertEquals(0, score.missionProgress(news))
        assertEquals("0/1", score.missionProgressText(news))
        assertEquals(0, score.missionProgress(special))
    }

    @Test
    fun remainingCountsUnusedQuotaInsteadOfCompletedCount() {
        val fresh = OasisScore(
            missions = listOf(fullAd),
            limits = mapOf("popsreen" to 0),
        )
        assertEquals(0, fresh.missionProgress(fullAd))
        assertEquals(3, fresh.remaining(fullAd))

        val partial = OasisScore(
            missions = listOf(fullAd),
            limits = mapOf("popsreen" to 1),
        )
        assertEquals(2, partial.remaining(fullAd))

        val exhausted = OasisScore(
            missions = listOf(fullAd),
            limits = mapOf("popsreen" to -1),
        )
        assertEquals(0, exhausted.remaining(fullAd))
    }

    @Test
    fun ssvTasksAreAlwaysShownUnavailable() {
        val videoState = OasisMissionPolicy.availability(video, progress = 0, total = 5)
        assertEquals(OasisMissionAction.UnavailableSsv, videoState.action)
        assertEquals("暂不可用", videoState.action.label)
        assertFalse(videoState.supported)
        assertTrue(videoState.reason.contains("SSV"))

        assertTrue(OasisMissionPolicy.isSsv(video))
        assertFalse(OasisMissionPolicy.isSsv(fullAd))
        assertFalse(OasisMissionPolicy.isSsv(news))

        val directState = OasisMissionPolicy.availability(fullAd, progress = 0, total = 3)
        assertEquals(OasisMissionAction.DirectClaim, directState.action)
        assertEquals("直接领取", directState.action.label)
        assertTrue(directState.supported)
        assertTrue(directState.reason.contains("10"))
        assertTrue(OasisMissionPolicy.isDirectClaim(fullAd))

        val exhausted = OasisMissionPolicy.availability(fullAd, progress = 3, total = 3)
        assertEquals(OasisMissionAction.QuotaReached, exhausted.action)
        assertFalse(exhausted.supported)
    }

    @Test
    fun webTasksOpenOfficialPageAndNeverSubmitDirectly() {
        val openState = OasisMissionPolicy.availability(news, progress = 0, total = 1)
        assertEquals(OasisMissionAction.OpenWeb, openState.action)
        assertEquals("去完成", openState.action.label)
        assertTrue(openState.supported)
        assertTrue(OasisMissionPolicy.isWebTask(news))
        assertFalse(OasisMissionPolicy.isWebTask(special))

        val exhausted = OasisMissionPolicy.availability(news, progress = 1, total = 1)
        assertEquals(OasisMissionAction.QuotaReached, exhausted.action)
        assertEquals("明天再来", exhausted.action.label)
        assertFalse(exhausted.supported)

        val officialOnly = OasisMissionPolicy.availability(special, progress = 0, total = 1)
        assertEquals(OasisMissionAction.OfficialAppOnly, officialOnly.action)
        assertFalse(officialOnly.supported)
    }
}
