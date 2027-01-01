// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class VersionCodeTest {
    @Test
    fun `the code comes from the version`() {
        assertEquals(1000099, versionCodeOf("1.0.0"))
        assertEquals(10099, versionCodeOf("0.1.0"))
        assertEquals(1010099, versionCodeOf("1.1.0"))
    }

    @Test
    fun `later versions have a higher code`() {
        assert(versionCodeOf("1.7.8") < versionCodeOf("1.7.9"))
        assert(versionCodeOf("1.7.99") < versionCodeOf("1.8.0"))
    }

    @Test
    fun `rejects malformed or out of range versions`() {
        assertThrows(IllegalStateException::class.java) { versionCodeOf("1.0") }
        assertThrows(IllegalStateException::class.java) { versionCodeOf("1.0.0-beta") }
        assertThrows(IllegalArgumentException::class.java) { versionCodeOf("1.100.0") }
        assertThrows(IllegalStateException::class.java) { versionCodeOf("1.0.0-rc.1") }
    }
}
