// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.alforjadigital.ultimatekeys.ime.logic.ShiftState

/** The line icons drawn on function keys, sized by [unit] and centred on (cx, cy). */
internal object KeyIcons {
    @Suppress("LongParameterList")
    fun shift(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color, shift: ShiftState) {
        val p = Path().apply {
            moveTo(cx, cy - unit * 0.55f)
            lineTo(cx + unit * 0.5f, cy)
            lineTo(cx + unit * 0.2f, cy)
            lineTo(cx + unit * 0.2f, cy + unit * 0.45f)
            lineTo(cx - unit * 0.2f, cy + unit * 0.45f)
            lineTo(cx - unit * 0.2f, cy)
            lineTo(cx - unit * 0.5f, cy)
            close()
        }
        if (shift == ShiftState.OFF) {
            scope.drawPath(p, ink, style = Stroke(width = unit * STROKE))
        } else {
            scope.drawPath(p, ink)
        }
        if (shift == ShiftState.LOCKED) {
            scope.drawLine(
                ink,
                Offset(cx - unit * 0.3f, cy + unit * 0.65f),
                Offset(
                    cx + unit * 0.3f,
                    cy + unit * 0.65f
                ),
                unit * STROKE
            )
        }
    }

    fun backspace(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val p = Path().apply {
            moveTo(cx - unit * 0.6f, cy)
            lineTo(cx - unit * 0.25f, cy - unit * 0.4f)
            lineTo(cx + unit * 0.6f, cy - unit * 0.4f)
            lineTo(cx + unit * 0.6f, cy + unit * 0.4f)
            lineTo(cx - unit * 0.25f, cy + unit * 0.4f)
            close()
        }
        scope.drawPath(p, ink, style = Stroke(width = unit * STROKE))
        val d = unit * 0.18f
        val x = cx + unit * 0.12f
        scope.drawLine(ink, Offset(x - d, cy - d), Offset(x + d, cy + d), unit * STROKE)
        scope.drawLine(ink, Offset(x - d, cy + d), Offset(x + d, cy - d), unit * STROKE)
    }

    /** The space bar's usual sign: a line with its ends turned up. */
    fun space(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val p = Path().apply {
            moveTo(cx - unit * 0.6f, cy)
            lineTo(cx - unit * 0.6f, cy + unit * 0.3f)
            lineTo(cx + unit * 0.6f, cy + unit * 0.3f)
            lineTo(cx + unit * 0.6f, cy)
        }
        scope.drawPath(p, ink, style = Stroke(width = unit * STROKE))
    }

    fun globe(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val r = unit * 0.5f
        val stroke = Stroke(width = unit * STROKE)
        scope.drawCircle(ink, r, Offset(cx, cy), style = stroke)
        scope.drawOval(ink, Offset(cx - r * 0.45f, cy - r), Size(r * 0.9f, r * 2f), style = stroke)
        scope.drawLine(ink, Offset(cx - r, cy), Offset(cx + r, cy), unit * STROKE)
    }

    fun smiley(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val r = unit * 0.5f
        val stroke = Stroke(width = unit * STROKE)
        scope.drawCircle(ink, r, Offset(cx, cy), style = stroke)
        val eye = unit * 0.06f
        scope.drawCircle(ink, eye, Offset(cx - r * 0.35f, cy - r * 0.25f))
        scope.drawCircle(ink, eye, Offset(cx + r * 0.35f, cy - r * 0.25f))
        scope.drawArc(
            ink,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.55f, cy - r * 0.45f),
            size = Size(r * 1.1f, r * 1.1f),
            style = stroke
        )
    }

    /** A clipboard: a board with a clip at the top and two lines of text. */
    fun clipboard(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val stroke = Stroke(width = unit * STROKE)
        scope.drawRoundRect(
            ink,
            Offset(cx - unit * 0.4f, cy - unit * 0.42f),
            Size(unit * 0.8f, unit * 1.0f),
            CornerRadius(unit * 0.1f),
            style = stroke
        )
        scope.drawRoundRect(
            ink,
            Offset(cx - unit * 0.18f, cy - unit * 0.55f),
            Size(unit * 0.36f, unit * 0.22f),
            CornerRadius(unit * 0.06f)
        )
        scope.drawLine(
            ink,
            Offset(cx - unit * 0.22f, cy + unit * 0.02f),
            Offset(cx + unit * 0.22f, cy + unit * 0.02f),
            unit * STROKE
        )
        scope.drawLine(
            ink,
            Offset(cx - unit * 0.22f, cy + unit * 0.28f),
            Offset(cx + unit * 0.1f, cy + unit * 0.28f),
            unit * STROKE
        )
    }

    fun mic(scope: DrawScope, cx: Float, cy: Float, unit: Float, ink: Color) {
        val stroke = Stroke(width = unit * STROKE)
        val w = unit * 0.36f
        scope.drawRoundRect(
            ink,
            Offset(cx - w / 2f, cy - unit * 0.5f),
            Size(w, unit * 0.65f),
            CornerRadius(w / 2f)
        )
        scope.drawArc(
            ink,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - unit * 0.32f, cy - unit * 0.3f),
            size = Size(unit * 0.64f, unit * 0.6f),
            style = stroke
        )
        scope.drawLine(
            ink,
            Offset(cx, cy + unit * 0.3f),
            Offset(cx, cy + unit * 0.5f),
            unit * STROKE
        )
    }

    /** A hat over a pair of glasses; filled when private mode is on. */
    @Suppress("LongParameterList")
    fun incognito(
        scope: DrawScope,
        cx: Float,
        cy: Float,
        unit: Float,
        ink: Color,
        filled: Boolean
    ) {
        val stroke = Stroke(width = unit * STROKE)
        val hat = Path().apply {
            moveTo(cx - unit * 0.32f, cy - unit * 0.1f)
            lineTo(cx - unit * 0.2f, cy - unit * 0.55f)
            lineTo(cx + unit * 0.2f, cy - unit * 0.55f)
            lineTo(cx + unit * 0.32f, cy - unit * 0.1f)
            close()
        }
        if (filled) scope.drawPath(hat, ink) else scope.drawPath(hat, ink, style = stroke)
        scope.drawLine(
            ink,
            Offset(cx - unit * 0.55f, cy - unit * 0.1f),
            Offset(cx + unit * 0.55f, cy - unit * 0.1f),
            unit * STROKE
        )
        val r = unit * 0.15f
        listOf(-1f, 1f).forEach { side ->
            val center = Offset(cx + side * unit * 0.22f, cy + unit * 0.3f)
            if (filled) {
                scope.drawCircle(
                    ink,
                    r,
                    center
                )
            } else {
                scope.drawCircle(ink, r, center, style = stroke)
            }
        }
    }

    private const val STROKE = 0.1f
}
