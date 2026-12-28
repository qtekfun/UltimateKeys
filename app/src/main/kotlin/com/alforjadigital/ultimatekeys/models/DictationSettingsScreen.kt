// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.alforjadigital.ultimatekeys.R
import com.alforjadigital.ultimatekeys.core.KeyboardSettings
import com.alforjadigital.ultimatekeys.settings.ValueFormat
import com.alforjadigital.ultimatekeys.settings.choice
import com.alforjadigital.ultimatekeys.settings.intSlider
import com.alforjadigital.ultimatekeys.settings.toggle
import com.alforjadigital.ultimatekeys.ui.ScreenInsets
import com.alforjadigital.ultimatekeys.ui.UkNavRow
import com.alforjadigital.ultimatekeys.ui.UkOption
import com.alforjadigital.ultimatekeys.ui.UkScreen
import com.alforjadigital.ultimatekeys.ui.group
import com.alforjadigital.ultimatekeys.ui.section

private val LANGUAGES = listOf(
    "auto" to R.string.dictation_language_auto,
    "es" to R.string.dictation_language_es,
    "en" to R.string.dictation_language_en
)

private const val SILENCE_STEP_MS = 100

@Composable
internal fun DictationSettingsScreen(
    settings: KeyboardSettings,
    update: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onModels: () -> Unit,
    onBack: () -> Unit,
    insets: ScreenInsets = ScreenInsets.current(),
    /** On a foldable the sideways microphone choice belongs to the screen in use, and the note says so. */
    foldable: Boolean = false
) {
    val sides = listOf(
        UkOption(KeyboardSettings.MIC_LEFT, stringResource(R.string.dictation_mic_left)),
        UkOption(KeyboardSettings.MIC_CENTER, stringResource(R.string.dictation_mic_center)),
        UkOption(KeyboardSettings.MIC_RIGHT, stringResource(R.string.dictation_mic_right))
    )
    val landscapeMic = listOf(
        UkOption(
            KeyboardSettings.LANDSCAPE_MIC_HIDDEN,
            stringResource(R.string.dictation_mic_landscape_hidden)
        ),
        UkOption(
            KeyboardSettings.LANDSCAPE_MIC_STRIP,
            stringResource(R.string.dictation_mic_landscape_strip)
        )
    )
    val languages = LANGUAGES.map { (code, label) -> UkOption(code, stringResource(label)) }
    UkScreen(
        title = stringResource(R.string.dictation_title),
        insets = insets,
        onBack = onBack,
        backText = stringResource(R.string.nav_back),
        backDescription = stringResource(R.string.nav_back)
    ) {
        group {
            toggle(R.string.setting_dictation_enabled, settings.dictationEnabled) { v ->
                update { it.copy(dictationEnabled = v) }
            }
        }
        section(footer = R.string.dictation_mic_side_note) {
            choice(R.string.dictation_mic_side, sides, settings.dictationMicSide) { v ->
                update { it.copy(dictationMicSide = v) }
            }
        }
        section(
            footer = if (foldable) {
                R.string.dictation_mic_landscape_note_foldable
            } else {
                R.string.dictation_mic_landscape_note
            }
        ) {
            choice(
                R.string.dictation_mic_landscape,
                landscapeMic,
                settings.landscapeMic
            ) { v -> update { it.copy(landscapeMic = v) } }
        }
        section(footer = R.string.dictation_language_note) {
            choice(R.string.dictation_language, languages, settings.dictationLanguage) { v ->
                update { it.copy(dictationLanguage = v) }
            }
        }
        section(footer = R.string.dictation_silence_note) {
            intSlider(
                R.string.dictation_silence_label,
                settings.dictationSilenceMs,
                KeyboardSettings.DICTATION_SILENCE_RANGE,
                { ValueFormat.seconds(it) },
                step = SILENCE_STEP_MS
            ) { v -> update { it.copy(dictationSilenceMs = v) } }
        }
        group {
            row { UkNavRow(stringResource(R.string.models_open), onClick = onModels) }
        }
    }
}
