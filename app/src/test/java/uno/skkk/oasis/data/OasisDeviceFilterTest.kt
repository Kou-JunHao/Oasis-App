package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Test

class OasisDeviceFilterTest {
    private val dormGroup = OasisDeviceGroup(id = "dorm", name = "Dorm")
    private val officeGroup = OasisDeviceGroup(id = "office", name = "Office")
    private val devices = listOf(
        OasisDevice(
            id = "dev-a",
            name = "教学楼5楼直饮水",
            endpointId = "ep-alpha",
            endpointName = "湖南科技职业学院",
            address = "教学楼",
            online = true,
            running = false,
        ),
        OasisDevice(
            id = "dev-b",
            name = "2栋宿舍6楼开水",
            endpointId = "ep-beta",
            endpointName = "绿岸科技",
            address = "2栋宿舍",
            online = true,
            running = true,
        ),
        OasisDevice(
            id = "dev-c",
            name = "教学楼1楼开水",
            endpointId = "ep-gamma",
            endpointName = "湖南科技职业学院",
            address = "教学楼",
            online = false,
            running = false,
        ),
    )
    private val base = OasisUiState(
        devices = devices,
        deviceGroups = listOf(
            OasisDeviceGroup(id = "default", name = "未分组", isDefault = true),
            dormGroup,
            officeGroup,
        ),
        deviceGroupMap = mapOf("dev-a" to "office", "dev-b" to "dorm"),
        deviceNotes = mapOf("dev-a" to "Office 直饮"),
        pinnedDeviceIds = listOf("dev-a", "dev-b"),
    )

    @Test
    fun allGroupKeepsPinnedFirstInReversePinOrder() {
        assertEquals(listOf("dev-b", "dev-a", "dev-c"), base.visibleDevices().map { it.id })
    }

    @Test
    fun groupFilterHidesOtherGroupsButKeepsPinOrderWithinGroup() {
        val filtered = base.copy(activeGroupId = "dorm").visibleDevices()
        assertEquals(listOf("dev-b"), filtered.map { it.id })
    }

    @Test
    fun devicesWithoutGroupMapFallBackToDefaultGroup() {
        val filtered = base.copy(activeGroupId = "default").visibleDevices()
        assertEquals(listOf("dev-c"), filtered.map { it.id })
    }

    @Test
    fun queryMatchesOnlyNoteNameIdAndAddressLikeOriginalOasis() {
        fun ids(query: String) = base.copy(deviceSearchQuery = query).visibleDevices().map { it.id }
        assertEquals(listOf("dev-a"), ids("office 直饮"))
        assertEquals(listOf("dev-b"), ids("2栋"))
        assertEquals(listOf("dev-a"), ids("dev-a"))
        assertEquals(listOf("dev-a", "dev-c"), ids("教学楼"))
        // 端点/厂商名不属于主页卡片展示与旧版搜索字段。
        assertEquals(emptyList<String>(), ids("绿岸"))
        assertEquals(emptyList<String>(), ids("EP-BETA"))
    }

    @Test
    fun queryAndGroupFilterAreCombined() {
        val filtered = base.copy(activeGroupId = "office", deviceSearchQuery = "直饮")
            .visibleDevices()
        assertEquals(listOf("dev-a"), filtered.map { it.id })
    }
}
