---
type: object
cluster: interaction
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/featuregroup/AbstractMode.java
title: Mode
description: Feature group that assigns knobs/faders/buttons to a behavior, registered under a Modes ID and activated through ModeManager.
---

# Mode

`IMode` / `AbstractMode` is a feature group for knob/fader/control assignments, identified by the `Modes` enum and managed by `ModeManager`.

## Why this shape

A controller can expose the same physical knobs/faders for different targets (track, device, mixer, sends, etc.). Modes make that reassignment a first-class feature group, reusing the same activation/temporary/observer mechanics as views while keeping knob/fader assignment separate from pad/keyboard behavior.

## Shape

- `IMode` is the feature-group contract for modes; `Modes` is the closed enum of mode IDs. `src/main/java/de/mossgrabers/framework/featuregroup/IMode.java`; `src/main/java/de/mossgrabers/framework/mode/Modes.java`
- `AbstractMode<S, C>` extends `AbstractFeatureGroup` and implements `IMode`; `onActivate` and `onDeactivate` are the mode lifecycle hooks. `src/main/java/de/mossgrabers/framework/featuregroup/AbstractMode.java#onActivate`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractMode.java#onDeactivate`
- `ModeManager` extends `FeatureGroupManager<Modes, IMode>` with no extra policy; activation rules come from [feature-group](feature-group.md). `src/main/java/de/mossgrabers/framework/featuregroup/ModeManager.java`
- Controllers register modes by overriding `AbstractControllerSetup.createModes` (base is a no-op). `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`
- MPD32 has no modes: its setup does not override `createModes` and its commands are hard-wired ("There are no modes, therefore everything is hard wired"). `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`

## Connected to

- **owns:** active mode's knob/fader/control assignment behavior and activation hooks.
- **owned-by:** [feature-group](feature-group.md) manager ([control-surface](../surface/control-surface.md)); created in [controller-setup](../lifecycle/controller-setup.md) `createModes`.
- **joins:** [command](command.md), [model](../daw/model.md) (modes bind parameters/controls), [view](view.md) (separate manager; can be switched by views), [control-surface](../surface/control-surface.md).
- **looks-like-but-is-not:** a `View` (views own pads/keys/displays); the `Modes` enum (IDs only); a physical knob/fader proxy ([hardware-io](../surface/hardware-io.md)).

## If you change this

- **Hits:** mode lifecycle changes affect every mode; changing `Modes` IDs affects mode-manager keys and code referencing them; changing `ModeManager` behavior would follow [feature-group](feature-group.md) changes.
- **Does not hit:** MPD32 (no modes), pad/grid views, MIDI binding/input dispatch, DAW bank implementation, or hardware proxies. Editing one concrete mode hits only controllers registering that mode.

## Surfaces

| Surface | Role |
|---|---|
| [control-surface](../surface/control-surface.md) | holds `ModeManager`; mode controls update via surface |
| Knobs/faders/buttons | commands or mode code bind them to model data |
| Users | switch modes and adjust mapped controls |
| Developers / agents | add or change mode behavior |

## See

- Source: `src/main/java/de/mossgrabers/framework/featuregroup/AbstractMode.java`
- Source: `src/main/java/de/mossgrabers/framework/featuregroup/IMode.java`
