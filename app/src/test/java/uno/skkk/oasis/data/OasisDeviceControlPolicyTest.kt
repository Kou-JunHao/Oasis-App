package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisDeviceControlPolicyTest {
    private fun device(online: Boolean?, running: Boolean?) = OasisDevice(
        id = "dev-1",
        name = "测试设备",
        online = online,
        running = running,
    )

    @Test
    fun onlineStoppedDeviceCanOnlyStart() {
        val d = device(online = true, running = false)
        assertEquals(OasisDeviceAction.Start, OasisDeviceControlPolicy.actionFor(d))
        assertTrue(OasisDeviceControlPolicy.canStart(d))
        assertFalse(OasisDeviceControlPolicy.canStop(d))
        assertNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Start))
        assertNotNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Stop))
    }

    @Test
    fun onlineRunningDeviceCanOnlyStop() {
        val d = device(online = true, running = true)
        assertEquals(OasisDeviceAction.Stop, OasisDeviceControlPolicy.actionFor(d))
        assertFalse(OasisDeviceControlPolicy.canStart(d))
        assertTrue(OasisDeviceControlPolicy.canStop(d))
        assertNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Stop))
        assertNotNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Start))
    }

    @Test
    fun offlineDeviceIsBlockedForBothActionsEvenIfRunning() {
        for (running in listOf(true, false, null)) {
            val d = device(online = false, running = running)
            assertFalse(OasisDeviceControlPolicy.canStart(d))
            assertFalse(OasisDeviceControlPolicy.canStop(d))
            assertEquals("设备离线，无法启动", OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Start))
            assertEquals("设备离线，无法停止", OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Stop))
        }
    }

    @Test
    fun missingGeneIsTreatedAsStoppedLikeOriginalOasis() {
        val d = device(online = true, running = null)
        assertTrue(OasisDeviceControlPolicy.canStart(d))
        assertFalse(OasisDeviceControlPolicy.canStop(d))
        assertNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Start))
    }

    @Test
    fun unknownOnlineStateBlocksBothActions() {
        val d = device(online = null, running = null)
        assertFalse(OasisDeviceControlPolicy.canStart(d))
        assertFalse(OasisDeviceControlPolicy.canStop(d))
        assertNotNull(OasisDeviceControlPolicy.blockReason(d, OasisDeviceAction.Start))
    }
}
