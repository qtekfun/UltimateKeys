// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.voice

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VoiceModuleTest {
    @Test
    fun `module is named after its directory`() {
        assertEquals("voice", VoiceModule.label(""))
    }
}
