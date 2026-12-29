package uno.skkk.oasis.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrParserTest {
    @Test
    fun parsesPlainIdAndUrls() {
        assertEquals("abc123def456", extractDeviceIdFromQr("ABC123DEF456"))
        assertEquals(
            "abc123def456",
            extractDeviceIdFromQr("https://example.com/device?did=abc123DEF456&x=1"),
        )
        assertEquals(
            "abc123def456",
            extractDeviceIdFromQr("https://example.com/device/abc123DEF456"),
        )
        assertEquals("abc123def456", extractDeviceIdFromQr("id:abc123DEF456"))
    }

    @Test
    fun rejectsInvalidIds() {
        assertNull(extractDeviceIdFromQr(""))
        assertNull(extractDeviceIdFromQr("too-short"))
        assertNull(extractDeviceIdFromQr("https://example.com/file.html"))
    }
}
