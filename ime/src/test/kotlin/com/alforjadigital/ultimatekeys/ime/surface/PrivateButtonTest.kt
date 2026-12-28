// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import com.alforjadigital.ultimatekeys.style.BottomRowArrangement
import com.alforjadigital.ultimatekeys.style.Presets
import com.alforjadigital.ultimatekeys.style.ToolIcons
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PrivateButtonTest {
    private val base = Presets.all.first()

    private fun style(row: BottomRowArrangement, tools: ToolIcons) = base.copy(
        bottomRow = base.bottomRow.copy(arrangement = row),
        suggestionBar = base.suggestionBar.copy(toolIcons = tools)
    )

    @Test
    fun `the icon is on the bar only while private mode is on`() {
        BottomRowArrangement.entries.forEach { row ->
            ToolIcons.entries.forEach { tools ->
                assertTrue(PrivateButton.isShown(style(row, tools), isPrivate = true))
            }
        }
        BottomRowArrangement.entries.filter { it != NO_MENU }.forEach { row ->
            ToolIcons.entries.forEach { tools ->
                assertFalse(
                    PrivateButton.isShown(style(row, tools), isPrivate = false),
                    "$row $tools"
                )
            }
        }
    }

    @Test
    fun `without an emoji or language key the button stays, as the only way to turn it on`() {
        ToolIcons.entries.forEach { tools ->
            assertEquals(
                tools != ToolIcons.HIDDEN,
                PrivateButton.isShown(style(NO_MENU, tools), isPrivate = false)
            )
        }
    }

    private companion object {
        val NO_MENU = BottomRowArrangement.SYMBOLS_COMMA_SPACE_MIC_ENTER
    }
}
