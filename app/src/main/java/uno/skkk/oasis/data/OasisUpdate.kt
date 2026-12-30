package uno.skkk.oasis.data

import android.os.Build
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import uno.skkk.oasis.BuildConfig
import java.util.concurrent.TimeUnit

data class OasisUpdateInfo(
    val tagName: String,
    val title: String = "",
    val notes: String = "",
    val htmlUrl: String = "",
    val downloadUrl: String = "",
    val publishedAt: String = "",
)

enum class OasisUpdateChannel(val storageValue: String, val label: String) {
    STABLE("stable", "稳定版"),
    PRE("pre", "Pre");

    companion object {
        fun fromStorage(value: String?): OasisUpdateChannel =
            when (value) {
                "pre", "alpha" -> PRE
                else -> STABLE
            }
    }
}

object OasisUpdateChecker {
    const val REPO_PATH = "Kou-JunHao/Oasis-App"
    const val API_URL = "https://api.github.com/repos/$REPO_PATH/releases/latest"
    const val RELEASES_URL = "https://github.com/$REPO_PATH/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun JsonElement?.asObj(): JsonObject? = this?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonElement?.asStr(): String =
        this?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asString }.getOrNull() }.orEmpty()

    private fun JsonElement?.asArr(): JsonArray? = this?.takeIf { it.isJsonArray }?.asJsonArray

    fun parseVersion(value: String): List<Int> {
        val cleaned = value.trim().removePrefix("v").removePrefix("V")
        val core = cleaned.takeWhile { it.isDigit() || it == '.' }.trim('.')
        if (core.isEmpty()) return emptyList()
        return core.split('.').mapNotNull { it.toIntOrNull() }
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val a = parseVersion(latest)
        val b = parseVersion(current)
        val size = maxOf(a.size, b.size)
        for (index in 0 until size) {
            val x = a.getOrElse(index) { 0 }
            val y = b.getOrElse(index) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    fun chooseApkAsset(assets: List<Pair<String, String>>, abis: List<String>): String? {
        val apks = assets.filter { it.first.endsWith(".apk", ignoreCase = true) }
        if (apks.isEmpty()) return null
        for (abi in abis) {
            apks.firstOrNull { it.first.contains(abi, ignoreCase = true) }?.let { return it.second }
        }
        apks.firstOrNull {
            val lower = it.first.lowercase()
            lower.contains("universal") || (!lower.contains("arm") && !lower.contains("x86"))
        }?.let { return it.second }
        return apks.first().second
    }

    fun apiUrlFor(
        mirror: OasisGitHubMirror,
        channel: OasisUpdateChannel = OasisUpdateChannel.STABLE,
    ): String {
        val suffix = when (channel) {
            OasisUpdateChannel.STABLE -> "releases/latest"
            OasisUpdateChannel.PRE -> "releases?per_page=30"
        }
        return "${mirror.apiBase.trimEnd('/')}/repos/$REPO_PATH/$suffix"
    }

    /** 非官方镜像下载 APK 时把 github.com 资产地址改写为镜像的 rawBase。 */
    fun rewriteAssetUrlForMirror(url: String, mirror: OasisGitHubMirror): String {
        val normalized = url.trim()
        val rawBase = mirror.rawBase.trimEnd('/')
        if (normalized.isEmpty() || rawBase == OasisGitHubMirror.OFFICIAL_RAW) return normalized
        val githubPrefix = "${OasisGitHubMirror.OFFICIAL_RAW}/"
        return if (normalized.startsWith(githubPrefix)) {
            "$rawBase/${normalized.removePrefix(githubPrefix)}"
        } else {
            normalized
        }
    }

    fun releasePageUrlForMirror(
        mirror: OasisGitHubMirror,
        fallbackHtmlUrl: String,
        tagName: String = "",
    ): String {
        val rawBase = mirror.rawBase.trimEnd('/')
        return if (rawBase == OasisGitHubMirror.OFFICIAL_RAW) {
            fallbackHtmlUrl.trim().ifBlank { RELEASES_URL }
        } else if (tagName.isNotBlank()) {
            "$rawBase/$REPO_PATH/releases/tag/$tagName"
        } else {
            "$rawBase/$REPO_PATH/releases/latest"
        }
    }

    private fun JsonElement?.asBool(): Boolean =
        this?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asBoolean }.getOrNull() } ?: false

    /** 从单个 release 或 release 列表里选出当前通道可用的最新版本。 */
    fun selectRelease(
        root: JsonElement,
        channel: OasisUpdateChannel,
    ): JsonObject? {
        val candidates = if (root.isJsonArray) {
            root.asJsonArray.mapNotNull { it.asObj() }
        } else {
            listOfNotNull(root.asObj())
        }
        val eligible = candidates.filter { release ->
            if (release.get("draft").asBool()) return@filter false
            when (channel) {
                OasisUpdateChannel.STABLE -> !release.get("prerelease").asBool()
                OasisUpdateChannel.PRE -> true
            }
        }
        var best: JsonObject? = null
        for (release in eligible) {
            if (best == null) {
                best = release
            } else if (isNewerVersion(release.get("tag_name").asStr(), best.get("tag_name").asStr())) {
                best = release
            }
        }
        return best
    }

    fun check(
        currentVersion: String = BuildConfig.VERSION_NAME,
        abis: List<String> = Build.SUPPORTED_ABIS.toList(),
        selectedMirror: OasisGitHubMirror = OasisMirrorStore.presets.first(),
        allMirrors: List<OasisGitHubMirror> = OasisMirrorStore.presets,
        channel: OasisUpdateChannel = OasisUpdateChannel.STABLE,
    ): OasisUpdateInfo? {
        val candidates = (listOf(selectedMirror) + allMirrors + OasisMirrorStore.presets)
            .filter { it.apiBase.isNotBlank() }
            .distinctBy { it.apiBase.trimEnd('/') }
        var lastError: Throwable? = null
        for (mirror in candidates) {
            try {
                return checkWithMirror(currentVersion, abis, mirror, channel)
            } catch (error: Throwable) {
                lastError = error
            }
        }
        throw OasisApiException("更新检查失败：${lastError?.message ?: "网络错误"}")
    }

    private fun checkWithMirror(
        currentVersion: String,
        abis: List<String>,
        mirror: OasisGitHubMirror,
        channel: OasisUpdateChannel,
    ): OasisUpdateInfo? {
        val request = Request.Builder()
            .url(apiUrlFor(mirror, channel))
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Oasis-Android")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw OasisApiException("${mirror.name} HTTP ${response.code}")
            val text = response.body?.string().orEmpty()
            val parsed = try {
                JsonParser.parseString(text)
            } catch (_: Throwable) {
                throw OasisApiException("更新信息格式异常")
            }
            val root = selectRelease(parsed, channel) ?: return null
            val tag = root.get("tag_name").asStr().trim()
            if (tag.isBlank()) throw OasisApiException("发布信息缺少版本号")
            if (!isNewerVersion(tag, currentVersion)) return null

            val assets = root.get("assets").asArr()?.mapNotNull { element ->
                val obj = element.asObj() ?: return@mapNotNull null
                val name = obj.get("name").asStr().trim()
                val url = rewriteAssetUrlForMirror(
                    obj.get("browser_download_url").asStr().trim(),
                    mirror,
                )
                if (name.isNotBlank() && url.isNotBlank()) name to url else null
            }.orEmpty()

            val htmlUrl = releasePageUrlForMirror(
                mirror = mirror,
                fallbackHtmlUrl = root.get("html_url").asStr().trim(),
                tagName = tag,
            )
            return OasisUpdateInfo(
                tagName = tag,
                title = root.get("name").asStr().trim(),
                notes = root.get("body").asStr(),
                htmlUrl = htmlUrl,
                downloadUrl = chooseApkAsset(assets, abis).orEmpty(),
                publishedAt = root.get("published_at").asStr().trim(),
            )
        }
    }
}
