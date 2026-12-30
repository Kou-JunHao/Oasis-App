package uno.skkk.oasis.data

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisUpdateCheckerTest {
    @Test
    fun comparesSemanticVersionsNumerically() {
        assertTrue(OasisUpdateChecker.isNewerVersion("v2.1.10", "2.1.2"))
        assertFalse(OasisUpdateChecker.isNewerVersion("v2.1.2", "3.0.0"))
        assertFalse(OasisUpdateChecker.isNewerVersion("v3.0.0", "3.0.0"))
        assertTrue(OasisUpdateChecker.isNewerVersion("v3.1.0", "3.0.0"))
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

    @Test
    fun mirrorBuildsApiAndRewritesAssetUrls() {
        val official = OasisMirrorStore.presets.first()
        assertEquals(
            "https://api.github.com/repos/Kou-JunHao/Oasis-App/releases/latest",
            OasisUpdateChecker.apiUrlFor(official),
        )
        assertEquals(
            "https://api.github.com/repos/Kou-JunHao/Oasis-App/releases?per_page=30",
            OasisUpdateChecker.apiUrlFor(official, OasisUpdateChannel.PRE),
        )
        val mirror = OasisMirrorStore.presets[1]
        assertEquals(
            "https://gh-proxy.org/https://api.github.com/repos/Kou-JunHao/Oasis-App/releases?per_page=30",
            OasisUpdateChecker.apiUrlFor(mirror, OasisUpdateChannel.PRE),
        )
        val asset = "https://github.com/Kou-JunHao/Oasis-App/releases/download/v2.1.2/app-x86_64-release.apk"
        assertEquals(asset, OasisUpdateChecker.rewriteAssetUrlForMirror(asset, official))

        assertEquals(
            "https://gh-proxy.org/https://api.github.com/repos/Kou-JunHao/Oasis-App/releases/latest",
            OasisUpdateChecker.apiUrlFor(mirror),
        )
        assertEquals(
            "https://gh-proxy.org/https://github.com/Kou-JunHao/Oasis-App/releases/download/v2.1.2/app-x86_64-release.apk",
            OasisUpdateChecker.rewriteAssetUrlForMirror(
                "https://github.com/Kou-JunHao/Oasis-App/releases/download/v2.1.2/app-x86_64-release.apk",
                mirror,
            ),
        )
        assertEquals(
            "https://gh-proxy.org/https://github.com/Kou-JunHao/Oasis-App/releases/latest",
            OasisUpdateChecker.releasePageUrlForMirror(
                mirror,
                "https://github.com/Kou-JunHao/Oasis-App/releases/tag/v2.1.2",
            ),
        )
        assertEquals(
            "https://gh-proxy.org/https://github.com/Kou-JunHao/Oasis-App/releases/tag/v3.0.0",
            OasisUpdateChecker.releasePageUrlForMirror(
                mirror,
                "https://github.com/Kou-JunHao/Oasis-App/releases/tag/v3.0.0",
                tagName = "v3.0.0",
            ),
        )
        assertEquals(
            "https://example.com/asset.apk",
            OasisUpdateChecker.rewriteAssetUrlForMirror("https://example.com/asset.apk", mirror),
        )
        assertEquals(
            "https://github.com/Kou-JunHao/Oasis-App/releases/tag/v2.1.2",
            OasisUpdateChecker.releasePageUrlForMirror(
                official,
                "https://github.com/Kou-JunHao/Oasis-App/releases/tag/v2.1.2",
            ),
        )
    }

    @Test
    fun customMirrorEncodingRoundTripsAndRejectsInvalidData() {
        val mirror = OasisGitHubMirror(
            name = "我的镜像",
            apiBase = "https://mirror.example.com/https://api.github.com/",
            rawBase = "https://mirror.example.com/https://github.com/",
            description = "自建加速",
        )
        val encoded = OasisMirrorStore.encodeCustom(mirror)
        val decoded = OasisMirrorStore.decodeCustom(encoded)
        assertEquals("我的镜像", decoded?.name)
        assertEquals("https://mirror.example.com/https://api.github.com", decoded?.apiBase)
        assertEquals("https://mirror.example.com/https://github.com", decoded?.rawBase)
        assertEquals("自建加速", decoded?.description)

        assertEquals(null, OasisMirrorStore.decodeCustom("bad"))
        assertEquals(null, OasisMirrorStore.decodeCustom("name|||ftp://bad|||https://github.com"))
        assertTrue(OasisMirrorStore.isValidMirrorUrl("https://gh-proxy.org/https://api.github.com"))
        assertFalse(OasisMirrorStore.isValidMirrorUrl("ftp://example.com"))
        assertEquals(
            listOf("a|||b|||c", "d|||e|||f"),
            OasisMirrorStore.parseStoredCustom("[\"a|||b|||c\",\"d|||e|||f\"]"),
        )
    }

    @Test
    fun selectedMirrorIndexAdjustsAfterRemoval() {
        assertEquals(0, OasisMirrorStore.adjustIndexAfterRemoval(2, 2, 3))
        assertEquals(2, OasisMirrorStore.adjustIndexAfterRemoval(3, 1, 3))
        assertEquals(1, OasisMirrorStore.adjustIndexAfterRemoval(1, 3, 3))
        assertEquals(0, OasisMirrorStore.adjustIndexAfterRemoval(5, 1, 0))
    }

    @Test
    fun alphaChannelSelectsNewestPrereleaseWhileStableSkipsIt() {
        val releases = JsonParser.parseString(
            """
            [
              {"tag_name": "v3.0.0", "draft": false, "prerelease": true},
              {"tag_name": "v2.1.2", "draft": false, "prerelease": false},
              {"tag_name": "v2.1.3", "draft": true, "prerelease": false}
            ]
            """.trimIndent(),
        )
        val pre = OasisUpdateChecker.selectRelease(releases, OasisUpdateChannel.PRE)
        assertEquals("v3.0.0", pre?.get("tag_name")?.asString)
        val stable = OasisUpdateChecker.selectRelease(releases, OasisUpdateChannel.STABLE)
        assertEquals("v2.1.2", stable?.get("tag_name")?.asString)
    }

    @Test
    fun stableChannelReturnsNoReleaseWhenOnlyPrereleaseExists() {
        val releases = JsonParser.parseString(
            """[{"tag_name":"v3.0.0","draft":false,"prerelease":true}]""",
        )
        assertNull(OasisUpdateChecker.selectRelease(releases, OasisUpdateChannel.STABLE))
        val single = JsonParser.parseString(
            """{"tag_name":"v3.0.0","draft":false,"prerelease":true}""",
        )
        assertNull(OasisUpdateChecker.selectRelease(single, OasisUpdateChannel.STABLE))
        assertEquals(
            "v3.0.0",
            OasisUpdateChecker.selectRelease(single, OasisUpdateChannel.PRE)?.get("tag_name")?.asString,
        )
    }

    @Test
    fun preChannelPicksHighestVersionRegardlessOfReleaseOrder() {
        val releases = JsonParser.parseString(
            """
            [
              {"tag_name": "v2.9.9", "draft": false, "prerelease": true},
              {"tag_name": "v3.0.0", "draft": false, "prerelease": true},
              {"tag_name": "v2.1.2", "draft": false, "prerelease": false}
            ]
            """.trimIndent(),
        )
        assertEquals(
            "v3.0.0",
            OasisUpdateChecker.selectRelease(releases, OasisUpdateChannel.PRE)?.get("tag_name")?.asString,
        )
        assertEquals(
            "v2.1.2",
            OasisUpdateChecker.selectRelease(releases, OasisUpdateChannel.STABLE)?.get("tag_name")?.asString,
        )
    }

    @Test
    fun updateChannelStorageFallsBackToStable() {
        assertEquals(OasisUpdateChannel.STABLE, OasisUpdateChannel.fromStorage(null))
        assertEquals(OasisUpdateChannel.STABLE, OasisUpdateChannel.fromStorage("unknown"))
        assertEquals(OasisUpdateChannel.PRE, OasisUpdateChannel.fromStorage("pre"))
        assertEquals(OasisUpdateChannel.PRE, OasisUpdateChannel.fromStorage("alpha"))
        assertEquals(OasisUpdateChannel.STABLE, OasisUpdateChannel.fromStorage("stable"))
        assertEquals(
            listOf("稳定版", "Pre"),
            OasisUpdateChannel.entries.map { it.label },
        )
    }
}
