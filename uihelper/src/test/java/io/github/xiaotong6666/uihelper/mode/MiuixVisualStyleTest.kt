package io.github.xiaotong6666.uihelper.mode

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiuixVisualStyleTest {
    @Test
    fun glassChromeStartsAtAndroid12WithoutRaisingTheAppMinimum() {
        assertFalse(supportsMiuixOs4Chrome(29))
        assertFalse(supportsMiuixOs4Chrome(30))
        assertTrue(supportsMiuixOs4Chrome(31))
        assertTrue(supportsMiuixOs4Chrome(32))
        assertTrue(supportsMiuixOs4Chrome(33))
        assertTrue(supportsMiuixOs4Chrome(37))
    }
}
