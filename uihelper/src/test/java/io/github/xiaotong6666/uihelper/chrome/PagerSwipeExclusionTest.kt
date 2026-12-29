package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.github.xiaotong6666.uihelper.chrome.NavigationShellPagerGesturePolicy.Default
import io.github.xiaotong6666.uihelper.chrome.NavigationShellPagerGesturePolicy.RegionAware
import io.github.xiaotong6666.uihelper.mode.UiMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PagerSwipeExclusionTest {
    @Test
    fun `registry tracks an exclusion before it has laid out`() {
        val registry = PagerSwipeExclusionRegistry()
        val wall = Any()

        registry.attach(wall, page = 1)

        assertTrue(registry.hasRegions(1))
        assertFalse(registry.hasRegions(0))
        // Before the first layout there is intentionally no hit rectangle yet.
        assertFalse(registry.contains(1, Offset(300f, 400f)))
    }

    @Test
    fun `registry follows region ownership bounds and removal`() {
        val registry = PagerSwipeExclusionRegistry()
        val wall = Any()
        val wordmark = Any()

        registry.update(wall, page = 1) { Rect(100f, 200f, 500f, 600f) }
        registry.update(wordmark, page = 1) { Rect(100f, 700f, 500f, 900f) }

        assertTrue(registry.hasRegions(1))
        assertFalse(registry.hasRegions(0))
        assertTrue(registry.contains(1, Offset(300f, 400f)))
        assertTrue(registry.contains(1, Offset(300f, 800f)))
        assertFalse(registry.contains(0, Offset(300f, 400f)))
        assertFalse(registry.contains(1, Offset(50f, 400f)))

        registry.remove(wall)
        assertFalse(registry.contains(1, Offset(300f, 400f)))
        assertTrue(registry.contains(1, Offset(300f, 800f)))
    }

    @Test
    fun `hit testing uses the position at the new down without registering again`() {
        val registry = PagerSwipeExclusionRegistry()
        val wall = Any()
        var bounds: Rect? = Rect(60f, 900f, 1020f, 1900f)
        registry.update(wall, page = 1) { bounds }

        val down = Offset(243f, 1510f)
        assertTrue(registry.contains(1, down))
        assertFalse(registry.contains(0, down))

        bounds = Rect(60f, 0f, 1020f, 1000f)
        assertFalse(registry.contains(1, down))
        assertTrue(registry.contains(1, Offset(243f, 610f)))

        bounds = null
        assertFalse(registry.contains(1, Offset(243f, 610f)))
    }

    @Test
    fun `small drags or a canceled zero velocity settle to the closest page`() {
        assertEquals(0, targetPage(position = 0.3f, velocity = 0f))
        assertEquals(1, targetPage(position = 0.7f, velocity = 0f))
        assertEquals(0, targetPage(position = 0.3f, velocity = 400f))
    }

    @Test
    fun `a fast release settles in the direction of travel before the midpoint`() {
        assertEquals(1, targetPage(position = 0.3f, velocity = 401f))
        assertEquals(0, targetPage(position = 0.7f, velocity = -401f))
    }

    @Test
    fun `a settle stays within the pager or has no target if the pager is empty`() {
        assertEquals(0, targetPage(position = -0.2f, velocity = -600f))
        assertEquals(1, targetPage(position = 1.2f, velocity = 600f))
        assertNull(regionAwarePagerTargetPage(0f, 0f, 400f, pageCount = 0))
    }

    @Test
    fun `mixed MIUIX pages keep the same owner regardless of the settled page`() {
        val policies = listOf(Default, RegionAware)
        assertTrue(usesRegionAwarePager(UiMode.Miuix, policies, settledPage = 0))
        assertTrue(usesRegionAwarePager(UiMode.Miuix, policies, settledPage = 1))
    }

    @Test
    fun `all-native MIUIX stays native and other skins retain per-page ownership`() {
        assertFalse(usesRegionAwarePager(UiMode.Miuix, listOf(Default, Default), settledPage = 0))
        assertTrue(usesRegionAwarePager(UiMode.Miuix, listOf(RegionAware, RegionAware), settledPage = 0))
        UiMode.entries.filterNot { it == UiMode.Miuix }.forEach { mode ->
            val policies = listOf(Default, RegionAware)
            assertFalse(usesRegionAwarePager(mode, policies, settledPage = 0))
            assertTrue(usesRegionAwarePager(mode, policies, settledPage = 1))
        }
    }

    private fun targetPage(position: Float, velocity: Float): Int = requireNotNull(regionAwarePagerTargetPage(position, velocity, 400f, pageCount = 2))
}
