package uno.skkk.oasis.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisOrderPolicyTest {
    @Test
    fun onlyUnpaidAndPendingOrdersAreCancellable() {
        assertTrue(OasisOrderPolicy.canCancel(1))
        assertTrue(OasisOrderPolicy.canCancel(2))
        assertFalse(OasisOrderPolicy.canCancel(3))
        assertFalse(OasisOrderPolicy.canCancel(4))
        assertFalse(OasisOrderPolicy.canCancel(9))
        assertFalse(OasisOrderPolicy.canCancel(0))
    }
}
