package io.github.xiaotong6666.uihelper.mode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiModeTest {
    @Test
    fun persistedNamesStayCompatible() {
        assertEquals(UiMode.Miuix, UiMode.fromValue("miuix"))
        assertEquals(UiMode.Material, UiMode.fromValue("material"))
        assertEquals(UiMode.Glasmio, UiMode.fromValue("glasmio"))
        assertEquals(UiMode.Fluent, UiMode.fromValue("fluent"))
        assertEquals(UiMode.Miuix, UiMode.fromValue("unknown"))
    }

    @Test
    fun glasmioOnlyOnSupportedPlatform() {
        for (sdk in 29..30) {
            assertFalse(UiMode.Glasmio.isSupported(sdk))
            assertEquals(UiMode.Material, UiMode.Glasmio.supportedOrFallback(sdk))
            assertEquals(listOf(UiMode.Miuix, UiMode.Material, UiMode.Fluent), UiMode.available(sdk))
        }
        for (sdk in 31..37) {
            assertTrue(UiMode.Glasmio.isSupported(sdk))
            assertEquals(UiMode.Glasmio, UiMode.Glasmio.supportedOrFallback(sdk))
            assertEquals(UiMode.entries.toList(), UiMode.available(sdk))
        }
        for (sdk in 29..37) {
            assertTrue(UiMode.Fluent.isSupported(sdk))
            assertEquals(UiMode.Fluent, UiMode.Fluent.supportedOrFallback(sdk))
        }
    }
}
