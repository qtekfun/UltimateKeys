// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import com.alforjadigital.ultimatekeys.ime.logic.EnterKind
import com.alforjadigital.ultimatekeys.ime.logic.KeyboardState
import com.alforjadigital.ultimatekeys.ime.logic.Page

/** What a preview shows; fixed text so screenshots and the editor are stable. */
data class PreviewContent(
    val layoutId: String = "en_qwerty",
    val numberRow: Boolean = false,
    /** The page shown: the letters of [layoutId], or a number or phone pad. */
    val page: Page = Page.LETTERS,
    val suggestions: List<String> = listOf("keyboard", "keys", "key"),
    val state: KeyboardState = KeyboardState(enterKind = EnterKind.ENTER),
    val heightPercent: Int = 100,
    val private: Boolean = false,
    /** The language being typed: its case rules decide how capitals are drawn. */
    val locale: java.util.Locale = java.util.Locale.ROOT,
    val showToggle: Boolean = true,
    val features: com.alforjadigital.ultimatekeys.ime.BottomRowFeatures =
        com.alforjadigital.ultimatekeys.ime.BottomRowFeatures()
)
