// SPDX-FileCopyrightText: 2026 UltimateKeys contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatekeys.ime.surface

import com.alforjadigital.ultimatekeys.gesture.GestureCapture
import com.alforjadigital.ultimatekeys.gesture.GestureKeyboard
import com.alforjadigital.ultimatekeys.gesture.GestureSensitivity
import com.alforjadigital.ultimatekeys.ime.GLOBE_MENU_KEYBOARDS
import com.alforjadigital.ultimatekeys.ime.KeyboardController
import com.alforjadigital.ultimatekeys.ime.gesture.GestureSupport
import com.alforjadigital.ultimatekeys.ime.logic.Page
import com.alforjadigital.ultimatekeys.layouts.ActionKey
import com.alforjadigital.ultimatekeys.layouts.CharKey
import com.alforjadigital.ultimatekeys.layouts.KeyAction
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Pixel sizes the gestures depend on. */
data class GestureMetrics(
    val slop: Float,
    val dragStep: Float,
    val chooserMinCell: Float,
    val chooserHeight: Float,
    /** The least distance between the alternatives strip and the screen edge, like the key margin. */
    val chooserInset: Float = 0f,
    /** How far past its key a finger must slide before the neighbour takes the press. */
    val hysteresis: Float = 0f,
    /** Touches this close above the top row still belong to the keys, not to the suggestion bar. */
    val stripGuard: Float = 0f
)

/**
 * Interprets touches: multi-touch key presses, key slide correction, long-press alternatives with
 * slide-to-select, delete repeat and selection drag, spacebar cursor control. Main thread only.
 */
@Suppress("TooManyFunctions")
class SurfaceGestures(
    private val controller: KeyboardController,
    private val scope: CoroutineScope,
    private val clock: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
    private val publish: (List<PressView>) -> Unit
) {
    var geometry: KeyGeometry? = null
        set(value) {
            if (field !== value) gestureKeyboard = null
            field = value
        }
    private var gestureKeyboard: GestureKeyboard? = null

    /** Entries of the menu that opens on a long press of the language key; empty keeps the picker. */
    var globeMenu: List<String> = emptyList()

    /** Entries of the menu on a long press of the emoji key; empty leaves the key without one. */
    var emojiMenu: List<String> = emptyList()

    /** Whether the private-mode button sits at the left of the suggestion bar. */
    var stripToggleVisible = false
    var stripMicVisible = false

    /** The clipboard and emoji buttons are on the bar. */
    var stripToolsVisible = false
    var metrics = GestureMetrics(slop = 1f, dragStep = 1f, chooserMinCell = 1f, chooserHeight = 1f)

    private class Press(var key: PlacedKey, val downX: Float, val downY: Float) {
        /** The key under the finger when it landed: a tap that barely moves stays on it. */
        val downKey = key
        var lastX = downX
        var mode = PressMode.NORMAL
        var chooser: ChooserView? = null
        var longPressHandled = false
        var job: Job? = null
        var dragSteps = DragSteps(1f)
        var anchor = -1
        var selectionStepCount = 0

        /** Present while this touch may still turn into a gesture, or already has. */
        var capture: GestureCapture? = null

        fun cancelJob() {
            job?.cancel()
            job = null
        }
    }

    private val presses = LinkedHashMap<Long, Press>()
    private val stripPresses = HashMap<Long, Int>()
    private var lastTapAt: Long? = null

    /** The microphone button in the bottom margin, when there is one. */
    var marginMic: MarginMic? = null

    fun down(id: Long, x: Float, y: Float) {
        val geo = geometry ?: return
        if (downOutsideKeys(geo, id, x, y)) return
        // A finger gliding over the letters owns the keyboard until it lifts: other fingers are ignored.
        if (presses.values.any { it.mode == PressMode.GESTURE }) return
        val placed = geo.keyAt(x, y) ?: return
        val press = Press(placed, x, y)
        press.dragSteps = DragSteps(metrics.dragStep)
        if (gestureAllowed(placed)) {
            // Right after a tap a quick, slanted tap is far likelier than a glide.
            val caution = if (typedWithin(GESTURE_CAUTION_MS)) FAST_TYPING_FACTOR else 1f
            val unit = placed.width * caution * GestureSensitivity.startDistanceUnits(
                controller.settings.value.gestureSensitivity
            )
            press.capture = GestureCapture(unit).also { it.begin(x, y) }
        }
        presses[id] = press
        val action = (placed.key as? ActionKey)?.action
        controller.keyDown(action)
        when (val key = placed.key) {
            is CharKey -> scheduleLongPress(press) {
                if (key.alternatives.isNotEmpty()) openChooser(press, key)
            }

            is ActionKey -> startActionKey(press, key.action)
        }
        publishState()
    }

    /** The suggestion bar and the margin microphone. True when the touch is not for the keys. */
    private fun downOutsideKeys(geo: KeyGeometry, id: Long, x: Float, y: Float): Boolean {
        // In the middle of typing a touch near the microphone is a missed key, never a wish to dictate.
        val typing = presses.isNotEmpty() || typedWithin(MIC_GUARD_MS)
        if (!typing && marginMic?.contains(x, y) == true) {
            stripPresses[id] = MARGIN_MIC_SLOT
            return true
        }
        if (y >= geo.top - metrics.stripGuard) return false
        val slot = slotAt(x)
        if (!(typing && slot == MIC_SLOT)) stripPresses[id] = slot
        return true
    }

    /** A gesture can start only on a letter key of the letters page, with no other finger down. */
    private fun gestureAllowed(placed: PlacedKey): Boolean {
        val key = placed.key as? CharKey ?: return false
        return presses.isEmpty() && key.label.singleOrNull()?.isLetter() == true &&
            controller.settings.value.gestureTyping && controller.gesture.ready &&
            controller.logic.state.value.page == Page.LETTERS && !controller.panelOrDictationOpen
    }

    private fun startActionKey(press: Press, action: KeyAction) {
        when (action) {
            KeyAction.DELETE -> {
                controller.onAction(KeyAction.DELETE)
                press.job = scope.launch { repeatDelete() }
            }

            KeyAction.SPACE -> scheduleLongPress(press) { press.enterMode(PressMode.CURSOR) }

            KeyAction.GLOBE -> scheduleLongPress(press) {
                press.longPressHandled = true
                if (globeMenu.isEmpty()) {
                    controller.onGlobeMenu(GLOBE_MENU_KEYBOARDS)
                } else {
                    openMenu(
                        press,
                        globeMenu
                    )
                }
            }

            KeyAction.EMOJI -> if (emojiMenu.isNotEmpty()) {
                scheduleLongPress(press) { openMenu(press, emojiMenu) }
            }

            else -> Unit
        }
    }

    private suspend fun repeatDelete() {
        delay(KeyRepeat.INITIAL_DELAY_MS)
        var index = 0
        while (true) {
            repeat(KeyRepeat.charsPerTick(index)) { controller.onAction(KeyAction.DELETE) }
            delay(KeyRepeat.intervalMs(index))
            index++
        }
    }

    private fun scheduleLongPress(press: Press, action: () -> Unit) {
        press.cancelJob()
        press.job = scope.launch {
            delay(controller.settings.value.longPressDelayMs.toLong())
            action()
            publishState()
        }
    }

    private fun Press.enterMode(newMode: PressMode) {
        cancelJob()
        mode = newMode
        dragSteps = DragSteps(metrics.dragStep)
        anchor = controller.logic.cursor
        selectionStepCount = 0
    }

    private fun openChooser(press: Press, key: CharKey) = openMenu(press, key.alternatives)

    /** Pops a row of [items] above the pressed key; sliding onto one and lifting picks it. */
    private fun openMenu(press: Press, items: List<String>) {
        val geo = geometry ?: return
        val wide = if (press.key.key is ActionKey) MENU_CELL_FACTOR else 1f
        val cell = min(
            max(press.key.width, metrics.chooserMinCell * wide),
            geo.width / items.size
        )
        val total = cell * items.size
        val inset = metrics.chooserInset
        val left = (press.key.centerX - total / 2f).coerceIn(
            inset,
            max(inset, geo.width - total - inset)
        )
        val top = max(0f, press.key.top - metrics.chooserHeight - 2f)
        val scale = if (press.key.key is ActionKey) MENU_TEXT_SCALE else 1f
        press.chooser = ChooserView(
            items,
            left,
            top,
            cell,
            metrics.chooserHeight,
            selected = -1,
            textScale = scale
        )
        press.longPressHandled = true
        press.capture = null
    }

    fun move(id: Long, x: Float, y: Float) {
        val press = presses[id] ?: return
        val chooser = press.chooser
        val capture = press.capture
        if (capture != null && chooser == null && capture.add(x, y)) startGesture(press)
        when {
            press.mode == PressMode.GESTURE -> Unit

            chooser != null -> press.chooser = chooser.copy(selected = chooser.indexAt(x))

            press.mode == PressMode.CURSOR -> controller.logic.moveCursor(
                press.dragSteps.add(x - press.lastX)
            )

            press.mode == PressMode.DELETE_SELECT -> dragSelection(
                press,
                press.dragSteps.add(x - press.lastX)
            )

            else -> moveNormal(press, x, y)
        }
        press.lastX = x
        publishState()
    }

    /** The finger has gone far enough: the touch is a gesture, not a key press. */
    private fun startGesture(press: Press) {
        press.cancelJob()
        press.chooser = null
        press.longPressHandled = true
        press.mode = PressMode.GESTURE
    }

    private fun moveNormal(press: Press, x: Float, y: Float) {
        val key = press.key.key
        val travelled = x - press.downX
        when {
            key is ActionKey && key.action == KeyAction.SPACE && abs(travelled) > metrics.slop ->
                press.enterMode(PressMode.CURSOR)

            key is ActionKey && key.action == KeyAction.DELETE && travelled < -metrics.slop ->
                press.enterMode(PressMode.DELETE_SELECT)

            key is CharKey -> slideToNeighbour(press, x, y)
        }
    }

    /**
     * Lets a finger that landed slightly wrong slide onto the intended character key. A finger that
     * has moved less than the slop is still tapping: the jitter of a fast tap must not turn the key
     * it landed on into its neighbour, so it stays on (or goes back to) the key it landed on.
     */
    private fun slideToNeighbour(press: Press, x: Float, y: Float) {
        val dx = x - press.downX
        val dy = y - press.downY
        val tapping = dx * dx + dy * dy <= metrics.slop * metrics.slop
        val next = if (tapping) press.downKey else geometry?.keyAt(x, y) ?: return
        val nextKey = next.key
        if (next == press.key || nextKey !is CharKey) return
        // A finger that rolls just over the edge, or moves while the other thumb types, means its own key.
        val edge = metrics.hysteresis * metrics.hysteresis
        if (!tapping && (presses.size > 1 || press.key.distanceSquaredTo(x, y) < edge)) return
        press.key = next
        press.longPressHandled = false
        scheduleLongPress(press) {
            if (nextKey.alternatives.isNotEmpty()) openChooser(press, nextKey)
        }
    }

    private fun dragSelection(press: Press, steps: Int) {
        val logic = controller.logic
        if (steps < 0) {
            repeat(-steps) {
                press.selectionStepCount++
                val chars = if (press.selectionStepCount <=
                    CHAR_STEPS
                ) {
                    1
                } else {
                    max(1, logic.wordLengthBeforeCursor())
                }
                logic.extendSelectionLeft(chars, press.anchor)
            }
        } else if (steps > 0) {
            repeat(steps) {
                press.selectionStepCount = max(0, press.selectionStepCount - 1)
                logic.shrinkSelection(1, press.anchor)
            }
        }
    }

    private fun slotAt(x: Float): Int {
        val geo = geometry ?: return 0
        val strip = StripLayout(
            geo.width,
            geo.top,
            stripToggleVisible,
            stripMicVisible,
            if (stripToolsVisible) STRIP_TOOLS else 0
        )
        return when {
            strip.isToggle(x) -> TOGGLE_SLOT
            strip.isMic(x) -> MIC_SLOT
            strip.extraToolAt(x) == 0 -> CLIPBOARD_SLOT
            strip.extraToolAt(x) == 1 -> EMOJI_SLOT
            else -> strip.slotAt(x)
        }
    }

    private fun finishStripPress(slot: Int, x: Float) {
        val same = if (slot == MARGIN_MIC_SLOT) {
            x < 0f || marginMic?.containsX(x) == true
        } else {
            x < 0f || slotAt(x) == slot
        }
        if (!same) return
        when (slot) {
            MARGIN_MIC_SLOT, MIC_SLOT -> controller.onAction(KeyAction.MIC)
            TOGGLE_SLOT -> controller.togglePrivate()
            CLIPBOARD_SLOT -> controller.openClipboard()
            EMOJI_SLOT -> controller.onAction(KeyAction.EMOJI)
            else -> controller.onSuggestionTapped(slot)
        }
    }

    fun up(id: Long, x: Float = -1f) {
        val slot = stripPresses.remove(id)
        if (slot != null) {
            finishStripPress(slot, x)
            return
        }
        releaseOlderThan(id)
        val press = presses.remove(id) ?: return
        press.cancelJob()
        if (press.mode == PressMode.GESTURE) {
            if (finishGesture(press)) {
                publishState()
                return
            }
            slideOntoKey(press)
        }
        commit(press)
        publishState()
    }

    /**
     * Two thumbs overlap: the second often lifts before the first. The keys must come out in the order they
     * were pressed, so a finger that lifts first ends every older tap still held down.
     */
    private fun releaseOlderThan(id: Long) {
        if (id !in presses) return
        presses.keys.takeWhile { it != id }.forEach { older ->
            val press = presses.getValue(older)
            if (press.mode == PressMode.NORMAL && !press.longPressHandled) {
                presses.remove(older)
                press.cancelJob()
                commit(press)
            }
        }
    }

    private fun commit(press: Press) {
        val started = System.nanoTime()
        if (release(press)) {
            lastTapAt = clock()
            controller.recordLatency(System.nanoTime() - started)
        }
    }

    private fun typedWithin(millis: Long): Boolean =
        lastTapAt?.let { clock() - it < millis } == true

    fun cancel(id: Long) {
        stripPresses.remove(id)
        presses.remove(id)?.cancelJob()
        publishState()
    }

    fun cancelAll() {
        presses.values.forEach { it.cancelJob() }
        presses.clear()
        stripPresses.clear()
        publishState()
    }

    /** Decodes the finished gesture. False when the path was too short to be a word: a key press. */
    private fun finishGesture(press: Press): Boolean {
        val geo = geometry ?: return false
        val capture = press.capture ?: return false
        if (capture.length < GestureSensitivity.MIN_PATH_UNITS * press.key.width) return false
        val keyboard = gestureKeyboard ?: GestureSupport.keyboard(geo).also { gestureKeyboard = it }
        controller.onGesture(capture.points(), keyboard)
        return true
    }

    /** A short slide that turned into a gesture too early is the key under the finger when it lifts. */
    private fun slideOntoKey(press: Press) {
        val last = press.capture?.tail(1)?.takeIf { it.size == 2 } ?: return
        geometry?.keyAt(last[0], last[1])?.let { press.key = it }
        press.mode = PressMode.NORMAL
    }

    /** Applies the key on release. Returns true when text was committed to the editor. */
    private fun release(press: Press): Boolean {
        val chooser = press.chooser
        val key = press.key.key
        return when {
            chooser != null && key is ActionKey -> {
                controller.onGlobeMenu(chooser.selected)
                false
            }

            chooser != null -> {
                val choice = chooser.items.getOrNull(chooser.selected)
                controller.onText(choice ?: (key as CharKey).output)
                true
            }

            press.mode == PressMode.CURSOR -> false

            press.mode == PressMode.DELETE_SELECT -> {
                controller.logic.deleteSelection()
                true
            }

            press.longPressHandled && key is ActionKey -> false

            key is CharKey -> {
                controller.onText(key.output)
                true
            }

            key is ActionKey && key.action != KeyAction.DELETE -> {
                controller.onAction(key.action)
                key.action == KeyAction.SPACE || key.action == KeyAction.ENTER
            }

            else -> false
        }
    }

    private fun publishState() {
        val trail = controller.settings.value.gestureTrail
        publish(
            presses.values.map {
                val capture = it.capture
                val points = if (trail && it.mode == PressMode.GESTURE && capture != null) {
                    capture.tail(TRAIL_POINTS)
                } else {
                    EMPTY_TRAIL
                }
                PressView(it.key, it.mode, it.chooser, points)
            }
        )
    }

    private companion object {
        const val CHAR_STEPS = 5
        const val NANOS_PER_MILLI = 1_000_000L
        const val MIC_GUARD_MS = 900L
        const val GESTURE_CAUTION_MS = 350L
        const val FAST_TYPING_FACTOR = 1.8f
        const val TRAIL_POINTS = 48
        val EMPTY_TRAIL = FloatArray(0)
        const val TOGGLE_SLOT = -1
        const val MIC_SLOT = -2
        const val MARGIN_MIC_SLOT = -5
        const val MENU_CELL_FACTOR = 2.2f
        const val MENU_TEXT_SCALE = 0.55f
        const val CLIPBOARD_SLOT = -3
        const val EMOJI_SLOT = -4
        const val STRIP_TOOLS = 2
    }
}
