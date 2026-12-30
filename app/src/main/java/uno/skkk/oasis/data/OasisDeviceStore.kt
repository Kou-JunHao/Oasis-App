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
    private val database = OasisLocalDatabase(context)
    private val gson = Gson()

    fun load(): OasisDeviceLocalState {
        if (database.isDeviceDataMigrated()) {
            return normalize(
                OasisDeviceLocalState(
                    groups = database.loadDeviceGroups(),
                    groupMap = database.loadGroupMap(),
                    notes = database.loadNotes(),
                    pinnedIds = database.loadPinnedIds(),
                ),
            )
        }
        val legacy = normalize(loadLegacyPrefs())
        database.saveDeviceLocal(
            groups = legacy.groups,
            groupMap = legacy.groupMap,
            notes = legacy.notes,
            pinnedIds = legacy.pinnedIds,
        )
        database.markDeviceDataMigrated()
        return legacy
    }

    fun save(
        groups: List<OasisDeviceGroup>,
        groupMap: Map<String, String>,
        notes: Map<String, String>,
        pinnedIds: List<String>,
    ) {
        val normalized = normalize(OasisDeviceLocalState(groups, groupMap, notes, pinnedIds))
        database.saveDeviceLocal(
            groups = normalized.groups,
            groupMap = normalized.groupMap,
            notes = normalized.notes,
            pinnedIds = normalized.pinnedIds,
        )
        if (!database.isDeviceDataMigrated()) database.markDeviceDataMigrated()
    }

    private fun loadLegacyPrefs(): OasisDeviceLocalState {
        val loadedGroups = runCatching {
            val raw = prefs.getString("device_groups", null)
            if (raw.isNullOrBlank()) emptyList() else gson.fromJson<List<OasisDeviceGroup>>(
                raw,
                object : TypeToken<List<OasisDeviceGroup>>() {}.type,
            )
        }.getOrDefault(emptyList()).toMutableList()

        val rawMap = runCatching {
            val raw = prefs.getString("device_group_map", null)
            if (raw.isNullOrBlank()) emptyMap() else gson.fromJson<Map<String, String>>(
                raw,
                object : TypeToken<Map<String, String>>() {}.type,
            )
        }.getOrDefault(emptyMap())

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

        return OasisDeviceLocalState(loadedGroups, rawMap, notes, pinned)
    }

    private fun normalize(state: OasisDeviceLocalState): OasisDeviceLocalState {
        val groups = state.groups.toMutableList()
        if (groups.none { it.id == "default" }) {
            groups.add(0, OasisDeviceGroup(id = "default", name = "未分组", isDefault = true))
        }
        val normalizedGroups = groups.distinctBy { it.id }.mapIndexed { index, group ->
            if (group.sortOrder == 0) group.copy(sortOrder = index) else group
        }
        val validIds = normalizedGroups.map { it.id }.toSet()
        val normalizedMap = state.groupMap.mapValues { (_, groupId) ->
            if (groupId in validIds) groupId else "default"
        }
        return OasisDeviceLocalState(
            groups = normalizedGroups,
            groupMap = normalizedMap,
            notes = state.notes.filterValues { it.isNotBlank() },
            pinnedIds = state.pinnedIds.distinct(),
        )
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
