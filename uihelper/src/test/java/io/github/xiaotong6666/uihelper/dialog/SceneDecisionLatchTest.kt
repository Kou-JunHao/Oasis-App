package io.github.xiaotong6666.uihelper.dialog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneDecisionLatchTest {
    @Test
    fun firstMiuixDecisionIsDispatchedOnceAfterNativeExit() {
        val latch = SceneDecisionLatch()

        assertTrue(latch.allowsChoice)
        assertNull(latch.choose(SceneDecisionAction.Confirm, afterExit = true))
        assertFalse(latch.allowsChoice)
        assertNull(latch.choose(SceneDecisionAction.Decline, afterExit = true))
        assertNull(latch.choose(SceneDecisionAction.Dismiss, afterExit = true))
        assertEquals(SceneDecisionAction.Confirm, latch.finish())
        assertNull(latch.finish())
        assertFalse(latch.allowsChoice)
    }

    @Test
    fun glasmioDispatchesImmediatelyAndNeverOnExit() {
        val latch = SceneDecisionLatch()

        assertEquals(SceneDecisionAction.Decline, latch.choose(SceneDecisionAction.Decline, afterExit = false))
        assertNull(latch.choose(SceneDecisionAction.Confirm, afterExit = false))
        assertNull(latch.finish())
        latch.rearm()
        assertEquals(SceneDecisionAction.Dismiss, latch.choose(SceneDecisionAction.Dismiss, afterExit = false))
    }

    @Test
    fun pendingNeutralDismissalStaysDistinctFromRefusalAcrossOfferReset() {
        val latch = SceneDecisionLatch()

        assertNull(latch.choose(SceneDecisionAction.Dismiss, afterExit = true))
        latch.rearm()
        assertFalse(latch.allowsChoice)
        assertNull(latch.choose(SceneDecisionAction.Decline, afterExit = true))
        assertEquals(SceneDecisionAction.Dismiss, latch.finish())
        assertTrue(latch.allowsChoice)
        assertNull(latch.finish())
    }

    @Test
    fun removingTheNativeHostDoesNotSendItsPendingDecision() {
        val latch = SceneDecisionLatch()
        assertNull(latch.choose(SceneDecisionAction.Confirm, afterExit = true))

        latch.cancelPending()

        assertNull(latch.finish())
        assertTrue(latch.allowsChoice)
    }
}
