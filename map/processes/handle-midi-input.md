---
type: process
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
title: Handle MIDI input
description: MIDI messages from a bound controller input reach Bitwig actions, bound commands or the active view, then trigger a flush.
consumes: [../objects/surface/hardware-io.md, ../objects/surface/control-surface.md]
produces: [../objects/interaction/command.md, ../objects/daw/model.md]
---

# handle-midi-input

A MIDI message arrives on a controller input port, is matched to a bound hardware action or routed to the surface dispatcher, executes its command/view handler, and updates hardware state on the next flush.

## Input → Movement → Output

Bitwig delivers short MIDI messages to `MidiInputImpl`, whose callback is the surface's `handleMidi`. Bound button/knob proxies match CC/note messages through Bitwig action matchers and invoke commands (or continuous actions); unbound/other messages go through `handleMidi`'s status switch to the active view or a log/handler override. Commands mutate the DAW model through `IModel`, and the surface's scheduled `flush()` pushes resulting LED/display/control state.

## Why this shape

Most MIDI controls are bound through Bitwig's hardware action matchers instead of a manual `if (cc == ...)` dispatcher. That lets Bitwig's hardware layer handle button pressure/release, long-press timing and note input simultaneously. The raw `handleMidi` switch remains for messages the bind framework does not own (e.g. aftertouch to active view) and as documented fallback behavior. Pad note mapping for devices without a grid is applied at the note-input key-translation table, so translated notes go to the DAW directly.

## Steps

1. Setup creates MIDI access via `ISetupFactory.createMidiAccess()` → `MidiDeviceImpl`; `createInput(name, filters)` → `MidiInputImpl` and optionally creates a default note input from the names/filters. MPD32 creates `"MPD32 Pads"` with note-off/note-on/aftertouch filters. `src/main/java/de/mossgrabers/bitwig/framework/BitwigSetupFactory.java#createMidiAccess`; `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiDeviceImpl.java#createInput`; `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#MidiInputImpl`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createSurface`
2. The surface constructor registers `this::handleMidi` as the input's MIDI callback; `MidiInputImpl.setMidiCallback` installs it on Bitwig's `MidiIn`. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#AbstractControlSurface`; `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#setMidiCallback`
3. Controls bind through setup helpers (`addButton`, `addAbsoluteKnob`) to a command and/or MIDI input. `HwButtonImpl.bind(TriggerCommand)` attaches Bitwig actions for press/release; MIDI binding delegates through `rebind()` to `IMidiInput.bind`. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#addButton`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#addAbsoluteKnob`; `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java#bind`; `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java#rebind`
4. `MidiInputImpl.bind` creates CC absolute/action matchers or note velocity/off matchers and sets them on the Bitwig `HardwareButton` pressed/released actions. `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#bind`; `src/main/java/de/mossgrabers/framework/controller/hardware/AbstractHwInputControl.java#bind`
5. A bound button action invokes `AbstractHwButton.handleButtonPressed`, which sets `ButtonEvent.DOWN`, schedules long-press state checks, executes the command with `ButtonEvent.DOWN`, and notifies handlers; release sets `ButtonEvent.UP` and executes release behavior. `src/main/java/de/mossgrabers/framework/controller/hardware/AbstractHwButton.java#handleButtonPressed`; `src/main/java/de/mossgrabers/framework/controller/hardware/AbstractHwButton.java#handleButtonRelease`
6. Raw messages reaching `AbstractControlSurface.handleMidi` are switched by status nibble: note off/on, poly/channel aftertouch, CC, program change, pitchbend. Notes/CC/pitchbend are normally handled by the bind framework (base methods no-op/log); aftertouch routes to the active view. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleMidi`
7. Grid notes are routed to the active view (`onGridNote` / `onGridNoteLongPress`); for MPD32 pads there is no grid view, and `updatePadNoteMapping` calls `setKeyTranslationTable`, which updates the default note input's translation table so mapped notes reach the DAW. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleNoteOn`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#setKeyTranslationTable`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#updatePadNoteMapping`
8. Model mutations/state updates schedule a surface refresh: `flush()` increments an update counter and schedules `flushHandler` after 1 ms; `flushHardware()` flushes text displays, surface factory and continuous controls. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#flush`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#flushHardware`

## If you change this

- **Hits:** changing MIDI binding/matchers, `HwButtonImpl`/`AbstractHwButton` event handling or `AbstractControlSurface.handleMidi` affects every controller control; changing setup CC/channel constants or command wiring affects only that controller (MPD32 example); changing `MidiInputImpl` affects all MIDI ports.
- **Does not hit:** DAW model construction (`ModelImpl`) or bank/tree contracts, view/mode activation policy (`FeatureGroupManager`), hardware proxy creation/layout, or extension discovery metadata.

## Surfaces

| Surface | Role |
|---|---|
| Controller hardware | sends MIDI CC/notes/aftertouch/pitchbend to Bitwig port |
| Bitwig MIDI/hardware API (outside repo) | delivers callbacks and evaluates action matchers |
| Bound commands / active view | execute model actions or view handlers |
| Surface update cycle | flushes output state to display/light/control proxies |

## See

- Objects: [hardware-io](../objects/surface/hardware-io.md), [control-surface](../objects/surface/control-surface.md), [command](../objects/interaction/command.md), [model](../objects/daw/model.md)
- Source: `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java`
