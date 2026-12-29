package io.github.xiaotong6666.uihelper.miuix.primitive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class MiuixCascadingSettingsSelectionTest {
    @Test
    fun `classic overlay keeps the leaf action unwrapped`() {
        var selections = 0
        val action: () -> Unit = { selections++ }
        val child = MiuixCascadingSettingsOption("Style", onClick = action)
        val parent = MiuixCascadingSettingsOption("Skin", children = listOf(child))

        val entry = parent.toDropdownItem(includeChildren = true, confirmSelection = null)
        val onClick = entry.children!!.single().onClick!!

        assertSame(action, onClick)
        onClick()
        assertEquals(1, selections)
    }

    @Test
    fun `only a new selectable leaf confirms once and still invokes the original callback`() {
        val events = mutableListOf<String>()
        val leaf = MiuixCascadingSettingsOption("OS4", onClick = { events.add("selection") })
        val parent = MiuixCascadingSettingsOption("MIUIX", children = listOf(leaf))

        val entry = parent.toDropdownItem(includeChildren = true) { events.add("confirm") }

        assertNull(entry.onClick)
        entry.children!!.single().onClick!!.invoke()
        assertEquals(listOf("selection", "confirm"), events)
    }

    @Test
    fun `already selected disabled parent and actionless entries do not confirm`() {
        var confirms = 0
        val leaf = MiuixCascadingSettingsOption("Style", onClick = {})
        val others = listOf(
            leaf.copy(selected = true),
            leaf.copy(enabled = false),
            leaf.copy(children = listOf(leaf)),
            leaf.copy(onClick = null),
        )

        others.forEach { it.toDropdownItem(includeChildren = true) { confirms++ }.onClick?.invoke() }

        assertEquals(0, confirms)
    }
}
