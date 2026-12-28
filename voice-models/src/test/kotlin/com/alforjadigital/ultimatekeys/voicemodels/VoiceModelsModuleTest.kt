// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.voicemodels

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VoiceModelsModuleTest {
    @Test
    fun `module is named after its directory`() {
        assertEquals("voice-models", VoiceModelsModule.label(""))
    }
}
