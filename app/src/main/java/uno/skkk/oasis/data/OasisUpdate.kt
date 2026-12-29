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

object OasisUpdateChecker {
    const val API_URL = "https://api.github.com/repos/Kou-JunHao/Oasis-App/releases/latest"
    const val RELEASES_URL = "https://github.com/Kou-JunHao/Oasis-App/releases/latest"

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

    fun check(
        currentVersion: String = BuildConfig.VERSION_NAME,
        abis: List<String> = Build.SUPPORTED_ABIS.toList(),
    ): OasisUpdateInfo? {
        val request = Request.Builder()
            .url(API_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Oasis-Android")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw OasisApiException("GitHub HTTP ${response.code}")
            val text = response.body?.string().orEmpty()
            val root = try {
                JsonParser.parseString(text).asJsonObject
            } catch (_: Throwable) {
                throw OasisApiException("更新信息格式异常")
            }
            val tag = root.get("tag_name").asStr().trim()
            if (tag.isBlank()) throw OasisApiException("发布信息缺少版本号")
            if (!isNewerVersion(tag, currentVersion)) return null

            val assets = root.get("assets").asArr()?.mapNotNull { element ->
                val obj = element.asObj() ?: return@mapNotNull null
                val name = obj.get("name").asStr().trim()
                val url = obj.get("browser_download_url").asStr().trim()
                if (name.isNotBlank() && url.isNotBlank()) name to url else null
            }.orEmpty()

            return OasisUpdateInfo(
                tagName = tag,
                title = root.get("name").asStr().trim(),
                notes = root.get("body").asStr(),
                htmlUrl = root.get("html_url").asStr().trim().ifBlank { RELEASES_URL },
                downloadUrl = chooseApkAsset(assets, abis).orEmpty(),
                publishedAt = root.get("published_at").asStr().trim(),
            )
        }
    }
}
