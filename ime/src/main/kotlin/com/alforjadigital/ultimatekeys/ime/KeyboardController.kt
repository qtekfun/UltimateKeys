// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime

import com.alforjadigital.ultimatekeys.clipboard.ClipStore
import com.alforjadigital.ultimatekeys.clipboard.ClipboardHistory
import com.alforjadigital.ultimatekeys.clipboard.ClipboardPolicy
import com.alforjadigital.ultimatekeys.clipboard.MemoryClipStore
import com.alforjadigital.ultimatekeys.clipboard.Retention
import com.alforjadigital.ultimatekeys.core.KeyboardSettings
import com.alforjadigital.ultimatekeys.core.SettingsRepository
import com.alforjadigital.ultimatekeys.emoji.EmojiCatalog
import com.alforjadigital.ultimatekeys.emoji.EmojiData
import com.alforjadigital.ultimatekeys.emoji.EmojiSearch
import com.alforjadigital.ultimatekeys.engine.NoopSuggestionEngine
import com.alforjadigital.ultimatekeys.engine.SuggestionEngine
import com.alforjadigital.ultimatekeys.gesture.GestureKeyboard
import com.alforjadigital.ultimatekeys.ime.gesture.GestureTyping
import com.alforjadigital.ultimatekeys.ime.logic.InputLogic
import com.alforjadigital.ultimatekeys.ime.logic.InputOptions
import com.alforjadigital.ultimatekeys.ime.logic.Page
import com.alforjadigital.ultimatekeys.ime.panels.PanelKind
import com.alforjadigital.ultimatekeys.ime.panels.PanelsController
import com.alforjadigital.ultimatekeys.ime.suggest.PrivacyGuardedEngine
import com.alforjadigital.ultimatekeys.ime.suggest.SuggestionController
import com.alforjadigital.ultimatekeys.ime.suggest.SuggestionState
import com.alforjadigital.ultimatekeys.ime.surface.LatencyTracker
import com.alforjadigital.ultimatekeys.ime.voice.DictationHost
import com.alforjadigital.ultimatekeys.layouts.BottomRow
import com.alforjadigital.ultimatekeys.layouts.KeyAction
import com.alforjadigital.ultimatekeys.layouts.KeyboardLayout
import com.alforjadigital.ultimatekeys.layouts.LayoutRepository
import com.alforjadigital.ultimatekeys.privacy.ManualDuration
import com.alforjadigital.ultimatekeys.privacy.PrivacyState
import com.alforjadigital.ultimatekeys.style.InMemoryStyleRepository
import com.alforjadigital.ultimatekeys.style.Presets
import com.alforjadigital.ultimatekeys.style.Style
import com.alforjadigital.ultimatekeys.style.StyleRepository
import com.alforjadigital.ultimatekeys.voice.DictationResult
import com.alforjadigital.ultimatekeys.voice.DictationState
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Positions in the menu of the language key. */
const val GLOBE_MENU_SETTINGS = 0
const val GLOBE_MENU_KEYBOARDS = 1
const val GLOBE_MENU_LANGUAGES = 2
const val GLOBE_MENU_PRIVATE = 3

/** Only in the emoji key's menu: the language key itself switches with a tap. */
const val GLOBE_MENU_NEXT_LANGUAGE = 4

/** Connects the surface, the typing logic, the settings and the feedback. Main thread only. */
class KeyboardController(
    val logic: InputLogic,
    private val repository: SettingsRepository,
    private val scope: CoroutineScope,
    private val feedback: Feedback?,
    private val engine: SuggestionEngine = NoopSuggestionEngine,
    private val suggestionDispatcher: CoroutineDispatcher = Dispatchers.Default.limitedParallelism(
        1
    ),
    private val logLatency: ((String) -> Unit)? = null,
    styles: StyleRepository = InMemoryStyleRepository(),
    /** Dictation; null hides the microphone key (no speech engine in this build). */
    val dictation: DictationHost? = null,
    clipStore: ClipStore = MemoryClipStore(),
    emojiLoader: suspend () -> EmojiData = {
        EmojiData(EmojiCatalog(emptyList()), EmojiSearch(emptyList()))
    },
    private val openSettings: () -> Unit = {},
    /** Opens the Languages screen of the app (a third entry of the language key's menu). */
    private val openLanguages: () -> Unit = {},
    private val showImePicker: () -> Unit
) {
    val settings: StateFlow<KeyboardSettings> =
        repository.settings.stateIn(scope, SharingStarted.Eagerly, KeyboardSettings())

    /** Whether typing is private right now; nothing is learned while it is. */
    val privacy = PrivacyState()

    /** The style the surface is drawn with; changes apply immediately. */
    val style: StateFlow<Style> =
        styles.active.stateIn(scope, SharingStarted.Eagerly, Presets.default)

    /** Optional keys that exist yet; the microphone appears once dictation is wired in. */
    val features: BottomRowFeatures
        get() = BottomRowFeatures(
            emoji = true,
            voice = dictation != null && settings.value.dictationEnabled
        )

    /** The clipboard history; nothing reaches it while typing is private. */
    val clipboard = ClipboardHistory(
        store = clipStore,
        policy = {
            val s = settings.value
            ClipboardPolicy(
                enabled = s.clipboardEnabled,
                retention = Retention.fromId(s.clipboardRetention),
                maxItems = s.clipboardMaxItems
            )
        },
        isPrivate = { privacy.isPrivate }
    )

    /** The emoji and clipboard panels. */
    val panels = PanelsController(
        scope = scope,
        settings = repository,
        currentSettings = { settings.value },
        history = clipboard,
        loadEmoji = emojiLoader,
        privacy = privacy.state,
        insert = { logic.insertVerbatim(it) }
    )
    val latency = LatencyTracker()
    val suggestions = SuggestionController(
        engine = PrivacyGuardedEngine(engine) { privacy.isPrivate },
        scope = scope,
        dispatcher = suggestionDispatcher,
        locale = { logic.locale },
        learningAllowed = { !privacy.isPrivate }
    )

    /** Gesture typing; it works once the word lists are installed into it (see [GestureTyping.install]). */
    val gesture = GestureTyping(engine)

    init {
        logic.suggestionHook = suggestions
        repository.settings.onEach(::apply).launchIn(scope)
    }

    private fun apply(s: KeyboardSettings) {
        privacy.manualDuration = if (s.privateModeEndsOnClose) {
            ManualDuration.UNTIL_KEYBOARD_CLOSES
        } else {
            ManualDuration.UNTIL_TURNED_OFF
        }
        logic.options = InputOptions(
            autoCapitalize = s.autoCapitalize,
            doubleSpacePeriod = s.doubleSpacePeriod,
            smartPunctuation = s.smartPunctuation,
            composeWords = s.showSuggestions,
            autoCorrect = s.autoCorrect && s.showSuggestions
        )
        logic.locale = Locale.forLanguageTag(LayoutRepository.load(s.letterLayoutId).locale ?: "en")
        gesture.setPrimary(s.activeLanguage.tag)
    }

    /** The keys of [page]; the letter and symbol pages follow the style's bottom row. */
    fun layoutFor(
        page: Page,
        settings: KeyboardSettings,
        style: Style = this.style.value,
        keys: BottomRowFeatures = features
    ): KeyboardLayout {
        val slots = BottomRowPlan.slots(style.bottomRow, keys)
        return when (page) {
            Page.LETTERS -> BottomRow.apply(
                LayoutRepository.pages(settings.letterLayoutId, settings.numberRow).letters,
                slots
            )

            Page.SYMBOLS_1 -> BottomRow.apply(LayoutRepository.load("symbols_1"), slots)

            Page.SYMBOLS_2 -> BottomRow.withAngleBrackets(
                BottomRow.apply(LayoutRepository.load("symbols_2"), slots)
            )

            Page.NUMERIC -> LayoutRepository.load("numeric")

            Page.PHONE -> LayoutRepository.load("phone")
        }
    }

    fun keyDown(action: KeyAction?) {
        val s = settings.value
        feedback?.keyDown(action, s.hapticIntensity, s.soundVolume)
    }

    fun recordLatency(nanos: Long) {
        latency.record(nanos)
        val log = logLatency ?: return
        if (latency.size() % LOG_EVERY == 0) {
            log(
                "key-to-commit p50=${latency.percentileMs(
                    P50
                )}ms p95=${latency.percentileMs(P95)}ms n=${latency.size()}"
            )
        }
    }

    fun onText(text: String) = logic.onText(text)

    fun onAction(action: KeyAction) {
        when (action) {
            KeyAction.SHIFT -> logic.onShiftTap()

            KeyAction.DELETE -> logic.onDelete()

            KeyAction.ENTER -> logic.onEnter()

            KeyAction.SPACE -> logic.onSpace()

            KeyAction.GLOBE -> cycleLayout()

            KeyAction.SWITCH_LETTERS -> logic.showPage(Page.LETTERS)

            KeyAction.SWITCH_SYMBOLS -> logic.showPage(Page.SYMBOLS_1)

            KeyAction.SWITCH_SYMBOLS_2 -> logic.showPage(Page.SYMBOLS_2)

            KeyAction.MIC -> if (features.voice) {
                panels.close()
                dictation?.open()
            }

            KeyAction.EMOJI -> openPanel(PanelKind.EMOJI)
        }
    }

    /** Dictated text arrives: insert it as one edit; nothing is learned while private. */
    fun onDictationResult(result: DictationResult) {
        logic.insertDictation(result.text, result.language, learn = !privacy.isPrivate)
    }

    /** The keyboard is going away: a running dictation must not keep the microphone. */
    fun onKeyboardHidden() = dictation?.cancel()

    /** A tap on slot [index] of the suggestion strip. */
    fun onSuggestionTapped(index: Int) {
        val state = suggestions.state.value
        val word = state.slots.getOrNull(index).orEmpty()
        if (word.isEmpty()) return
        if (state.gesture && logic.canReplaceGestureWord) {
            // The strip offers alternatives to the word just glided: the centre one is already typed.
            if (index != SuggestionState.BEST) {
                logic.replaceGestureWord(word, state.slots.filter { it.isNotEmpty() && it != word })
            }
            return
        }
        logic.commitWithAutoSpace(word)
    }

    /**
     * A finger glided over the letters along [path] (pixels of [keyboard], interleaved x and y). Decodes
     * off the main thread and then types the best word, offering the others in the strip.
     */
    fun onGesture(path: FloatArray, keyboard: GestureKeyboard) {
        if (!gesture.ready) return
        val context = logic.contextText()
        val locale = logic.locale
        val lifted = System.nanoTime()
        scope.launch {
            val words = withContext(suggestionDispatcher) {
                gesture.decode(path, keyboard, context, locale)
            }
            logLatency?.invoke(
                "gesture lift-to-candidates ${(System.nanoTime() - lifted) / NANOS_PER_MS}ms " +
                    "points=${path.size / 2}"
            )
            if (words.isNotEmpty()) {
                logic.commitGestureWord(words.first(), words.drop(1).take(ALTERNATIVES))
            }
        }
    }

    /** The clipboard button in the suggestion bar. */
    fun openClipboard() = openPanel(PanelKind.CLIPBOARD)

    /** True while the emoji or clipboard panel or a dictation replaces the keys: no gestures then. */
    val panelOrDictationOpen: Boolean
        get() = panels.kind.value != PanelKind.NONE ||
            (dictation != null && dictation.state.value != DictationState.Idle)

    /** Panels are exclusive: opening one ends a running dictation. */
    private fun openPanel(kind: PanelKind) {
        dictation?.cancel()
        panels.open(kind)
    }

    /** The private-mode entry of the long-press menu, and the button that shows while it is on. */
    fun togglePrivate() = privacy.toggleManual()

    /** The entries of the menu that opens on a long press of the language key, in order. */
    fun onGlobeMenu(index: Int) {
        when (index) {
            GLOBE_MENU_SETTINGS -> openSettings()
            GLOBE_MENU_KEYBOARDS -> showImePicker()
            GLOBE_MENU_LANGUAGES -> openLanguages()
            GLOBE_MENU_PRIVATE -> togglePrivate()
            GLOBE_MENU_NEXT_LANGUAGE -> cycleLayout()
        }
    }

    /** The language key: moves to the next enabled language (and its layout), wrapping around. */
    private fun cycleLayout() {
        scope.launch {
            repository.update { it.copy(letterLayoutId = it.layoutOf(it.nextLanguage())) }
        }
    }

    private companion object {
        const val LOG_EVERY = 20
        const val ALTERNATIVES = 4
        const val NANOS_PER_MS = 1_000_000L
        const val P50 = 50.0
        const val P95 = 95.0
    }
}
