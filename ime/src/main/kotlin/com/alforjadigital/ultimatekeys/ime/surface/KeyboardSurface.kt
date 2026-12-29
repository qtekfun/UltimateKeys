// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatekeys.core.KeyboardSettings
import com.alforjadigital.ultimatekeys.ime.KeyboardController
import com.alforjadigital.ultimatekeys.ime.R
import com.alforjadigital.ultimatekeys.ime.logic.EnterKind
import com.alforjadigital.ultimatekeys.ime.logic.Page
import com.alforjadigital.ultimatekeys.ime.panels.PanelHost
import com.alforjadigital.ultimatekeys.ime.panels.PanelKind
import com.alforjadigital.ultimatekeys.ime.panels.PanelTheme
import com.alforjadigital.ultimatekeys.ime.voice.VoicePanel
import com.alforjadigital.ultimatekeys.languages.LanguageCatalog
import com.alforjadigital.ultimatekeys.style.MicPlacement
import com.alforjadigital.ultimatekeys.style.PanelTransition
import com.alforjadigital.ultimatekeys.style.ToolIcons
import com.alforjadigital.ultimatekeys.voice.DictationState
import kotlinx.coroutines.flow.MutableStateFlow

/** The keyboard: a strip reserved for suggestions (Phase 2) above a single-canvas key grid. */
@Composable
fun KeyboardSurface(controller: KeyboardController, modifier: Modifier = Modifier) {
    val state by controller.logic.state.collectAsState()
    val strip by controller.suggestions.state.collectAsState()
    val settings by controller.settings.collectAsState()
    val privacy by controller.privacy.state.collectAsState()
    val density = LocalDensity.current
    val chosenStyle by controller.style.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val configuration = LocalConfiguration.current

    // The keyboard window is not the app window, so its own container size says nothing about the screen.
    @Suppress("ConfigurationScreenWidthHeight")
    val screenHeightDp = configuration.screenHeightDp
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeStyle =
        remember(chosenStyle, landscape) { SidewaysSpec.styleFor(chosenStyle, landscape) }
    val sizing = SidewaysSpec.sizing(settings, landscape)
    val context = LocalContext.current
    val tones = remember(context) { ToneSource.fromContext(context) }
    val style = remember(activeStyle, systemDark, tones) {
        SurfaceStyle.resolve(activeStyle, systemDark, tones)
    }
    val labels = rememberLabels(
        languageName = settings.activeLanguage.spaceName.takeIf { settings.showLanguageOnSpace }
    )
    val description = stringResource(R.string.keyboard_description)
    val privateOn = stringResource(R.string.private_mode_on)
    val privateAction = stringResource(R.string.private_mode_toggle)
    val globeMenu = listOf(
        stringResource(R.string.globe_menu_settings),
        stringResource(R.string.globe_menu_keyboards),
        stringResource(R.string.globe_menu_languages),
        stringResource(R.string.private_mode_name)
    )
    val screenReader = rememberAccessibilityActive()
    val panelKind by controller.panels.kind.collectAsState()

    // Held sideways the microphone has its own setting (hidden by default).
    val keyFeatures = SidewaysSpec.featuresFor(controller.features, settings, landscape)
    val layout =
        remember(
            state.page,
            settings.letterLayoutId,
            settings.numberRow,
            activeStyle.bottomRow,
            keyFeatures
        ) {
            controller.layoutFor(state.page, settings, activeStyle, keyFeatures)
        }
    var widthPx by remember { mutableFloatStateOf(0f) }
    var presses by remember { mutableStateOf(emptyList<PressView>()) }

    // Only the letters page has a number row, and the number and phone pads have rows of one height.
    val numberRow = SurfaceSpec.showsNumberRow(settings.numberRow, state.page)
    val uniformRows = SurfaceSpec.hasUniformRows(state.page)
    val micInMargin = SurfaceSpec.micInMargin(keyFeatures.voice, activeStyle)
    // Sideways the screen has little height: the keyboard has its own height and never covers most of it.
    // The window keeps the height of the letters page on every page, so the app behind it does not resize
    // each time the page changes.
    val lettersRows = remember(
        settings.letterLayoutId,
        settings.numberRow,
        activeStyle.bottomRow,
        keyFeatures
    ) {
        controller.layoutFor(Page.LETTERS, settings, activeStyle, keyFeatures).rows.size
    }
    val lettersPercent = SidewaysSpec.effectiveHeightPercent(
        rows = lettersRows,
        style = activeStyle,
        settings = sizing,
        micInMargin = micInMargin,
        screen = SidewaysSpec.Screen(landscape, screenHeightDp),
        numberRow = settings.numberRow,
        uniform = false
    )
    val heightPercent = SurfaceSpec.matchedHeightPercent(
        activeStyle,
        SurfaceSpec.PageShape(lettersRows, settings.numberRow),
        lettersPercent,
        SurfaceSpec.PageShape(layout.rows.size, numberRow, uniformRows)
    )
    val splitGapPx = SidewaysSpec.splitGapPx(settings, landscape, state.page, widthPx)
    val extraSidePx = SidewaysSpec.extraSidePx(
        widthPx,
        landscape,
        settings.landscapeWidthPercent,
        splitGapPx
    )
    val rowDp = SurfaceSpec.rowDp(heightPercent)
    val dimens = with(density) {
        SurfaceDimens(
            gapX = style.gapXDp.dp.toPx(),
            gapY = style.gapYDp.dp.toPx(),
            corner = style.cornerDp.dp.toPx(),
            borderWidth = style.borderWidthDp.dp.toPx(),
            elevation = style.elevationDp.dp.toPx(),
            labelSize = (rowDp * LABEL_RATIO * style.labelSizePercent / PERCENT).dp.toPx(),
            hintSize = 10.dp.toPx(),
            previewHeight = (rowDp * PREVIEW_RATIO).dp.toPx()
        )
    }
    val geometry =
        remember(
            layout,
            widthPx,
            heightPercent,
            numberRow,
            uniformRows,
            activeStyle,
            density,
            settings.sideMarginDp,
            settings.edgeKeyBoostPercent,
            splitGapPx,
            extraSidePx
        ) {
            SurfaceSpec.geometry(
                layout,
                widthPx,
                density.density,
                heightPercent,
                activeStyle,
                numberRow,
                settings.sideMarginDp,
                settings.edgeKeyBoostPercent,
                splitGapPx,
                extraSidePx,
                uniformRows
            )
        }

    val showToggle = PrivateButton.isShown(activeStyle, privacy.isPrivate)
    val showMic = keyFeatures.voice &&
        activeStyle.bottomRow.micPlacement == MicPlacement.SUGGESTION_BAR
    val dictation = controller.dictation
    val dictationState by (dictation?.state ?: IdleDictation).collectAsState()
    val dictating = dictation != null && dictationState != DictationState.Idle
    val showTools = activeStyle.suggestionBar.toolIcons == ToolIcons.SHOWN
    val scope = rememberCoroutineScope()
    val gestures = remember(controller) { SurfaceGestures(controller, scope) { presses = it } }
    gestures.geometry = geometry
    gestures.stripToggleVisible = showToggle
    gestures.stripMicVisible = showMic
    gestures.stripToolsVisible = showTools
    gestures.metrics = with(density) {
        GestureMetrics(
            slop = 12.dp.toPx(),
            dragStep = 14.dp.toPx(),
            chooserMinCell = 44.dp.toPx(),
            chooserHeight = (rowDp * PREVIEW_RATIO).dp.toPx(),
            chooserInset = 6.dp.toPx(),
            hysteresis = 8.dp.toPx(),
            stripGuard = 4.dp.toPx()
        )
    }
    DisposableEffect(layout) { onDispose { gestures.cancelAll() } }
    // Fingers still down on the keys must not type into the panel that replaces them.
    LaunchedEffect(dictating) { gestures.cancelAll() }

    val fonts = remember(context) { FontCatalog(context.assets) }
    val renderer = remember(fonts) { SurfaceRenderer(fonts) }
    val frameNanos = rememberFadeClock(presses, renderer.fade)
    val panelTheme = remember(activeStyle, systemDark, tones, fonts, rowDp) {
        PanelTheme.resolve(activeStyle, systemDark, tones, fonts, rowDp)
    }
    val keysHeightDp = SurfaceSpec.totalHeightDp(
        layout.rows.size,
        heightPercent,
        sizing.bottomMarginDp,
        activeStyle,
        numberRow,
        micInMargin,
        uniformRows
    )
    val marginMic = MarginMic.forSurface(
        micInMargin,
        widthPx,
        geometry.top + geometry.height,
        keysHeightDp * density.density,
        MicSide.of(settings.dictationMicSide)
    )
    gestures.marginMic = marginMic
    gestures.globeMenu = globeMenu
    // Without a language key in the row, the emoji key's menu also switches language.
    val nextLanguage = LanguageCatalog.find(settings.nextLanguage())?.spaceName
        ?.takeIf { settings.enabledLanguages.size > 1 }
    gestures.emojiMenu = globeMenu + listOfNotNull(nextLanguage)
    // The system bar area below the keys carries the keyboard's own background, like a margin.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(style.background)
            .windowInsetsPadding(KeyboardInsets.current())
            .displayCutoutPadding()
    ) {
        val totalHeight = keysHeightDp.dp
        val fadeMs = if (activeStyle.motion.transition == PanelTransition.NONE) {
            0
        } else {
            activeStyle.motion.durationMs
        }
        Crossfade(
            targetState = dictating,
            animationSpec = tween(fadeMs),
            label = "panel"
        ) { panel ->
            if (panel && dictation != null) {
                VoicePanel(
                    host = dictation,
                    style = activeStyle,
                    isPrivate = privacy.isPrivate,
                    modifier = Modifier.height(totalHeight)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(totalHeight)
                        .onSizeChanged { widthPx = it.width.toFloat() }
                        // With a screen reader the virtual key nodes replace the canvas's own.
                        .keyboardSemantics(
                            hidden = screenReader || panelKind != PanelKind.NONE,
                            description = description,
                            privateState = privateOn.takeIf { privacy.isPrivate },
                            toggle = privateAction.takeIf { controller.privacy.canToggle },
                            onToggle = controller::togglePrivate
                        )
                        // Keep the system back swipe from taking touches meant for the edge keys.
                        .systemGestureExclusion()
                        .pointerInput(gestures) { trackPointers(gestures) }
                ) {
                    renderer.draw(
                        this,
                        geometry,
                        state,
                        presses,
                        style,
                        labels,
                        dimens,
                        StripState(
                            strip.slots,
                            privacy.isPrivate,
                            showToggle,
                            showMic,
                            showTools,
                            marginMic
                        ),
                        frameNanos
                    )
                }
            }
        }
        if (screenReader && !dictating && panelKind == PanelKind.NONE) {
            KeyboardAccessibilityOverlay(
                controller = controller,
                geometry = geometry,
                state = state,
                strip = A11yStrip(
                    suggestions = strip,
                    toggle = showToggle,
                    privateOn = privacy.isPrivate,
                    canTogglePrivate = controller.privacy.canToggle,
                    mic = showMic,
                    tools = showTools,
                    marginMic = marginMic
                ),
                modifier = Modifier.fillMaxWidth().height(totalHeight)
            )
        }
        PanelHost(controller, panelTheme, keysHeightDp - sizing.bottomMarginDp)
    }
}

/** A frame clock that only runs while a released key is still fading back, so an idle keyboard draws nothing. */
@Composable
private fun rememberFadeClock(presses: List<PressView>, fade: PressFade): Long {
    var frameNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(presses) {
        var frames = 0
        while (frames < FADE_START_FRAMES || fade.animating) {
            frameNanos = withFrameNanos { it }
            frames++
        }
    }
    return frameNanos
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.trackPointers(
    gestures: SurfaceGestures
) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            event.changes.forEach { change ->
                val id = change.id.value
                when {
                    change.changedToDown() -> gestures.down(
                        id,
                        change.position.x,
                        change.position.y
                    )

                    change.changedToUp() -> gestures.up(id, change.position.x)

                    change.pressed -> gestures.move(id, change.position.x, change.position.y)
                }
                change.consume()
            }
        }
    }
}

@Composable
private fun rememberLabels(languageName: String?): SurfaceLabels {
    val enter = mapOf(
        EnterKind.ENTER to stringResource(R.string.key_enter),
        EnterKind.GO to stringResource(R.string.key_go),
        EnterKind.SEARCH to stringResource(R.string.key_search),
        EnterKind.SEND to stringResource(R.string.key_send),
        EnterKind.NEXT to stringResource(R.string.key_next),
        EnterKind.DONE to stringResource(R.string.key_done),
        EnterKind.PREVIOUS to stringResource(R.string.key_previous)
    )
    return SurfaceLabels(
        enter = enter,
        space = languageName ?: stringResource(R.string.key_space),
        spaceIsLanguage = languageName != null,
        symbols = "?123",
        letters = "ABC",
        moreSymbols = "=\\<"
    )
}

private val IdleDictation = MutableStateFlow<DictationState>(DictationState.Idle)

private const val LABEL_RATIO = 0.4f
private const val PERCENT = 100f
private const val FADE_START_FRAMES = 2
private const val PREVIEW_RATIO = 1.0f
