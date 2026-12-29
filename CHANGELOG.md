<!--
SPDX-FileCopyrightText: 2026 UltimateKeys contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Changelog

All notable changes are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions follow [Semantic Versioning](https://semver.org).

## [Unreleased]

## [1.7.7] - 2026-12-29

### Changed
- New package name: `com.alforjadigital.ultimatekeys`. Android sees a new app: it installs next to the old one and does not take its data.

## [1.7.6] - 2026-12-27

### Fixed
- The number and phone keyboards are now a plain grid: digits together with the 0 under the 8, and one column on the right with a sign, space, delete and enter.

### Changed
- On the phone keyboard, hold + for - ( and ), hold * for a pause (,) and hold # for a wait (;).

## [1.7.5] - 2026-12-27

### Security
- With the phone locked, the keyboard is private: it does not show what you copied and does not learn.

### Fixed
- The incognito icon was always on the suggestion bar, so every app looked private. Now it shows only while private mode is on.

### Changed
- To turn private mode on by hand, hold the emoji or the language key and choose Private mode. Tap the icon to turn it off.

## [1.7.4] - 2026-12-26

### Changed
- The name under the icon follows the phone's language: Teclado in Spanish.

## [1.7.3] - 2026-12-26

### Changed
- New app icon, in the style of the other apps of the suite.

## [1.7.2] - 2026-12-26

### Changed
- The icon on the home screen now says Keyboard. The app keeps its full name, UltimateKeys, in the system settings and inside the app.

## [1.7.1] - 2026-12-25

### Fixed

- The bottom row no longer sits under the system bar with the hide keyboard and switch keyboard buttons when gesture navigation is on.

## [1.7.0] - 2026-11-29

### Changed

- New default bottom row: ?123, comma, emoji, a long space bar, period and enter. Hold the emoji key for settings, keyboards, languages and switching language; the previous rows stay available in the style editor.
- The dictation microphone now sits at the right of the suggestion bar instead of under the keys, where thumbs aiming at the bottom row set it off. Styles can still put it under the keys.
- Key presses vibrate with a short tick instead of a 12 ms buzz; the intensity setting still applies.

### Fixed

- Fast typing with two thumbs no longer swaps letters: keys come out in the order they were pressed.
- A finger that rolls just past the edge of its key keeps that key.
- A touch on the inner edge of a key beside the space bar types a space.
- The microphone ignores touches while you are typing, and a tap right after another one is less likely to be read as a glide.
- Autocorrection now takes neighbouring keys into account, so slips such as a letter typed one key over get corrected.

## [1.6.4] - 2026-11-23

### Changed

- A key you release now fades back to its normal look instead of snapping; pressing is still instant
- The long-press alternatives strip keeps the same margin from the screen edge as the keys

## [1.6.3] - 2026-11-23

### Changed

- The buttons in the emoji and clipboard panels now use the same corner as the keys, so the panels look like part of the keyboard; cards and rows keep the panel corner
- Key labels are centred on the capital height of the style's font, so they sit in the middle of the key with any font

## [1.6.2] - 2026-10-15

### Fixed

- The keyboard keeps the same height on every page (letters, symbols, number and phone pads), so the app behind it no longer resizes, scrolls or hides the field you are typing in each time you switch page

## [1.6.1] - 2026-10-15

### Fixed

- Typing accuracy: a tap whose finger drifts a little before lifting no longer types the neighbouring key; it keeps the key it landed on unless the finger really slides away

## [1.6.0] - 2026-10-14

### Added

- Backups: Settings > Backup exports your settings, your own styles (and the active one) and the words you added to the dictionary to a `.ukbackup` file, and restores them from one. A restore replaces the current settings and styles and adds the words you do not have yet; it never includes what the keyboard learned, the clipboard history, models or dictionaries.


## [1.5.1] - 2026-10-13

### Fixed

- The number and phone pads: every row now has the same height (they used to inherit the number-row and bottom-row heights of the letters), and the bottom row lines up with the columns above it.
- With the number row on, the first row of the symbols pages is no longer shortened like the number row.

## [1.5.0] - 2026-10-12

### Added

- Foldable phones: the keyboard height, margins, width, split and sideways settings (and the sideways microphone) are now kept separately for the unfolded and the cover screen, upright and sideways. The typing settings get a "Screen" selector on a foldable only; other phones are unchanged and a foldable starts with the values it already had.

## [1.4.0] - 2026-10-12

### Added

- Spanish: `¿` and `¡` on long press of the period (first in the list) and of `?` and `!` on the symbols page; `ª` and `º` on long press of `a` and `o`. The symbols page also offers « » „ “ ” on `"` and ‘ ’ ‚ ‹ › on `'`.

### Changed

- Sideways, the keys now use the whole width by default (like the system keyboard of the Pixel), with a 42 dp strip and rows about 40 dp tall. The sideways height and width settings go back to these new defaults.

### Fixed

- Sideways, the keyboard background now reaches under the camera cutout, so the gap at the left (white over a light app) is gone; the keys stay clear of the cutout.
- With the split keyboard on, the two halves now go to the edges of the screen when held sideways, instead of being pulled in by the width setting.

## [1.3.1] - 2026-10-11

### Changed

- Held sideways the keyboard is redesigned to be usable: a compact suggestion strip, the microphone inside it instead of a margin under the keys, no bottom margin, taller keys (70% by default) and a narrower block of keys (80% of the width by default, adjustable) instead of very wide, flat keys.
- The microphone has its own setting held sideways (Settings, Dictation): hidden by default, or in the suggestion strip. Upright it keeps the style's placement.
- The split keyboard can also be used "upright only" (off, sideways only, upright only, always).

## [1.3.0] - 2026-10-11

### Added

- A height of its own for the keyboard when the phone is held sideways (60% by default), and the keyboard never takes more than 60% of the screen height there, so the editor stays visible.
- Split keyboard: the keys in two halves with a free space in the middle, always or only when held sideways, with an adjustable gap (Settings, Typing). Off by default.

## [1.2.1] - 2026-10-11

### Changed

- The default bottom row has two keys on each side of the space bar, so the space bar is centered and wider; the emoji key sits next to enter. The previous row stays available in the style editor.

## [1.2.0] - 2026-10-11

### Added

- The default bottom row now has an emoji key next to the comma and the space bar (a new "full" arrangement in the style editor; the older ones are still available).
- The second symbols page has `<` and `>` on both sides of the space bar, `$` among the currencies and `§`; `(` and `)` offer `< [ {` and `> ] }` on long press, and `€` offers the other currencies on long press.

## [1.1.2] - 2026-10-10

### Fixed

- With suggestions on, editing a word that was already typed and pressing space no longer deletes part of it or inserts odd text.

## [1.1.1] - 2026-10-09

No change in how the keyboard works; this release only refreshes the build and the project housekeeping.

### Changed

- Dependency updates are proposed weekly and grouped by family (Kotlin, AndroidX, build tooling, test libraries, GitHub Actions); the whisper.cpp submodule is reviewed by hand.

## [1.1.0] - 2026-10-08

### Added

- Type in many languages, several at once. Settings > Typing > Languages lists 22 languages (24 with the regional variants English US and UK, Portuguese Brazil and Portugal): Spanish, English, French, German, Italian, Portuguese, Dutch, Polish, Czech, Danish, Norwegian Bokmal, Swedish, Finnish, Turkish, Romanian, Croatian, Slovenian, Serbian (Cyrillic), Lithuanian, Latvian, Russian and Greek, each with its own layout (AZERTY, QWERTZ, Turkish Q, Cyrillic, Greek, and Dvorak and Colemak for English) and a dictionary. Turn on up to six; suggestions, auto-correction, next-word prediction and gesture typing mix all of them with no switching, and the language key cycles through them.
- The space bar shows the language you are typing in (it can be turned off), and the menu of the language key has a Languages entry that opens the screen.

### Changed

- The letter layout setting moved into Settings > Typing > Languages, where each language with several layouts has its own choice. Spanish and English stay the default.
- Dictionaries are copied and built only for the languages that are turned on, in the background; each one takes a few seconds the first time it is enabled.
- Dictation and emoji search still understand Spanish and English only.

## [1.0.2] - 2026-10-08

### Changed

- The menu of the language key uses smaller words that always fit their cell.

## [1.0.1] - 2026-10-08

### Added

- Easier edge keys: a configurable side margin that keeps the keys off the screen edge (a touch in the margin still types the nearest key), an option to make the letters at the ends of each row wider, and the system back swipe no longer takes touches meant for the keys at the edges.


## [1.0.0] - 2026-10-08

First stable release. Everything below was introduced step by step in 0.1.0 to 0.9.2 and 1.0.0-rc.1; the full history is in those sections.

- A private, offline keyboard with Spanish and English layouts, suggestions, auto-correction and next-word prediction that mix both languages, and gesture typing.
- Nine built-in styles and a style editor with live preview, `.ukstyle` import, export and sharing, Material You colours and contrast warnings.
- Private mode, clipboard history with retention and pins, emoji with offline search, and offline dictation with Whisper (`full` bundles the Base model, `lite` downloads one).
- Redesigned settings, screen reader support, complete Spanish translation and an open-source licenses screen.

## [1.0.0-rc.1] - 2026-10-08

First release candidate of 1.0.0.

### Changed

- Dictation frees the speech model after two minutes without use, when the system is short of memory and when the keyboard stops, and loads it ahead of time while the microphone permission is requested.
- Store texts and the README describe the nine built-in styles and the current state of the app.

## [0.9.2] - 2026-10-08

### Added

- The microphone under the keys can also sit in the centre (Dictation settings, Microphone position: left, centre or right).


## [0.9.1] - 2026-10-08

### Changed

- The microphone under the keys now sits on the left by default, so it no longer overlaps the button Android shows to switch keyboards. Dictation settings has a Microphone position choice (left or right).


## [0.9.0] - 2026-10-08

### Added

- Two new styles: Dracula (the open Dracula palette) and OLED (pure black behind the keys). Both are always dark.
- The letter layout (Spanish or English QWERTY) can be chosen in Settings, Typing.

### Changed

- The app screens have a new look: grouped settings on rounded cards over a tinted page (following the system light and dark theme and the Material You colors), a large title that collapses into the top bar, and sliders, switches and choices with their value shown at the end of the row.
- The home screen is now a short list (Setup, Typing, Suggestions, Gestures, Feedback, Appearance, Dictation, Clipboard and emoji, Privacy, About) that opens one screen per area. The style editor opens one screen per group of controls, with the live keyboard preview always visible under the top bar. The style gallery has an Options menu per style.

### Fixed

- The settings title no longer sits under the status bar: every app screen now draws edge to edge and keeps its content clear of the status bar, the navigation bar and the on-screen keyboard.

## [0.8.1] - 2026-10-08

### Added

- Long-press the language key to open a small menu: Settings or the keyboard picker.
- A setting to turn the dictation microphone off (home screen settings and dictation settings); it then disappears from the keyboard.


## [0.8.0] - 2026-10-08

### Changed

- The dictation microphone now sits in the margin under the keys, at the right (the margin is at least 40 dp tall when it is shown), instead of replacing the period key. Styles can still put it in the suggestion bar or in the bottom row.

### Added

- Gesture typing: glide over the letters to type a word. A trail in the style's color follows the finger, the best word is typed with an automatic space, the other candidates sit in the suggestion bar (tap one to swap), and backspace removes the whole word. Works for Spanish and English together with no switching, offers your own dictionary words, and learns nothing in private mode. Settings: turn it on or off, show the trail, sensitivity. Styles gain a gesture trail color (style files move to schema version 2 and older files are upgraded automatically).
- The home screen shows the app version and build number.
- TalkBack and other screen readers can use the keyboard: every key, suggestion and bar button is announced and activated (explore by touch, double tap), shift says its state, enter says the editor action, long-press alternatives are in the actions menu, and the emoji, clipboard and dictation panels are fully labelled. Typing without a screen reader is unaffected.
- Open-source licenses screen on the home screen: every component, font, icon set, data set and library with its license, link and full license text (GPL-3.0, Apache-2.0, MIT, SIL OFL 1.1, Unicode).
- Dictation models: the `full` build ships the Base model (works offline from the first start, and the app still has no network permission at all); the `lite` build downloads Base or Small from a fixed, checksum-verified address (resumes after interruptions, Wi-Fi only by default, can be cancelled). Both builds can import a model file; files the app does not recognise are installed only after a warning.
- Model manager and dictation settings screens: install, delete and choose the model, dictation language (automatic, Spanish or English) and how long a pause ends the dictation. The voice panel's "Choose a model" button opens the manager. Spanish translation included.

### Changed

- App screens for accessibility: 48 dp touch targets, labelled sliders and switches that read their value, section headers that say whether they are open, buttons that name the style they act on, and an error message (not only a red outline) for invalid colors.
- Spanish translation audited; the build now fails when a string has no Spanish translation, or the placeholders differ.

## [0.7.0] - 2026-10-08

### Added

- Clipboard history: copied text is kept for 1 hour, 1 day, 7 days or forever (setting), up to a maximum number of clips, with pin, delete and clear all. The clipboard panel opens from the button in the suggestion bar. Nothing is saved in private mode, and clips that apps mark as sensitive are never saved.
- Emoji panel: categories, recent emoji, a preferred skin tone and offline search by name in English and Spanish (accents optional). It opens from the emoji key or the suggestion-bar button, and both panels follow the style's colors, corners and motion.

## [0.6.0] - 2026-10-08

### Added

- Offline dictation (core): a microphone key (bottom row or suggestion bar, as the style chooses) opens a voice panel with a listening animation and a level meter, stops by itself after a pause, then writes the text at the cursor as a single undo step with the right spacing and capital letters. Speech is recognised on the device by whisper.cpp, in Spanish or English (detected per phrase, or forced); sound is kept in memory only and nothing dictated is learned in private mode. The model is loaded from a local file for now; the model manager arrives in a later release.

## [0.5.0] - 2026-10-08

### Added

- Private mode: turns on by itself in incognito tabs and password fields, or by hand with the button at the left of the suggestion bar. While it is on nothing is learned (no history, no new words), the bar is tinted by the style and shows an icon. Setting: whether a manual switch-on ends when the keyboard closes.

## [0.4.0] - 2026-10-08

### Added

- Keyboard styles: seven original built-in styles (Ultimate, Soft, Flat, Outline, Classic, Midnight, Paper), each with light and dark colors, bundled open fonts and Material You colors. A style editor with a live preview, contrast warnings, duplicate and reset, plus import, export and sharing of `.ukstyle` files.
- Bottom-row arrangements and a suggestion-bar layout chosen by the style.

## [0.3.0] - 2026-10-08

### Changed

- New launcher icon: an adaptive icon with a keyboard glyph, plus a monochrome (themed) version.

### Added

- Bottom margin below the keys, adjustable in settings (0-48 dp), and the keyboard no longer draws under the system navigation bar.
- Suggestion strip with up to three words, auto-correction on space and punctuation (backspace right after restores what you typed) and next-word prediction. Both can be turned off in settings.

## [0.2.0] - 2026-10-07

The keyboard can now be used to type, without suggestions yet.

### Added

- The keyboard now types: Spanish and English QWERTY layouts (with `ñ`), two symbol pages, numeric and phone layouts, and an optional number row.
- Long-press accents and alternatives with slide-to-select; shift, caps lock and automatic capitalization; double space inserts a period.
- Delete key with accelerating repeat; drag left on delete to select text and release to remove it; drag or hold on the space bar to move the cursor.
- Editor actions on the Enter key (Go, Search, Send, Next, Done) matching the field.
- Settings: keyboard height, number row, long-press delay, vibration, key sound, auto-capitalization, double-space period and smart punctuation spacing.
- A setup screen that helps you enable and select the keyboard.

## [0.1.0] - 2026-10-07

First build of the project: an empty keyboard app with the full build, test and release pipeline. It cannot be used to type yet.

### Added

- Two builds: `full` (no network permission) and `lite`.

[Unreleased]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.5...HEAD
[1.7.5]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.4...v1.7.5
[1.7.4]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.3...v1.7.4
[1.7.3]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.2...v1.7.3
[1.7.2]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.1...v1.7.2
[1.7.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.7.0...v1.7.1
[1.7.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.6.4...v1.7.0
[1.6.4]: https://github.com/qtekfun/UltimateKeys/compare/v1.6.3...v1.6.4
[1.6.3]: https://github.com/qtekfun/UltimateKeys/compare/v1.6.2...v1.6.3
[1.6.2]: https://github.com/qtekfun/UltimateKeys/compare/v1.6.1...v1.6.2
[1.6.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.6.0...v1.6.1
[1.6.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.5.1...v1.6.0
[1.5.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.5.0...v1.5.1
[1.5.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.4.0...v1.5.0
[1.4.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.3.1...v1.4.0
[1.3.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.3.0...v1.3.1
[1.3.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.2.1...v1.3.0
[1.2.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.1.2...v1.2.0
[1.1.2]: https://github.com/qtekfun/UltimateKeys/compare/v1.1.1...v1.1.2
[1.1.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.0.2...v1.1.0
[1.0.2]: https://github.com/qtekfun/UltimateKeys/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/qtekfun/UltimateKeys/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/qtekfun/UltimateKeys/compare/v1.0.0-rc.1...v1.0.0
[1.0.0-rc.1]: https://github.com/qtekfun/UltimateKeys/compare/v0.9.2...v1.0.0-rc.1
[0.9.2]: https://github.com/qtekfun/UltimateKeys/compare/v0.9.1...v0.9.2
[0.9.1]: https://github.com/qtekfun/UltimateKeys/compare/v0.9.0...v0.9.1
[0.9.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.8.1...v0.9.0
[0.8.1]: https://github.com/qtekfun/UltimateKeys/compare/v0.8.0...v0.8.1
[0.8.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.7.0...v0.8.0
[0.7.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.6.0...v0.7.0
[0.6.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/qtekfun/UltimateKeys/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/qtekfun/UltimateKeys/releases/tag/v0.1.0
