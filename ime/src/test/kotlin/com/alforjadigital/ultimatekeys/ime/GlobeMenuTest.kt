// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime

import com.alforjadigital.ultimatekeys.core.FakeSettingsRepository
import com.alforjadigital.ultimatekeys.ime.logic.InputLogic
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GlobeMenuTest {
    @Test
    fun `the language key menu opens the settings or the keyboard picker`() = runTest {
        val calls = mutableListOf<String>()
        val controller = KeyboardController(
            logic = InputLogic(),
            repository = FakeSettingsRepository(),
            scope = backgroundScope,
            feedback = null,
            openSettings = { calls += "settings" },
            showImePicker = { calls += "picker" }
        )
        controller.onGlobeMenu(GLOBE_MENU_SETTINGS)
        controller.onGlobeMenu(GLOBE_MENU_KEYBOARDS)
        controller.onGlobeMenu(-1)
        assertEquals(listOf("settings", "picker"), calls)
    }

    @Test
    fun `the menu turns private mode on and off`() = runTest {
        val controller = KeyboardController(
            logic = InputLogic(),
            repository = FakeSettingsRepository(),
            scope = backgroundScope,
            feedback = null,
            openSettings = {},
            showImePicker = {}
        )
        controller.onGlobeMenu(GLOBE_MENU_PRIVATE)
        assertTrue(controller.privacy.isPrivate)
        controller.onGlobeMenu(GLOBE_MENU_PRIVATE)
        assertFalse(controller.privacy.isPrivate)
    }
}
