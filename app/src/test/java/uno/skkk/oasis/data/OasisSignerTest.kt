package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Test

class OasisSignerTest {
    @Test
    fun loginSignatureMatchesFlutterProtocol() {
        assertEquals(
            "edf55c9195ba695fa093d8f41c31ab55",
            OasisSigner.loginSign(phone = "13800138000", smsCode = "123456", nowMs = 1798600000123L),
        )
    }

    @Test
    fun scoreSignatureMatchesFlutterProtocol() {
        assertEquals(
            "44f5a1f056006248521bfd6539fd90df",
            OasisSigner.scoreSign(
                adId = "b=2&a=1&a=0",
                token = "0123456789abcdef0123456789abcdef",
                uid = "0000000000000001",
                nowMs = 1798600000123L,
            ),
        )
    }

    @Test
    fun keyedBlake3MatchesMultiChunkTree() {
        val key = "0123456789abcdef0123456789abcdef".toByteArray()
        val input = CharArray(3000) { ('a' + (it % 26)) }.concatToString().toByteArray()
        val input2 = CharArray(2500) { ('A' + (it % 26)) }.concatToString().toByteArray()
        assertEquals(
            "32c2642068c9aecfc3f5553a99cd7f7036fe069ceb8dc4938a57abb4d831acb0",
            Blake3Keyed.keyedHashHex(key, input),
        )
        assertEquals(
            "bdb23cb81033ec973386b9ba165b4534c6e7b147cb336ffb8900fa30ebf76939",
            Blake3Keyed.keyedHashHex(key, input2),
        )
    }
}
