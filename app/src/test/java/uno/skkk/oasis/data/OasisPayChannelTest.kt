package uno.skkk.oasis.data

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisPayChannelTest {
    @Test
    fun parsesOfficialBillPayChannelsResponse() {
        val root = JsonParser.parseString(
            """
            {
              "code": 0,
              "data": {
                "channels": [
                  {"type": 91, "name": "商家钱包", "desc": "余额", "activity": "", "imgUrl": "wallet.png"},
                  {"type": 21, "name": "支付宝", "desc": "", "activity": "满减", "imgUrl": "alipay.jpg"},
                  {"name": "无效渠道"}
                ]
              }
            }
            """.trimIndent(),
        ).asJsonObject
        val channels = parsePayChannels(root)
        assertEquals(listOf(91, 21), channels.map { it.type })
        assertEquals("商家钱包", channels[0].name)
        assertEquals("支付宝", channels[1].name)
        assertEquals("满减", channels[1].activity)
        assertEquals("alipay.jpg", channels[1].imageUrl)
    }

    @Test
    fun missingChannelsReturnsEmptyList() {
        val root = JsonParser.parseString("""{"code":0,"data":{}}""").asJsonObject
        assertTrue(parsePayChannels(root).isEmpty())
        assertTrue(parsePayChannels(null).isEmpty())
    }
}
