package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisWebTaskTest {
    private val news = ScoreMission(
        refId = "yuyuetui_2",
        name = "看资讯,领积分",
        score = 0,
        limit = 1,
        url = "yyz.nwiztech.com/#/redirect?detail=news&cuid=\${user_id}&imei=\${imei}&oaid=\${oaid}&cextra=\${refId}&cid=\${cid}",
    )
    private val video = ScoreMission(
        refId = "1705776998",
        name = "观看视频，领取积分",
        score = 30,
        limit = 5,
    )

    @Test
    fun buildsUrlWithOfficialPlaceholders() {
        val url = OasisWebTask.buildUrl(news, userId = "uid-1", oaid = "oaid-2")
        assertTrue(url!!.startsWith("https://yyz.nwiztech.com/#/redirect?"))
        assertTrue(url.contains("cuid=uid-1"))
        assertTrue(url.contains("imei=oaid-2"))
        assertTrue(url.contains("oaid=oaid-2"))
        assertTrue(url.contains("cextra=yuyuetui_2"))
        assertTrue(url.contains("cid=100011"))
        assertTrue(!url.contains("\${"))
        assertNull(OasisWebTask.buildUrl(video, "uid-1", "oaid-2"))
    }
}
