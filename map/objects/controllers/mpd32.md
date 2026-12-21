---
type: object
cluster: controllers
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java
title: Akai MPD32 (worked example)
description: Minimal hard-wired Akai MPD32 controller: CC knobs/buttons/transport, pad note translation and drum-pad window scrolling, no views/modes/LEDs/displays.
---

# Akai MPD32 (worked example)

The Akai MPD32 support package is the minimal hard-wired controller example: fixed CC bindings, one MIDI input with pad-note translation, no modes, no views, no displays and no color output. Mapped as **live** on branch `feat/mpd32`: its files are present and its SPI entry in `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition` wires it through the same framework path as other controllers.

## Why this shape

The MPD32 sends fixed CCs on one channel and notes for its pads, with transport buttons on a different channel. Its setup therefore binds knobs/buttons directly to model parameters or trigger commands instead of using modes/views, and maps pad bank A through a key-translation table on the note input instead of creating a pad grid. Transport commands act on `ButtonEvent.DOWN` because the device does not reliably send release events. This is the low-complexity end of the framework: everything a controller needs is still represented by definition, extension definition, setup, surface and configuration.

## Shape

- **Registration:** SPI entry; Bitwig extension definition constructs `MPD32ControllerDefinition` and returns `MPD32ControllerSetup` with `HostImpl`/`BitwigSetupFactory`/settings UI. `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition`; `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#MPD32ControllerExtensionDefinition`; `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#getControllerSetup`
- **Definition:** UUID `4716CA4E-D505-41BC-8AB6-8A5D8CB718D3`, model `MPD32`, vendor `Akai`, 1 in / 1 out; discovery name `Akai MPD32 Port 1` with Linux variants. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerDefinition.java`
- **Configuration:** only exclude-deactivated-items globally and note-repeat on document state, with the note-repeat octave range pinned to `0` so the MPD32 repeats the held pitch without adding an octave-up arpeggio note. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32Configuration.java#init`
- **Setup construction and model:** uses `TwosComplementValueChanger(128, 1)`, an all-black `ColorManager` with off/on/hi mapped to index 0, and a config; model declares full flat track list, 8 tracks, 5 sends, 8 params, 8 param pages, 16 drum pad layers. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#MPD32ControllerSetup`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#MIDI_CHANNEL`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createModel`
- **Surface and input:** creates MIDI input `"MPD32 Pads"` filtered to note-off/note-on plus poly/channel aftertouch; surface uses no output, no pad grid and 800×300 logical size; pad bank A notes 48–63 map to 36–51 (offset -12). `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#MPD32ControlSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#updatePadNoteMapping`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#setKeyTranslationTable`
- **CC layout:** setup uses MIDI channel 15 (0-based) for controls and channel 0 for transport; surface constants: 8 knobs CC 0–7, 8 buttons CC 8–15, 8 rotary knobs CC 16–23, stop/play/record CC 117/118/119, left/right CC 115/116, transport channel 0, 16 pads. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#MIDI_CHANNEL`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#KNOB_1_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#BUTTON_1_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#ROTARY_KNOB_1_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#STOP_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#PLAY_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#RECORD_CC`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#TRANSPORT_CHANNEL`
- **Pad/drum behavior:** observers register note-repeat (plain repetition; octave range pinned to `0`; pressure-to-velocity enabled at startup) and cursor-device `hasDrumPads`; `updatePadMapping` toggles drum mode and scrolls/indicates drum pad bank starting at note; faders 1-7 rebind on drum-device/drum-pad selection and Shift changes; triggered pads select the corresponding drum pad in the current window; `scrollDrumPads` sets indication and scrolls; left/right buttons select previous/next device with Shift, otherwise shift octave or drum window. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createObservers`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#updatePadMapping`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#scrollDrumPads`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#handleLeftRightButton`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#startup`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#handlePadTrigger`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#handleNoteOn`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#translateNote`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32Configuration.java#init`
- **Trigger commands:** buttons 1–7 set note-repeat rates, button 8 is SHIFT with `NopCommand`; stop toggles note repeat, pins the arpeggiator octave range to plain repetition and enables pressure-to-velocity on toggle (Shift toggles selected device enabled); play toggles playback on `DOWN` (Shift continues from stop); record on `DOWN` stops/toggles clip launcher overdub or records a clip with Shift in Mix view, and toggles arranger overdub or arranger recording with Shift in Arrange view; octave buttons handle pad/drum/window changes. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerTriggerCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32PlayCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32PlayCommand.java#executeShifted`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32StopCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32StopCommand.java#executeShifted`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32RecordCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32RecordCommand.java#executeShifted`
- **Continuous commands:** setup comment states there are no modes and everything is hard wired; sliders 1–7 bind to volume, pan and sends 1–5 of the triggered/selected drum pad when a drum machine is selected (Shift: selected track), otherwise of the selected track; slider 8 is master volume only with Shift; rotary knobs bind selected device parameter bank items 1–8. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#updateFaderBindings`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#getFaderTargetChannel`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#handleLastSlider`
- **Startup/layout:** `startup()` enables note-repeat pressure-to-velocity; layout positions controls on the simulated GUI. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#startup`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#layoutControls`
- **No views/modes:** setup does not override no-op `createViews`/`createModes`. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`

## Connected to

- **owns:** MPD32-specific identity, CC/channel mapping, pad note translation, drum-pad scrolling and command wiring.
- **owned-by:** [controller-anatomy](controller-anatomy.md); SPI entry in the Bitwig extension list.
- **joins:** [controller-extension](../lifecycle/controller-extension.md), [controller-setup](../lifecycle/controller-setup.md), [controller-definition](../lifecycle/controller-definition.md), [configuration](../lifecycle/configuration.md), [control-surface](../surface/control-surface.md), [hardware-io](../surface/hardware-io.md), [command](../interaction/command.md), [model](../daw/model.md), [data-tree](../daw/data-tree.md).
- **looks-like-but-is-not:** [controller-anatomy](controller-anatomy.md) (checklist, not one controller); a view/mode-based controller (MPD32 registers none); a pad-grid surface (it uses note translation and no `IPadGrid`).

## If you change this

- **Hits:** editing MPD32 setup/surface/commands changes only MPD32 binding, pad mapping, drum-window scrolling, model sizes and command behavior; changing shared base classes affects MPD32 like every controller. Removing/renaming the SPI entry or extension definition changes Bitwig discovery.
- **Does not hit:** other controller packages, Bitwig host wrapper except through calls, generic keyboard/pad-grid views or modes (not used), color/display pipelines (no visible output), or release scripting unless packaging/resources change.

## Surfaces

| Surface | Role |
|---|---|
| MPD32 hardware / Akai MIDI port | sends CCs/notes; receives no MIDI output (surface passes no output, pad grid or displays) |
| Bitwig Studio extension loader (outside repo) | loads SPI extension and instantiates setup |
| Bitwig project state | selected track/device/drum pad bank/parameters read/written through model |
| Users / developers | play pads, knobs and transport; use as template for minimal controllers |

## See

- Source: `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java`
- Source: `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java`
