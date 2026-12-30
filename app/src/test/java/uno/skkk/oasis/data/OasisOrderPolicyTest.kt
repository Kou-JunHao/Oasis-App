package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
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
        assertFalse(OasisOrderPolicy.canCancel(status = 1, direction = 2))
        assertTrue(OasisOrderPolicy.canCancel(status = 2, direction = 1))
    }

    @Test
    fun onlyUnpaidForwardOrdersCanPay() {
        assertTrue(OasisOrderPolicy.canPay(status = 1, direction = 1))
        assertFalse(OasisOrderPolicy.canPay(status = 2, direction = 1))
        assertFalse(OasisOrderPolicy.canPay(status = 3, direction = 1))
        assertFalse(OasisOrderPolicy.canPay(status = 1, direction = 2))
    }

    @Test
    fun waitingAndFailedForwardOrdersCanConfirmPayment() {
        assertTrue(OasisOrderPolicy.canConfirmPayment(status = 2, direction = 1))
        assertTrue(OasisOrderPolicy.canConfirmPayment(status = 4, direction = 1))
        assertFalse(OasisOrderPolicy.canConfirmPayment(status = 1, direction = 1))
        assertFalse(OasisOrderPolicy.canConfirmPayment(status = 3, direction = 1))
        assertFalse(OasisOrderPolicy.canConfirmPayment(status = 2, direction = 2))
    }

    @Test
    fun statusLabelsMatchOfficialPaymentStatusAndRefundDirection() {
        assertEquals("未付款", OasisOrderPolicy.displayStatusText(1))
        assertEquals("待确认", OasisOrderPolicy.displayStatusText(2))
        assertEquals("已付款", OasisOrderPolicy.displayStatusText(3))
        assertEquals("付款失败", OasisOrderPolicy.displayStatusText(4))
        assertEquals("核算中", OasisOrderPolicy.displayStatusText(5))
        assertEquals("已取消", OasisOrderPolicy.displayStatusText(9))
        assertEquals("已退款", OasisOrderPolicy.displayStatusText(3, direction = 2))
        assertEquals("退款中", OasisOrderPolicy.displayStatusText(2, direction = 2))
    }

    @Test
    fun paymentAndCategoryLabelsMatchOfficialEnums() {
        assertEquals("支付宝", OasisOrderPolicy.paymentTypeLabel(21))
        assertEquals("商家钱包", OasisOrderPolicy.paymentTypeLabel(91))
        assertEquals("微信支付", OasisOrderPolicy.paymentTypeLabel(11))
        assertEquals("云闪付", OasisOrderPolicy.paymentTypeLabel(41))
        assertEquals("一卡通", OasisOrderPolicy.paymentTypeLabel(93))
        assertEquals("钱包充值", OasisOrderPolicy.productCategoryLabel(1))
        assertEquals("设备消费", OasisOrderPolicy.productCategoryLabel(6))
        assertEquals("设备充值", OasisOrderPolicy.productCategoryLabel(7))
        assertEquals("其他订单", OasisOrderPolicy.productCategoryLabel(99))
    }

    @Test
    fun ordersSortNewestFirstByCreationTimeNotStatusOrUpdateTime() {
        val orders = listOf(
            OasisOrder(
                id = "old-cancelled",
                message = "已取消充值",
                ctime = 1_000L,
                utime = 9_000L,
                status = 9,
            ),
            OasisOrder(
                id = "new-paid",
                message = "最近设备消费",
                ctime = 8_000L,
                utime = 8_100L,
                status = 3,
            ),
            OasisOrder(
                id = "middle-refund",
                message = "退款订单",
                ctime = 5_000L,
                utime = 5_100L,
                status = 3,
                direction = 2,
            ),
            OasisOrder(
                id = "same-time-b",
                message = "同时间较小单号",
                ctime = 5_000L,
                utime = 5_200L,
                status = 2,
            ),
        )
        val sorted = OasisOrderPolicy.sortedNewestFirst(orders)
        assertEquals(
            listOf("new-paid", "same-time-b", "middle-refund", "old-cancelled"),
            sorted.map { it.id },
        )
    }
}
