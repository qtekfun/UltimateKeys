// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.screenshots

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alforjadigital.ultimatekeys.ime.logic.EnterKind
import com.alforjadigital.ultimatekeys.ime.logic.KeyboardState
import com.alforjadigital.ultimatekeys.ime.logic.Page
import com.alforjadigital.ultimatekeys.ime.surface.KeyboardPreview
import com.alforjadigital.ultimatekeys.ime.surface.PreviewContent
import com.alforjadigital.ultimatekeys.ime.surface.SurfaceLabels
import com.alforjadigital.ultimatekeys.style.Presets
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The number and phone pads drawn by the real renderer, light and dark. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class PadScreenshotTest(private val page: Page, private val dark: Boolean) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun pad() {
        val labels = SurfaceLabels(
            enter = EnterKind.entries.associateWith { "Siguiente" },
            space = "Español",
            spaceIsLanguage = true,
            symbols = "?123",
            letters = "ABC",
            moreSymbols = "=\\<"
        )
        val content = PreviewContent(
            page = page,
            suggestions = listOf("", "", ""),
            state = KeyboardState(page = page, enterKind = EnterKind.NEXT)
        )
        compose.setContent {
            KeyboardPreview(Presets.default, dark, content = content, labels = labels)
        }
        val name = "pad-${page.name.lowercase()}-${if (dark) "dark" else "light"}.png"
        compose.onRoot().captureRoboImage(File(System.getProperty("snapshot.dir"), name).path)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} dark={1}")
        fun parameters(): List<Array<Any>> = listOf(Page.NUMERIC, Page.PHONE).flatMap {
            listOf(arrayOf(it, false), arrayOf(it, true))
        }
    }
}
