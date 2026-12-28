// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime

import android.content.Context
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.alforjadigital.ultimatekeys.layouts.KeyAction

/** Haptic and sound feedback for key presses, scaled by the user's settings. */
class Feedback(context: Context) {
    private val vibrator: Vibrator = context.getSystemService(
        VibratorManager::class.java
    ).defaultVibrator
    private val audio: AudioManager = context.getSystemService(AudioManager::class.java)
    private val hasTick: Boolean =
        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)

    fun keyDown(action: KeyAction?, hapticIntensity: Int, soundVolume: Int) {
        if (hapticIntensity > 0 && vibrator.hasVibrator()) vibrate(hapticIntensity)
        if (soundVolume > 0) {
            val effect = when (action) {
                KeyAction.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                KeyAction.DELETE -> AudioManager.FX_KEYPRESS_DELETE
                KeyAction.ENTER -> AudioManager.FX_KEYPRESS_RETURN
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            audio.playSoundEffect(effect, soundVolume / PERCENT.toFloat())
        }
    }

    /**
     * A tick tuned by the phone's maker, which starts and stops the motor far more sharply than a timed buzz.
     * The setting scales it; a motor without it gets the system's predefined tick.
     */
    private fun vibrate(intensity: Int) {
        val effect = if (hasTick) {
            VibrationEffect.startComposition()
                .addPrimitive(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                    intensity / PERCENT.toFloat()
                )
                .compose()
        } else {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
        }
        vibrator.vibrate(effect)
    }

    private companion object {
        const val PERCENT = 100
    }
}
