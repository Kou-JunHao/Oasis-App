package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisUpdateCheckerTest {
    @Test
    fun comparesSemanticVersionsNumerically() {
        assertTrue(OasisUpdateChecker.isNewerVersion("v2.1.10", "2.1.2"))
        assertFalse(OasisUpdateChecker.isNewerVersion("v2.1.2", "3.0.0-compose"))
        assertFalse(OasisUpdateChecker.isNewerVersion("v3.0.0", "3.0.0-compose"))
        assertTrue(OasisUpdateChecker.isNewerVersion("v3.1.0", "3.0.0-compose"))
        assertFalse(OasisUpdateChecker.isNewerVersion("v3.0.0", "3.0.0"))
    }

    @Test
    fun picksApkMatchingDeviceAbi() {
        val assets = listOf(
            "app-armeabi-v7a-release.apk" to "https://example.com/arm.apk",
            "app-arm64-v8a-release.apk" to "https://example.com/arm64.apk",
            "app-x86_64-release.apk" to "https://example.com/x86_64.apk",
            "notes.txt" to "https://example.com/notes.txt",
        )
        assertEquals(
            "https://example.com/arm64.apk",
            OasisUpdateChecker.chooseApkAsset(assets, listOf("arm64-v8a", "armeabi-v7a")),
        )
        assertEquals(
            "https://example.com/x86_64.apk",
            OasisUpdateChecker.chooseApkAsset(assets, listOf("x86_64")),
        )
        assertEquals(
            "https://example.com/arm.apk",
            OasisUpdateChecker.chooseApkAsset(
                listOf("app-armeabi-v7a-release.apk" to "https://example.com/arm.apk"),
                listOf("x86_64"),
            ),
        )
    }
}
