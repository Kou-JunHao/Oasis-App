package uno.skkk.oasis.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** 伪装版本号来源，对应旧 Oasis ClientVersionService 的 custom / remote / cache / baseline。 */
enum class OasisVersionSource(val label: String) {
    Custom("用户自定义"),
    Remote("已从原厂商店获取最新"),
    Cache("本地缓存"),
    Baseline("内置基线"),
}

data class OasisClientVersionStatus(
    val version: String,
    val source: OasisVersionSource,
    val lastCheckedAt: Long = 0L,
    val error: String? = null,
)

/**
 * 客户端伪装版本号服务（移植自旧 Oasis ClientVersionService）。
 *
 * 优先级：用户自定义 > 动态抓取原厂应用商店最新版本 > 本地缓存 > 内置基线（3.1.11）。
 * 动态抓取失败进入 10 分钟冷却，请求头与设置页始终读取 current()。
 */
object OasisClientVersion {
    const val BASELINE = "3.1.11"
    const val SOURCE_URL = "https://app.mi.com/details?id=com.cloudora.android"

    private const val KEY_CACHE_VERSION = "spoof_client_version"
    private const val KEY_CACHE_AT = "spoof_client_version_at"
    private const val KEY_CUSTOM_VERSION = "spoof_client_version_custom"
    private const val RETRY_COOLDOWN_MS = 10 * 60 * 1000L

    private val VERSION_PATTERN = Regex(
        """版本号\s*</div>\s*<div[^>]*>\s*([0-9]+(?:\.[0-9]+){1,3})""",
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .callTimeout(7, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var customVersion: String? = null

    @Volatile
    private var remoteVersion: String? = null

    @Volatile
    private var cachedVersion: String? = null

    @Volatile
    private var lastCheckedAt: Long = 0L

    @Volatile
    private var nextAttemptAt: Long = 0L

    @Volatile
    private var lastError: String? = null

    private val refreshing = AtomicBoolean(false)

    private val _status = MutableStateFlow(
        OasisClientVersionStatus(BASELINE, OasisVersionSource.Baseline),
    )
    val status: StateFlow<OasisClientVersionStatus> = _status.asStateFlow()

    fun current(): String = customVersion ?: remoteVersion ?: cachedVersion ?: BASELINE

    fun source(): OasisVersionSource = when {
        customVersion != null -> OasisVersionSource.Custom
        remoteVersion != null -> OasisVersionSource.Remote
        cachedVersion != null -> OasisVersionSource.Cache
        else -> OasisVersionSource.Baseline
    }

    fun isValidVersion(version: String): Boolean {
        val value = version.trim()
        if (value.length !in 1..24) return false
        return Regex("^\\d+\\.\\d+(\\.\\d+)?$").matches(value)
    }

    /** 从原厂应用商店详情页 HTML 中解析版本号（旧 Oasis 同款表达式）。 */
    fun parseVersionFromHtml(html: String): String? {
        val match = VERSION_PATTERN.find(html) ?: return null
        val version = match.groupValues.getOrNull(1)?.trim().orEmpty()
        return version.takeIf { isValidVersion(it) }
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE)

    /** 启动时读取本地自定义值、缓存与抓取时间；不发起网络请求。 */
    fun load(context: Context): String {
        val p = prefs(context)
        customVersion = p.getString(KEY_CUSTOM_VERSION, null)?.trim()
            ?.takeIf { isValidVersion(it) }
        cachedVersion = p.getString(KEY_CACHE_VERSION, null)?.trim()
            ?.takeIf { isValidVersion(it) }
        lastCheckedAt = p.getLong(KEY_CACHE_AT, 0L)
        remoteVersion = null
        nextAttemptAt = 0L
        lastError = null
        publish()
        return current()
    }

    private fun publish() {
        _status.value = OasisClientVersionStatus(
            version = current(),
            source = source(),
            lastCheckedAt = lastCheckedAt,
            error = lastError,
        )
    }

    /** 保存用户自定义版本；空字符串清空自定义并回退自动获取，格式非法返回 false。 */
    fun save(context: Context, version: String): Boolean {
        val value = version.trim()
        if (value.isEmpty()) {
            clear(context)
            return true
        }
        if (!isValidVersion(value)) return false
        prefs(context).edit().putString(KEY_CUSTOM_VERSION, value).apply()
        customVersion = value
        publish()
        return true
    }

    /** 清除用户自定义版本，恢复「动态获取 → 缓存 → 基线」链路。 */
    fun clear(context: Context) {
        prefs(context).edit().remove(KEY_CUSTOM_VERSION).apply()
        customVersion = null
        publish()
    }

    /**
     * 动态获取原厂最新版本号：
     * 用户自定义时启动阶段不自动抓取；手动 force 仍会刷新缓存供后续参考。
     * 失败进入 10 分钟冷却并保留当前已知值；成功写入缓存和时间戳。
     */
    suspend fun refresh(context: Context, force: Boolean = false): OasisClientVersionStatus =
        withContext(Dispatchers.IO) {
            val appContext = context.applicationContext
            if (!force && customVersion != null) return@withContext _status.value
            val now = System.currentTimeMillis()
            if (!force && now < nextAttemptAt) return@withContext _status.value
            if (!refreshing.compareAndSet(false, true)) return@withContext _status.value
            try {
                val request = Request.Builder()
                    .url(SOURCE_URL)
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                            "(KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36",
                    )
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw OasisApiException("原厂商店 HTTP ${response.code}")
                    }
                    val html = response.body?.string().orEmpty()
                    val version = parseVersionFromHtml(html)
                        ?: throw OasisApiException("详情页未匹配到版本号")
                    val checkedAt = System.currentTimeMillis()
                    prefs(appContext).edit()
                        .putString(KEY_CACHE_VERSION, version)
                        .putLong(KEY_CACHE_AT, checkedAt)
                        .apply()
                    cachedVersion = version
                    remoteVersion = version
                    lastCheckedAt = checkedAt
                    nextAttemptAt = 0L
                    lastError = null
                    publish()
                }
            } catch (error: Throwable) {
                lastError = error.message ?: "获取版本号失败"
                nextAttemptAt = System.currentTimeMillis() + RETRY_COOLDOWN_MS
                publish()
            } finally {
                refreshing.set(false)
            }
            _status.value
        }
}
