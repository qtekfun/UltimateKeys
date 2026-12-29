// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import com.alforjadigital.ultimatekeys.ime.logic.Page
import com.alforjadigital.ultimatekeys.layouts.KeyboardLayout
import com.alforjadigital.ultimatekeys.style.Presets
import com.alforjadigital.ultimatekeys.style.Style

/** Dimensions of the surface in dp, shared by the renderer and by tests that tap real keys. */
object SurfaceSpec {
    const val BASE_ROW_DP = 54f
    const val BOTTOM_PADDING_DP = 6f

    /** Keys are never squeezed below this height percent, whatever the room. */
    const val MIN_PERCENT = 40

    /** The bottom margin is at least this tall when the microphone lives in it. */
    const val MIC_MARGIN_DP = 40f
    private const val PERCENT = 100f

    fun rowDp(heightPercent: Int): Float = BASE_ROW_DP * heightPercent / PERCENT

    /** Only the letters page has a number row; the setting means nothing on the other pages. */
    fun showsNumberRow(numberRow: Boolean, page: Page): Boolean = numberRow && page == Page.LETTERS

    /** The number and phone pads have no number row or bottom row: every row is of one height. */
    fun hasUniformRows(page: Page): Boolean = page == Page.NUMERIC || page == Page.PHONE

    /**
     * Height multiplier of each row: the number row, the bottom row and the letter rows in between. A [uniform]
     * page (the number and phone pads) has no such roles: every row is as tall as a letter row.
     */
    fun rowScales(
        style: Style,
        rows: Int,
        numberRow: Boolean,
        uniform: Boolean = false
    ): List<Float> = List(rows) { index ->
        val percent = when {
            uniform -> style.keys.letterRowHeightPercent
            numberRow && index == 0 -> style.keys.numberRowHeightPercent
            index == rows - 1 && rows > 1 -> style.keys.bottomRowHeightPercent
            else -> style.keys.letterRowHeightPercent
        }
        percent / PERCENT
    }

    /** The rows of one page: how many, whether the first is the number row, and whether all are of one height. */
    data class PageShape(val rows: Int, val numberRow: Boolean, val uniform: Boolean = false)

    /**
     * The key height percent that makes [page] exactly as tall as the letters page ([reference], drawn at
     * [referencePercent]); the letters page itself gets [referencePercent] back. The window must not change
     * height when the page does, or the app behind it resizes and scrolls on every switch and can hide the
     * field being typed in.
     */
    fun matchedHeightPercent(
        style: Style,
        reference: PageShape,
        referencePercent: Int,
        page: PageShape
    ): Int {
        val target = rowDp(referencePercent) *
            rowScales(style, reference.rows, reference.numberRow, reference.uniform).sum()
        val mine = rowScales(style, page.rows, page.numberRow, page.uniform).sum()
        return Math.round(target / mine * PERCENT / BASE_ROW_DP).coerceAtLeast(MIN_PERCENT)
    }

    /** True when dictation exists and the style puts its button in the bottom margin. */
    fun micInMargin(voice: Boolean, style: Style): Boolean = voice &&
        style.bottomRow.micPlacement ==
        com.alforjadigital.ultimatekeys.style.MicPlacement.BOTTOM_MARGIN

    /** The margin under the keys, made tall enough for the microphone when it sits there. */
    fun marginDp(bottomMarginDp: Int, micInMargin: Boolean): Float = if (micInMargin) {
        maxOf(
            bottomMarginDp.toFloat(),
            MIC_MARGIN_DP
        )
    } else {
        bottomMarginDp.toFloat()
    }

    fun totalHeightDp(
        rows: Int,
        heightPercent: Int,
        bottomMarginDp: Int = 0,
        style: Style = Presets.default,
        numberRow: Boolean = false,
        micInMargin: Boolean = false,
        uniform: Boolean = false
    ): Float = style.suggestionBar.heightDp +
        rowDp(heightPercent) * rowScales(style, rows, numberRow, uniform).sum() +
        BOTTOM_PADDING_DP + marginDp(bottomMarginDp, micInMargin)

    fun geometry(
        layout: KeyboardLayout,
        widthPx: Float,
        density: Float,
        heightPercent: Int,
        style: Style = Presets.default,
        numberRow: Boolean = false,
        sideMarginDp: Int = 0,
        edgeBoostPercent: Int = 0,
        splitGapPx: Float = 0f,
        extraSidePx: Float = 0f,
        uniform: Boolean = false
    ) = KeyGeometry(
        layout,
        width = widthPx,
        rowHeight = rowDp(heightPercent) * density,
        gapX = style.keys.gapXDp * density,
        gapY = style.keys.gapYDp * density,
        top = style.suggestionBar.heightDp * density,
        rowScales = rowScales(style, layout.rows.size, numberRow, uniform),
        sideInset = sideMarginDp * density + extraSidePx,
        // Wider keys at the edges would break the columns of a number pad.
        edgeBoost = if (uniform) 0f else edgeBoostPercent / PERCENT,
        splitGap = splitGapPx,
        columns = uniform
    )
}
