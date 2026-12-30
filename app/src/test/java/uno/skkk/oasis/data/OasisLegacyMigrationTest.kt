package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OasisLegacyMigrationTest {
    @Test
    fun parsesLegacyFlutterLoginJson() {
        val json = """
            {
              "id": "legacy-uid",
              "userId": "legacy-uid",
              "username": "Legacy User",
              "phone": "13800000000",
              "phoneNumber": "13800000000",
              "avatar": "https://example.com/avatar.png",
              "token": "legacy-token"
            }
        """.trimIndent()
        val login = OasisLegacyMigration.parseLegacyLogin("flutter-token", json)
        assertEquals("flutter-token", login?.token)
        assertEquals("legacy-uid", login?.uid)
        assertEquals("13800000000", login?.phone)
        assertEquals("Legacy User", login?.name)
        assertEquals("https://example.com/avatar.png", login?.avatar)
    }

    @Test
    fun fallsBackToTokenInsideUserJson() {
        val login = OasisLegacyMigration.parseLegacyLogin(
            token = null,
            userJson = """{"userId":"u1","username":"User","token":"json-token"}""",
        )
        assertEquals("json-token", login?.token)
        assertEquals("u1", login?.uid)
        assertNull(OasisLegacyMigration.parseLegacyLogin(null, "not-json"))
    }
}
