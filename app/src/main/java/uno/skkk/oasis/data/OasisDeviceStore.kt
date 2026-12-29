package uno.skkk.oasis.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class OasisDeviceLocalState(
    val groups: List<OasisDeviceGroup>,
    val groupMap: Map<String, String>,
    val notes: Map<String, String>,
    val pinnedIds: List<String>,
)

/** 本地设备分组/备注/置顶，键名与旧 Flutter 版保持一致（oasis_prefs）。 */
class OasisDeviceStore(context: Context) {
    private val prefs = context.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): OasisDeviceLocalState {
        val loadedGroups = runCatching {
            val raw = prefs.getString("device_groups", null)
            if (raw.isNullOrBlank()) emptyList() else gson.fromJson<List<OasisDeviceGroup>>(
                raw,
                object : TypeToken<List<OasisDeviceGroup>>() {}.type,
            )
        }.getOrDefault(emptyList()).toMutableList()
        if (loadedGroups.none { it.id == "default" }) {
            loadedGroups.add(0, OasisDeviceGroup(id = "default", name = "未分组", isDefault = true))
        }
        val groups = loadedGroups.distinctBy { it.id }
        val validIds = groups.map { it.id }.toSet()

        val rawMap = runCatching {
            val raw = prefs.getString("device_group_map", null)
            if (raw.isNullOrBlank()) emptyMap() else gson.fromJson<Map<String, String>>(
                raw,
                object : TypeToken<Map<String, String>>() {}.type,
            )
        }.getOrDefault(emptyMap())
        val groupMap = rawMap.mapValues { (_, groupId) ->
            if (groupId in validIds) groupId else "default"
        }

        val notes = runCatching {
            val raw = prefs.getString("device_notes", null)
            if (raw.isNullOrBlank()) emptyMap() else gson.fromJson<Map<String, String>>(
                raw,
                object : TypeToken<Map<String, String>>() {}.type,
            )
        }.getOrDefault(emptyMap()).filterValues { it.isNotBlank() }

        val pinned = runCatching {
            val raw = prefs.getString("pinned_devices", null)
            if (raw.isNullOrBlank()) emptyList() else gson.fromJson<List<String>>(
                raw,
                object : TypeToken<List<String>>() {}.type,
            )
        }.getOrDefault(emptyList())

        return OasisDeviceLocalState(groups, groupMap, notes, pinned)
    }

    fun save(
        groups: List<OasisDeviceGroup>,
        groupMap: Map<String, String>,
        notes: Map<String, String>,
        pinnedIds: List<String>,
    ) {
        prefs.edit()
            .putString("device_groups", gson.toJson(groups))
            .putString("device_group_map", gson.toJson(groupMap))
            .putString("device_notes", gson.toJson(notes))
            .putString("pinned_devices", gson.toJson(pinnedIds))
            .apply()
    }
}

/** 设备列表排序/分组筛选/本地搜索（与旧 Flutter 语义一致：置顶设备在前，后置顶的优先）。 */
fun OasisUiState.visibleDevices(): List<OasisDevice> {
    val validGroupIds = deviceGroups.map { it.id }.toSet()
    val query = deviceSearchQuery.trim()
    val filtered = devices.filter { device ->
        val groupId = deviceGroupMap[device.id]?.takeIf { it in validGroupIds } ?: "default"
        val inGroup = activeGroupId == "all" || groupId == activeGroupId
        val matchesQuery = query.isBlank() || listOf(
            deviceNotes[device.id].orEmpty(),
            device.name,
            device.id,
            device.address,
            device.endpointName,
        ).any { it.contains(query, ignoreCase = true) }
        inGroup && matchesQuery
    }
    val pinnedSet = pinnedDeviceIds.toSet()
    val pinnedDevices = filtered
        .filter { it.id in pinnedSet }
        .sortedByDescending { pinnedDeviceIds.indexOf(it.id) }
    val unpinnedDevices = filtered.filter { it.id !in pinnedSet }
    return pinnedDevices + unpinnedDevices
}
