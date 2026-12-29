package uno.skkk.oasis.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.JsonArray
import com.google.gson.JsonParser

/** GitHub 加速镜像：apiBase 用于 Releases API，rawBase 用于 Release 页面和资产下载。 */
data class OasisGitHubMirror(
    val name: String,
    val apiBase: String,
    val rawBase: String,
    val description: String = "",
) {
    val isOfficial: Boolean
        get() = apiBase.trimEnd('/') == OFFICIAL_API && rawBase.trimEnd('/') == OFFICIAL_RAW

    companion object {
        const val OFFICIAL_API = "https://api.github.com"
        const val OFFICIAL_RAW = "https://github.com"
    }
}

object OasisMirrorStore {
    const val PREFS_NAME = "oasis_prefs"
    const val KEY_SELECTED = "github_mirror_selected"
    const val KEY_CUSTOM = "oasis_github_mirror_custom"
    private const val LEGACY_KEY_CUSTOM = "github_mirror_custom"
    private const val FIELD_SEPARATOR = "|||"

    val presets: List<OasisGitHubMirror> = listOf(
        OasisGitHubMirror(
            name = "GitHub 官方",
            apiBase = OasisGitHubMirror.OFFICIAL_API,
            rawBase = OasisGitHubMirror.OFFICIAL_RAW,
            description = "官方源，稳定可靠",
        ),
        OasisGitHubMirror(
            name = "gh-proxy.org",
            apiBase = "https://gh-proxy.org/https://api.github.com",
            rawBase = "https://gh-proxy.org/https://github.com",
            description = "GitHub 加速镜像（国内备用）",
        ),
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isValidMirrorUrl(url: String): Boolean {
        val text = url.trim()
        return Regex("^https?://[^\\s/]+.*$").matches(text)
    }

    fun normalizeUrl(url: String): String = url.trim().trimEnd('/')

    fun encodeCustom(mirror: OasisGitHubMirror): String =
        listOf(mirror.name, mirror.apiBase, mirror.rawBase, mirror.description)
            .joinToString(FIELD_SEPARATOR) { field ->
                field.replace(FIELD_SEPARATOR, "|").replace("\n", " ").trim()
            }

    fun decodeCustom(raw: String): OasisGitHubMirror? {
        val parts = raw.split(FIELD_SEPARATOR)
        if (parts.size < 3) return null
        val name = parts[0].trim()
        val apiBase = normalizeUrl(parts[1])
        val rawBase = normalizeUrl(parts[2])
        val description = parts.getOrElse(3) { "" }.trim()
        if (name.isEmpty() || name.length > 24) return null
        if (!isValidMirrorUrl(apiBase) || !isValidMirrorUrl(rawBase)) return null
        return OasisGitHubMirror(
            name = name,
            apiBase = apiBase,
            rawBase = rawBase,
            description = description,
        )
    }

    /** 支持原生 JSON 数组、旧 Flutter 字符串列表（JSON 数组）与换行分隔格式。 */
    fun parseStoredCustom(raw: String): List<String> {
        val text = raw.trim()
        if (text.isEmpty()) return emptyList()
        if (text.startsWith("[")) {
            val parsed = runCatching {
                val array = JsonParser.parseString(text).asJsonArray
                array.mapNotNull { element ->
                    if (element.isJsonPrimitive) {
                        element.asString.takeIf { it.isNotBlank() }
                    } else {
                        null
                    }
                }
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return text.split('\n').map { it.trim() }.filter { it.isNotBlank() }
    }

    private fun readCustomRaw(prefs: SharedPreferences): List<String> {
        val raw = prefs.all[KEY_CUSTOM] ?: prefs.all[LEGACY_KEY_CUSTOM] ?: return emptyList()
        return when (raw) {
            is String -> parseStoredCustom(raw)
            is Set<*> -> raw.mapNotNull { it?.toString()?.takeIf { value -> value.isNotBlank() } }
            else -> emptyList()
        }
    }

    private fun saveCustom(prefs: SharedPreferences, mirrors: List<OasisGitHubMirror>) {
        val array = JsonArray()
        mirrors.forEach { array.add(encodeCustom(it)) }
        prefs.edit()
            .putString(KEY_CUSTOM, array.toString())
            .remove(LEGACY_KEY_CUSTOM)
            .apply()
    }

    fun customMirrors(context: Context): List<OasisGitHubMirror> =
        readCustomRaw(prefs(context)).mapNotNull { decodeCustom(it) }

    fun allMirrors(context: Context): List<OasisGitHubMirror> =
        presets + customMirrors(context)

    fun selectedIndex(context: Context): Int {
        val total = allMirrors(context).size
        return prefs(context).getInt(KEY_SELECTED, 0).coerceIn(0, (total - 1).coerceAtLeast(0))
    }

    fun selectedMirror(context: Context): OasisGitHubMirror {
        val all = allMirrors(context)
        return all.getOrElse(selectedIndex(context)) { presets.first() }
    }

    fun setSelectedIndex(context: Context, index: Int): Int {
        val total = allMirrors(context).size
        val clamped = index.coerceIn(0, (total - 1).coerceAtLeast(0))
        prefs(context).edit().putInt(KEY_SELECTED, clamped).apply()
        return clamped
    }

    /** 添加自定义镜像；成功返回 null，失败返回可展示的中文错误。 */
    fun addCustom(context: Context, mirror: OasisGitHubMirror): String? {
        val name = mirror.name.trim()
        val apiBase = normalizeUrl(mirror.apiBase)
        val rawBase = normalizeUrl(mirror.rawBase)
        val description = mirror.description.trim()
        if (name.isEmpty()) return "请输入镜像名称"
        if (name.length > 24) return "镜像名称不能超过 24 个字"
        if (!isValidMirrorUrl(apiBase)) return "API 地址必须以 http:// 或 https:// 开头"
        if (!isValidMirrorUrl(rawBase)) return "原始地址必须以 http:// 或 https:// 开头"
        val existing = allMirrors(context)
        if (existing.any { normalizeUrl(it.apiBase) == apiBase }) {
            return "该 API 地址已存在"
        }
        val updated = customMirrors(context) + OasisGitHubMirror(
            name = name,
            apiBase = apiBase,
            rawBase = rawBase,
            description = description,
        )
        saveCustom(prefs(context), updated)
        return null
    }

    /** 删除自定义镜像并修正当前选中索引；成功返回 true。 */
    fun removeCustom(context: Context, customIndex: Int): Boolean {
        val custom = customMirrors(context).toMutableList()
        if (customIndex !in custom.indices) return false
        val p = prefs(context)
        val oldSelected = p.getInt(KEY_SELECTED, 0)
        val removedAbsolute = presets.size + customIndex
        custom.removeAt(customIndex)
        saveCustom(p, custom)
        val newTotal = presets.size + custom.size
        val newSelected = adjustIndexAfterRemoval(oldSelected, removedAbsolute, newTotal)
        p.edit().putInt(KEY_SELECTED, newSelected).apply()
        return true
    }

    fun adjustIndexAfterRemoval(selectedIndex: Int, removedIndex: Int, newTotal: Int): Int {
        if (selectedIndex == removedIndex) return 0
        val shifted = if (selectedIndex > removedIndex) selectedIndex - 1 else selectedIndex
        return shifted.coerceIn(0, (newTotal - 1).coerceAtLeast(0))
    }
}
