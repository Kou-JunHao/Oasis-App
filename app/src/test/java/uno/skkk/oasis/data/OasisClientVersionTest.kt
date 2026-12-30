package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisClientVersionTest {
    @Test
    fun acceptsTwoOrThreePartNumericVersions() {
        assertTrue(OasisClientVersion.isValidVersion("3.1.11"))
        assertTrue(OasisClientVersion.isValidVersion("4.0"))
        assertTrue(OasisClientVersion.isValidVersion(" 3.1.9 "))
        assertEquals(OasisClientVersion.BASELINE, OasisClientVersion.current())
    }

    @Test
    fun rejectsMalformedVersions() {
        assertFalse(OasisClientVersion.isValidVersion(""))
        assertFalse(OasisClientVersion.isValidVersion("3"))
        assertFalse(OasisClientVersion.isValidVersion("v3.1.11"))
        assertFalse(OasisClientVersion.isValidVersion("3.1.11.1"))
        assertFalse(OasisClientVersion.isValidVersion("3.1.x"))
        assertFalse(OasisClientVersion.isValidVersion("3.1.11 extra"))
        assertFalse(OasisClientVersion.isValidVersion("1".repeat(30) + ".0"))
    }

    @Test
    fun parsesVersionFromXiaomiStoreHtml() {
        val html = """
            <div>版本号</div>
            <div class="details">3.1.12</div>
        """.trimIndent()
        assertEquals("3.1.12", OasisClientVersion.parseVersionFromHtml(html))
        assertEquals(
            "3.1.11",
            OasisClientVersion.parseVersionFromHtml("版本号</div><div class=\"x\">3.1.11</div>"),
        )
        assertEquals(null, OasisClientVersion.parseVersionFromHtml("<html>not found</html>"))
        assertEquals(null, OasisClientVersion.parseVersionFromHtml("版本号</div><div>x</div>"))
        assertEquals(null, OasisClientVersion.parseVersionFromHtml("版本号</div><div>3.1.11.1.2</div>"))
    }
}
