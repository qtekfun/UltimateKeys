# 0024. Typing accuracy: key order, touch areas, spatial correction and the default bottom row

## Context

Typing on a narrow screen was unreliable: letters swapped when two thumbs overlapped, periods typed instead of spaces, dictation opening by accident, and slips that autocorrection did not fix.

## Decision

- A finger that lifts commits every older tap still held, so text follows the order of the presses.
- A press moves to a neighbour only after sliding clearly past its key.
- The space bar's touch area reaches into the keys beside it.
- The engine is given the centre of each typed letter's key; without coordinates it ignores neighbouring keys. Real touch points are a possible later step.
- The default bottom row is ?123, comma, emoji, space, period, enter. The emoji key's long press holds the language menu.
- The microphone defaults to the suggestion bar, and ignores touches right after typing.
- Haptics use the device's tick primitive, falling back to the predefined tick.

## Consequences

The keys sit lower on screen than with the microphone margin; the bottom margin setting raises them. Styles that chose a row or a microphone place keep it. The constants (slide distance, space reach, guard times) are guesses to be tuned on real devices.
