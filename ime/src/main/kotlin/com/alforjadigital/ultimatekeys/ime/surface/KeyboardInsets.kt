// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable

/** The space below and beside the keys that belongs to the system. */
object KeyboardInsets {
    @Composable
    fun current(): WindowInsets =
        of(WindowInsets.navigationBars, WindowInsets.captionBar, WindowInsets.tappableElement)

    /**
     * With gesture navigation the bar with the hide and switch buttons is drawn inside the keyboard's own
     * window. The system reports it there as a caption bar, taller than the navigation bar, so the keys
     * have to clear whichever is the largest.
     */
    fun of(navigation: WindowInsets, caption: WindowInsets, tappable: WindowInsets): WindowInsets =
        navigation.union(caption).union(tappable)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
}
