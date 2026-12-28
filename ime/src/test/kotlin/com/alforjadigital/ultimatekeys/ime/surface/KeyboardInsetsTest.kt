// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class KeyboardInsetsTest {
    private val density = Density(1f)

    @Test
    fun `the keys clear the bar with the hide button, not just the gesture bar`() {
        val insets = KeyboardInsets.of(bottom(24), bottom(48), bottom(0))
        assertEquals(48, insets.getBottom(density))
    }

    @Test
    fun `bars that overlap are not added up`() {
        val insets = KeyboardInsets.of(bottom(48), bottom(48), bottom(48))
        assertEquals(48, insets.getBottom(density))
    }

    @Test
    fun `without a caption bar the navigation bar is enough`() {
        val insets = KeyboardInsets.of(bottom(24), bottom(0), bottom(0))
        assertEquals(24, insets.getBottom(density))
    }

    @Test
    fun `a bar at the side moves the keys and one at the top does not`() {
        val none = bottom(0)
        val insets = KeyboardInsets.of(WindowInsets(right = 48), WindowInsets(top = 32), none)
        assertEquals(48, insets.getRight(density, LayoutDirection.Ltr))
        assertEquals(0, insets.getTop(density))
    }

    private fun bottom(px: Int) = WindowInsets(bottom = px)
}
