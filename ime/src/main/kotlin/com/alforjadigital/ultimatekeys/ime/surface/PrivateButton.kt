// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import com.alforjadigital.ultimatekeys.style.BottomRowArrangement
import com.alforjadigital.ultimatekeys.style.Style
import com.alforjadigital.ultimatekeys.style.ToolIcons

/**
 * When the private-mode button is on the suggestion bar: while the mode is on. Off, the icon would
 * read as "you are in private mode" in every app; the mode is turned on from the long-press menu of
 * the emoji or language key. Only a bottom row with neither key keeps the button all the time.
 */
internal object PrivateButton {
    fun isShown(style: Style, isPrivate: Boolean): Boolean = isPrivate || (
        style.bottomRow.arrangement == BottomRowArrangement.SYMBOLS_COMMA_SPACE_MIC_ENTER &&
            style.suggestionBar.toolIcons != ToolIcons.HIDDEN
        )
}
