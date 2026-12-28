// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatekeys.ime.logic.EnterKind
import com.alforjadigital.ultimatekeys.ime.logic.KeyboardState
import com.alforjadigital.ultimatekeys.ime.logic.ShiftState
import com.alforjadigital.ultimatekeys.layouts.ActionKey
import com.alforjadigital.ultimatekeys.layouts.CharKey
import com.alforjadigital.ultimatekeys.layouts.KeyAction
import com.alforjadigital.ultimatekeys.layouts.LayoutKey
import com.alforjadigital.ultimatekeys.style.BarLayout
import com.alforjadigital.ultimatekeys.style.FontChoice
import com.alforjadigital.ultimatekeys.style.PopupKind
import com.alforjadigital.ultimatekeys.style.PressAnimation
import com.alforjadigital.ultimatekeys.style.ShadowKind

/** Texts the renderer needs, resolved from resources by the composable. */
data class SurfaceLabels(
    val enter: Map<EnterKind, String>,
    val space: String,
    val symbols: String,
    val letters: String,
    val moreSymbols: String,
    /** True when [space] is the name of the active language: it is drawn small, in the hint colour. */
    val spaceIsLanguage: Boolean = false
)

/** Sizes in pixels. */
data class SurfaceDimens(
    val gapX: Float,
    val gapY: Float,
    val corner: Float,
    val borderWidth: Float,
    val elevation: Float,
    val labelSize: Float,
    val hintSize: Float,
    val previewHeight: Float
)

/** Draws the key surface with plain canvas calls: one pass, no per-key composables. */
class SurfaceRenderer(private val fonts: FontProvider = SystemFonts) {
    /** The case rules of the language being typed: the dotted capital I of Turkish. */
    var locale: java.util.Locale = java.util.Locale.ROOT

    /** Fades the pressed look of released keys; the surface reads [PressFade.animating]. */
    val fade = PressFade()

    private var loadedFont: FontChoice? = null
    private var loadedWeight = 0

    /** Height of a capital letter as a fraction of the text size, for the loaded font. */
    private var capHeight = DEFAULT_CAP_HEIGHT
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }

    fun draw(
        scope: DrawScope,
        geometry: KeyGeometry,
        state: KeyboardState,
        presses: List<PressView>,
        style: SurfaceStyle,
        labels: SurfaceLabels,
        dimens: SurfaceDimens,
        strip: StripState = StripState(),
        frameNanos: Long = 0L
    ) {
        if (style.font != loadedFont || style.fontWeight != loadedWeight) {
            text.typeface = fonts.typeface(style.font, style.fontWeight)
            loadedFont = style.font
            loadedWeight = style.fontWeight
            capHeight = capHeightOf(text)
        }
        scope.drawRect(style.background)
        drawStrip(scope, geometry, strip, style, dimens)
        val pressedKeys = presses.filter { it.mode != PressMode.GESTURE }.map { it.key }.toSet()
        if (style.pressAnimation != PressAnimation.NONE) fade.update(pressedKeys, frameNanos)
        geometry.keys.forEach { placed ->
            val level = if (placed in pressedKeys) 1f else fade.level(placed)
            drawKey(scope, placed, state, level, style, labels, dimens)
        }
        presses.forEach { press ->
            drawTrail(scope, press.trail, style, dimens)
            val chooser = press.chooser
            if (chooser != null) {
                drawChooser(scope, chooser, style, dimens)
            } else if (press.key.key is CharKey && press.mode == PressMode.NORMAL) {
                drawPreview(scope, press.key, state, style, dimens)
            }
        }
    }

    /** The line a gliding finger leaves: it thins and fades towards its oldest end. */
    private fun drawTrail(
        scope: DrawScope,
        trail: FloatArray,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        val points = trail.size / 2
        if (points < 2) return
        val width = dimens.labelSize * TRAIL_WIDTH
        for (i in 1 until points) {
            val age = i.toFloat() / points
            scope.drawLine(
                color = style.gestureTrail.copy(
                    alpha =
                        style.gestureTrail.alpha * (TRAIL_MIN_ALPHA + (1f - TRAIL_MIN_ALPHA) * age)
                ),
                start = Offset(trail[2 * i - 2], trail[2 * i - 1]),
                end = Offset(trail[2 * i], trail[2 * i + 1]),
                strokeWidth = width * (TRAIL_MIN_WIDTH + (1f - TRAIL_MIN_WIDTH) * age),
                cap = StrokeCap.Round
            )
        }
    }

    @Suppress("LongMethod")
    private fun drawStrip(
        scope: DrawScope,
        geometry: KeyGeometry,
        strip: StripState,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        if (geometry.top <= 0f) return
        val layout = StripLayout(
            geometry.width,
            geometry.top,
            strip.showToggle,
            strip.showMic,
            if (strip.showTools) STRIP_TOOLS else 0
        )
        if (strip.isPrivate) {
            scope.drawRect(
                style.privateTint.copy(alpha = PRIVATE_WASH),
                Offset.Zero,
                Size(geometry.width, geometry.top)
            )
        }
        drawStripButtons(scope, geometry, strip, layout, style)
        strip.marginMic?.let {
            KeyIcons.mic(scope, it.centerX, it.centerY, it.iconSize, style.hint)
        }
        val words = strip.words
        if (words.isEmpty()) return
        val cell = layout.cellWidth
        val list = style.barLayout == BarLayout.SCROLLING_LIST
        words.forEachIndexed { index, word ->
            val left = layout.toolsWidth + cell * index
            if (list) {
                val pad = geometry.top * PILL_PAD
                val height = geometry.top * PILL_HEIGHT
                scope.drawRoundRect(
                    style.barDivider.copy(alpha = PILL_ALPHA),
                    Offset(left + pad, (geometry.top - height) / 2f),
                    Size(cell - 2f * pad, height),
                    CornerRadius(height / 2f)
                )
            } else if (index > 0) {
                scope.drawLine(
                    style.barDivider,
                    Offset(left, geometry.top * DIVIDER_INSET),
                    Offset(left, geometry.top * (1f - DIVIDER_INSET)),
                    1f
                )
            }
            text.isFakeBoldText = (!list && index == 1) || style.barTextBold
            val baseline = geometry.top / 2f + dimens.labelSize * STRIP_BASELINE
            drawText(
                scope,
                word,
                left + cell / 2f,
                baseline,
                dimens.labelSize * STRIP_TEXT * style.barTextSizePercent / PERCENT,
                style.barText
            )
            text.isFakeBoldText = false
        }
    }

    /** The private-mode button on the left and the dictation button on the right of the bar. */
    private fun drawStripButtons(
        scope: DrawScope,
        geometry: KeyGeometry,
        strip: StripState,
        layout: StripLayout,
        style: SurfaceStyle
    ) {
        if (strip.showToggle) {
            val ink = if (strip.isPrivate) style.privateTint else style.hint
            KeyIcons.incognito(
                scope,
                layout.toggleWidth / 2f,
                geometry.top / 2f,
                geometry.top * TOGGLE_ICON,
                ink,
                strip.isPrivate
            )
        }
        if (strip.showTools) {
            val cy = geometry.top / 2f
            val size = geometry.top * TOGGLE_ICON
            val clipboardX = layout.toggleWidth + geometry.top / 2f
            KeyIcons.clipboard(scope, clipboardX, cy, size, style.hint)
            KeyIcons.smiley(scope, clipboardX + geometry.top, cy, size, style.hint)
        }
        if (strip.showMic) {
            KeyIcons.mic(
                scope,
                geometry.width - layout.micWidth / 2f,
                geometry.top / 2f,
                geometry.top * TOGGLE_ICON,
                style.hint
            )
        }
    }

    private fun drawKey(
        scope: DrawScope,
        placed: PlacedKey,
        state: KeyboardState,
        pressed: Float,
        style: SurfaceStyle,
        labels: SurfaceLabels,
        dimens: SurfaceDimens
    ) {
        val key = placed.key
        val isEnter = key is ActionKey && key.action == KeyAction.ENTER
        val fill = keyFill(key, pressed, style)
        val shrink = if (style.pressAnimation == PressAnimation.SCALE) {
            placed.height * PRESS_SHRINK * pressed
        } else {
            0f
        }
        val topLeft = Offset(placed.left + shrink, placed.top + shrink)
        val size = Size(placed.width - 2f * shrink, placed.height - 2f * shrink)
        val radius = CornerRadius(dimens.corner)
        drawShadow(scope, topLeft, size, radius, style, dimens)
        scope.drawRoundRect(color = fill, topLeft = topLeft, size = size, cornerRadius = radius)
        if (style.hasBorder) {
            scope.drawRoundRect(
                color = style.keyBorder,
                topLeft = topLeft,
                size = size,
                cornerRadius = radius,
                style = Stroke(width = dimens.borderWidth)
            )
        }
        val ink = if (isEnter) style.actionText else style.text
        when (key) {
            is CharKey -> drawCharKey(scope, placed, key, state, style, dimens)

            is ActionKey -> drawActionKey(
                scope,
                placed,
                key,
                state,
                ink,
                labels,
                dimens,
                style.hint
            )
        }
    }

    private fun keyFill(key: LayoutKey, pressed: Float, style: SurfaceStyle): Color {
        val base = when {
            key is ActionKey && key.action == KeyAction.ENTER -> style.actionKey
            key is ActionKey && key.action == KeyAction.SPACE -> style.spaceKey
            key is CharKey -> style.letterKey
            else -> style.functionKey
        }
        return if (style.pressAnimation ==
            PressAnimation.SCALE
        ) {
            base
        } else {
            lerp(base, style.pressed, pressed)
        }
    }

    private fun drawShadow(
        scope: DrawScope,
        topLeft: Offset,
        size: Size,
        radius: CornerRadius,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        when (style.shadow) {
            ShadowKind.NONE -> Unit

            ShadowKind.BOTTOM_EDGE -> scope.drawRoundRect(
                style.keyShadow,
                Offset(topLeft.x, topLeft.y + dimens.elevation),
                size,
                radius
            )

            ShadowKind.ELEVATION -> repeat(ELEVATION_LAYERS) { layer ->
                val spread = dimens.elevation * (layer + 1) / ELEVATION_LAYERS
                scope.drawRoundRect(
                    style.keyShadow.copy(alpha = style.keyShadow.alpha / (layer + 2)),
                    Offset(topLeft.x - spread / 2f, topLeft.y + spread / 2f),
                    Size(size.width + spread, size.height + spread),
                    CornerRadius(radius.x + spread / 2f)
                )
            }
        }
    }

    private fun drawCharKey(
        scope: DrawScope,
        placed: PlacedKey,
        key: CharKey,
        state: KeyboardState,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        val label = if (upperCase(state, style)) key.label.uppercase(locale) else key.label
        drawText(
            scope,
            label,
            placed.centerX,
            middle(capHeight, placed.top + placed.height / 2f, dimens.labelSize),
            dimens.labelSize,
            style.text
        )
        key.hint?.takeIf { style.showHints }?.let {
            drawText(
                scope,
                it,
                placed.right - dimens.hintSize,
                placed.top + dimens.hintSize * 1.2f,
                dimens.hintSize,
                style.hint
            )
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun drawActionKey(
        scope: DrawScope,
        placed: PlacedKey,
        key: ActionKey,
        state: KeyboardState,
        ink: Color,
        labels: SurfaceLabels,
        dimens: SurfaceDimens,
        hintInk: Color
    ) {
        val cx = placed.centerX
        val cy = placed.top + placed.height / 2f
        val unit = minOf(placed.height, placed.width) * ICON_SCALE
        val small = dimens.labelSize * SMALL_LABEL
        when (key.action) {
            KeyAction.SHIFT -> KeyIcons.shift(scope, cx, cy, unit, ink, state.shift)

            KeyAction.DELETE -> KeyIcons.backspace(scope, cx, cy, unit, ink)

            KeyAction.ENTER -> drawEnter(scope, placed, state.enterKind, ink, labels, dimens, unit)

            // A narrow space key, as on the number pads, has a drawing: no name fits there.
            KeyAction.SPACE -> if (key.label != null) {
                KeyIcons.space(scope, cx, cy, unit, ink)
            } else if (labels.spaceIsLanguage) {
                val size = fitted(labels.space, small, placed.width * SPACE_FIT)
                drawText(scope, labels.space, cx, middle(capHeight, cy, size), size, hintInk)
            } else {
                drawText(
                    scope,
                    labels.space,
                    cx,
                    middle(capHeight, cy, small),
                    small,
                    ink.copy(alpha = SPACE_ALPHA)
                )
            }

            KeyAction.GLOBE -> KeyIcons.globe(scope, cx, cy, unit, ink)

            KeyAction.EMOJI -> KeyIcons.smiley(scope, cx, cy, unit, ink)

            KeyAction.MIC -> KeyIcons.mic(scope, cx, cy, unit, ink)

            KeyAction.SWITCH_LETTERS -> drawText(
                scope,
                key.label ?: labels.letters,
                cx,
                middle(capHeight, cy, small),
                small,
                ink
            )

            KeyAction.SWITCH_SYMBOLS -> drawText(
                scope,
                key.label ?: labels.symbols,
                cx,
                middle(capHeight, cy, small),
                small,
                ink
            )

            KeyAction.SWITCH_SYMBOLS_2 -> drawText(
                scope,
                key.label ?: labels.moreSymbols,
                cx,
                middle(capHeight, cy, small),
                small,
                ink
            )
        }
    }

    private fun drawEnter(
        scope: DrawScope,
        placed: PlacedKey,
        kind: EnterKind,
        ink: Color,
        labels: SurfaceLabels,
        dimens: SurfaceDimens,
        unit: Float
    ) {
        val cx = placed.centerX
        val cy = placed.top + placed.height / 2f
        if (kind == EnterKind.ENTER) {
            val p = Path().apply {
                moveTo(cx + unit * 0.5f, cy - unit * 0.5f)
                lineTo(cx + unit * 0.5f, cy)
                lineTo(cx - unit * 0.5f, cy)
                moveTo(cx - unit * 0.1f, cy - unit * 0.4f)
                lineTo(cx - unit * 0.5f, cy)
                lineTo(cx - unit * 0.1f, cy + unit * 0.4f)
            }
            scope.drawPath(p, ink, style = Stroke(width = unit * STROKE))
        } else {
            val size = dimens.labelSize * SMALL_LABEL
            drawText(scope, labels.enter.getValue(kind), cx, middle(capHeight, cy, size), size, ink)
        }
    }

    private fun drawPreview(
        scope: DrawScope,
        placed: PlacedKey,
        state: KeyboardState,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        val key = placed.key as CharKey
        if (style.popupKind == PopupKind.NONE) return
        val label = if (upperCase(state, style)) key.label.uppercase(locale) else key.label
        val enlarged = style.popupKind == PopupKind.ENLARGED_KEY
        val h = if (enlarged) placed.height else dimens.previewHeight
        val w = if (enlarged) placed.width * ENLARGED_WIDEN else placed.width * PREVIEW_WIDEN
        val left = (placed.centerX - w / 2f).coerceAtLeast(0f)
        val top = (placed.top - h - dimens.gapY).coerceAtLeast(0f)
        scope.drawRoundRect(style.popup, Offset(left, top), Size(w, h), CornerRadius(dimens.corner))
        drawText(
            scope,
            label,
            left + w / 2f,
            middle(capHeight, top + h / 2f, dimens.labelSize * PREVIEW_TEXT),
            dimens.labelSize * PREVIEW_TEXT,
            style.popupText
        )
    }

    private fun drawChooser(
        scope: DrawScope,
        chooser: ChooserView,
        style: SurfaceStyle,
        dimens: SurfaceDimens
    ) {
        scope.drawRoundRect(
            style.popup,
            Offset(chooser.left, chooser.top),
            Size(chooser.right - chooser.left, chooser.cellHeight),
            CornerRadius(dimens.corner)
        )
        chooser.items.forEachIndexed { index, item ->
            val x = chooser.left + index * chooser.cellWidth
            if (index == chooser.selected) {
                scope.drawRoundRect(
                    style.popupSelected,
                    Offset(x + 2f, chooser.top + 2f),
                    Size(chooser.cellWidth - 4f, chooser.cellHeight - 4f),
                    CornerRadius(dimens.corner)
                )
            }
            val ink = if (index == chooser.selected) style.actionText else style.popupText
            val size = fitted(
                item,
                dimens.labelSize * chooser.textScale,
                chooser.cellWidth * MENU_FIT
            )
            drawText(
                scope,
                item,
                x + chooser.cellWidth / 2f,
                middle(capHeight, chooser.top + chooser.cellHeight / 2f, size),
                size,
                ink
            )
        }
    }

    /** [size], reduced when [value] would be wider than [maxWidth]. */
    private fun fitted(value: String, size: Float, maxWidth: Float): Float {
        text.textSize = size
        val width = text.measureText(value)
        return if (width > maxWidth && width > 0f) size * maxWidth / width else size
    }

    private fun upperCase(state: KeyboardState, style: SurfaceStyle): Boolean =
        state.page == com.alforjadigital.ultimatekeys.ime.logic.Page.LETTERS &&
            (style.alwaysUpper || state.shift != ShiftState.OFF)

    private fun drawText(
        scope: DrawScope,
        value: String,
        x: Float,
        baseline: Float,
        size: Float,
        color: Color
    ) {
        text.textSize = size
        text.color = color.toArgb()
        scope.drawIntoCanvas { it.nativeCanvas.drawText(value, x, baseline, text) }
    }

    private companion object {
        const val ICON_SCALE = 0.4f
        const val DIVIDER_ALPHA = 0.4f
        const val DIVIDER_INSET = 0.25f
        const val STRIP_TEXT = 0.9f
        const val STRIP_BASELINE = 0.35f
        const val SMALL_LABEL = 0.7f
        const val SPACE_ALPHA = 0.6f
        const val STROKE = 0.1f
        const val PREVIEW_WIDEN = 1.3f
        const val ENLARGED_WIDEN = 1.25f
        const val PRESS_SHRINK = 0.04f
        const val MENU_FIT = 0.9f
        const val SPACE_FIT = 0.85f
        const val ELEVATION_LAYERS = 3
        const val PERCENT = 100f
        const val PRIVATE_WASH = 0.14f
        const val TOGGLE_ICON = 0.5f
        const val STRIP_TOOLS = 2
        const val PILL_PAD = 0.12f
        const val PILL_HEIGHT = 0.68f
        const val PILL_ALPHA = 0.55f
        const val PREVIEW_TEXT = 1.3f
        const val TRAIL_WIDTH = 0.5f
        const val TRAIL_MIN_ALPHA = 0.15f
        const val TRAIL_MIN_WIDTH = 0.3f
    }
}

/** The baseline that puts the capitals of a [size] text on the middle line [cy], in any font. */
private fun middle(capHeight: Float, cy: Float, size: Float): Float = cy + size * capHeight / 2f

private const val CAP_PROBE_SIZE = 100f
private const val DEFAULT_CAP_HEIGHT = 0.7f

/** The height of a capital as a fraction of the text size, for the font [paint] holds. */
private fun capHeightOf(paint: Paint): Float {
    val bounds = android.graphics.Rect()
    paint.textSize = CAP_PROBE_SIZE
    paint.getTextBounds("H", 0, 1, bounds)
    return if (bounds.height() > 0) bounds.height() / CAP_PROBE_SIZE else DEFAULT_CAP_HEIGHT
}
