package com.guimor.tennisumpire.ui.designsystem

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormPagedPlayerSheetTest {
    @Test
    fun `players selected in another slot are excluded`() {
        assertFalse(isPlayerSelectable(playerUid = 2, excludedPlayerIds = setOf(1, 2)))
        assertTrue(isPlayerSelectable(playerUid = 3, excludedPlayerIds = setOf(1, 2)))
        assertTrue(isPlayerSelectable(playerUid = 1, excludedPlayerIds = emptySet()))
    }

    @Test
    fun `only the selected player row is highlighted`() {
        assertTrue(isPlayerRowSelected(playerUid = 1, selectedPlayerUid = 1))
        assertFalse(isPlayerRowSelected(playerUid = 2, selectedPlayerUid = 1))
        assertFalse(isPlayerRowSelected(playerUid = 1, selectedPlayerUid = null))
    }
}
