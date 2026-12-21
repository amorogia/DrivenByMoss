---
type: object
cluster: surface
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/controller/hardware/IHwSurfaceFactory.java
title: Hardware I/O
description: Hardware control proxies and MIDI input/output binding layer bridging framework controls to Bitwig hardware and MIDI APIs.
---

# Hardware I/O

`IHwSurfaceFactory` / `IHwSurfaceFactoryImpl`, the `IHw*` control proxies and the MIDI input implementations are the layer that turns framework controls into Bitwig hardware objects/action matchers and raw MIDI ports.

## Why this shape

Framework code works with stable `IHwButton`/`IHwContinuousControl`/`IHwLight` proxies, while Bitwig requires creating `HardwareButton`/`HardwareSurface` objects and matching MIDI CC/note messages through its action-matcher API. Splitting proxy creation (`IHwSurfaceFactory`) from MIDI port access (`IMidiAccess`) lets a controller bind a button either to a Java command or to a MIDI CC/note, and lets Bitwig visualize the surface while MIDI still drives it.

## Shape

- `IHwControl` is the base proxy; `IHwInputControl` adds bind/rebind/unbind; `IHwButton` binds a `TriggerCommand` or MIDI input/type/channel/control; `IHwSurfaceFactory` creates buttons, lights, faders, absolute/relative knobs and displays, and flushes/clears. `src/main/java/de/mossgrabers/framework/controller/hardware/IHwControl.java`; `src/main/java/de/mossgrabers/framework/controller/hardware/IHwInputControl.java`; `src/main/java/de/mossgrabers/framework/controller/hardware/IHwButton.java`; `src/main/java/de/mossgrabers/framework/controller/hardware/IHwSurfaceFactory.java`
- `HwSurfaceFactoryImpl` wraps Bitwig's `HardwareSurface` created from `HostImpl.getControllerHost()` and sets physical size; buttons are `HwButtonImpl` and lights are multi-state `HwLightImpl`. `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwSurfaceFactoryImpl.java`
- `HwButtonImpl.bind(TriggerCommand)` attaches Bitwig actions for press/release that call `handleButtonPressed`/`handleButtonRelease`. `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java#bind`
- `HwButtonImpl.bind(IMidiInput, ...)` stores binding parameters and calls `rebind()`, which delegates to `IMidiInput.bind`; `unbind` releases it, `addLight` attaches a light. `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java#bind`; `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java#rebind`
- `AbstractHwButton.handleButtonPressed` sets `ButtonEvent.DOWN`, schedules long-press checks, executes the bound command and notifies handlers; release handling updates `ButtonEvent.UP`. `src/main/java/de/mossgrabers/framework/controller/hardware/AbstractHwButton.java#handleButtonPressed`; `src/main/java/de/mossgrabers/framework/controller/hardware/AbstractHwButton.java#handleButtonRelease`
- `MidiInputImpl` wraps Bitwig `MidiIn`; constructor creates the default note input with port filters, `setMidiCallback` installs the surface callback, and `bind` creates CC/note action matchers and attaches them to the button's pressed/released actions. `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#MidiInputImpl`; `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#setMidiCallback`; `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java#bind`
- `MidiDeviceImpl` implements MIDI access and creates `MidiInputImpl`/output wrappers; `AbstractControllerSetup` helpers bind commands/MIDI to controls; MPD32 uses `addButton`/`addAbsoluteKnob` with `BindType.CC`. `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiDeviceImpl.java`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#addButton`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#addAbsoluteKnob`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`

## Connected to

- **owns:** proxy creation, MIDI action-matcher binding, button press/release dispatch and port wrappers.
- **owned-by:** created through [host](../daw/host.md) (`createSurfaceFactory`) and setup factory (`createMidiAccess`); held by [control-surface](control-surface.md).
- **joins:** [command](../interaction/command.md) (executed by buttons/continuous controls), [control-surface](control-surface.md), [display-and-color](display-and-color.md) (lights/display proxies), [controller-definition](../lifecycle/controller-definition.md) (port names/counts).
- **looks-like-but-is-not:** Bitwig `ControllerHost`/`HardwareSurface` APIs; raw MIDI parsing in `AbstractControlSurface.handleMidi`; a controller's CC constants (surface-specific metadata).

## If you change this

- **Hits:** every bound control on every controller when changing `IHwSurfaceFactory`, `HwButtonImpl`, `MidiInputImpl` binding or `AbstractHwButton` event semantics. Changing MIDI CC/channel binding in a setup hits only that controller.
- **Does not hit:** DAW model data/banks, view/mode activation semantics, controller discovery strings (definition metadata), or display/color mapping unless the changed code sends output values.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig hardware/MIDI API (outside repo via `ControllerHost`) | receives created hardware objects and action matchers; delivers events |
| Hardware devices | send MIDI/pressure and receive lights/display updates |
| Controller setups | create and bind proxies in `createSurface`/command registration |
| [control-surface](control-surface.md) | holds proxies and flushes them |

## See

- Source: `src/main/java/de/mossgrabers/framework/controller/hardware/IHwSurfaceFactory.java`
- Source: `src/main/java/de/mossgrabers/bitwig/framework/hardware/HwButtonImpl.java`
- Source: `src/main/java/de/mossgrabers/bitwig/framework/midi/MidiInputImpl.java`
