package uno.skkk.oasis.data

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisPaymentSetupTest {
    @Test
    fun parsesOfficialCollectionInfoFromCas() {
        val root = JsonParser.parseString(
            """
            {
              "data": {
                "id": "uid",
                "name": "Demo User",
                "pn": "13800000000",
                "img": "https://example.com/avatar.jpg",
                "cas": {"oid": "2088", "pkPn": "138****0000", "status": 0, "type": 3}
              }
            }
            """.trimIndent(),
        ).asJsonObject
        val info = parseCollectionInfo(root.getAsJsonObject("data")?.getAsJsonObject("cas"))
        assertNotNull(info)
        info!!
        assertEquals(3, info.type)
        assertEquals("支付宝", info.paymentMethodLabel())
        assertTrue(info.isAlipay)
        assertEquals("138****0000", info.accountLabel())
    }

    @Test
    fun parsesAgreementChannelsSortedBySeq() {
        val root = JsonParser.parseString(
            """
            {
              "code": 0,
              "data": {
                "channels": [
                  {"type": 40, "name": "云闪付", "desc": "云闪付免密", "seq": 20},
                  {"type": 20, "name": "支付宝", "desc": "支付宝免密", "seq": 10},
                  {"type": 10, "name": "微信", "seq": 30}
                ]
              }
            }
            """.trimIndent(),
        ).asJsonObject
        val channels = parseAgreementChannels(root)
        assertEquals(listOf(20, 40, 10), channels.map { it.type })
        assertEquals("支付宝", channels[0].name)
        assertEquals("支付宝免密", channels[0].description)
        assertEquals("微信", agreementTypeLabel(10))
        assertEquals("支付宝", agreementTypeLabel(20))
        assertEquals("云闪付", agreementTypeLabel(40))
    }

    @Test
    fun parsesAgreementSignData() {
        val root = JsonParser.parseString(
            """
            {
              "code": 0,
              "data": {
                "sign": "https%3A%2F%2Fexample.com%2Fsign",
                "status": 4,
                "type": 20,
                "appId": "app-1",
                "code": "c1",
                "oId": "order-1",
                "lId": "liability-1"
              }
            }
            """.trimIndent(),
        ).asJsonObject
        val sign = parseAgreementSign(root)
        assertEquals("https%3A%2F%2Fexample.com%2Fsign", sign.sign)
        assertEquals(4, sign.status)
        assertEquals(20, sign.type)
        assertEquals("order-1", sign.orderId)
        assertEquals("liability-1", sign.liabilityId)
    }
}
