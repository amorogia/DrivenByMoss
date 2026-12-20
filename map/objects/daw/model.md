---
type: object
cluster: daw
universe: live
status: verified
verified: 2026-12-20
branch: feat/mpd32
commit: bd60914
entity: src/main/java/de/mossgrabers/framework/daw/IModel.java
title: Model
description: DAW facade exposed to controllers, with abstract accessors and a Bitwig-backed ModelImpl constructed from ModelSetup and DataSetup.
---

# Model

`IModel` / `AbstractModel` is the DAW facade controllers, views, modes and commands use; `ModelImpl` is the Bitwig implementation built from `ModelSetup` sizing and `DataSetup` constructor inputs.

## Why this shape

Controller logic must be independent of Bitwig's API and work against stable interfaces for tracks, devices, transport, browsers and banks. `AbstractModel` holds the shared references/accessors, while `ModelImpl` creates Bitwig-backed implementations from `ControllerHost`. `ModelSetup` centralizes the page/window sizes a controller declares, and `DataSetup` bundles the non-DAW constructor dependencies. `ISetupFactory` lets a controller setup ask for a model without importing Bitwig internals.

## Shape

- `IModel` exposes host/value changer/color manager/scales, project, arranger, mixer, transport, groove, cursor track/device/layer, master track, track/effect banks, browser, application, scenes, slots, note clips and clip helpers. `src/main/java/de/mossgrabers/framework/daw/IModel.java:35`, `:42`, `:50`, `:58`, `:66`, `:82`, `:90`, `:98`, `:106`, `:114`, `:122`, `:130`, `:154`, `:202`, `:226`, `:242`, `:250`, `:258`, `:266`, `:290`, `:319`, `:354`, `:384`
- `AbstractModel` stores those fields and supplies accessors; constructor takes `ModelSetup`, `DataSetup`, `Scales`. `src/main/java/de/mossgrabers/framework/daw/AbstractModel.java:40`, `:80-87`, `:108-204`, `:248-296`, `:373`
- `ModelImpl` extends `AbstractModel`, reads `numParamPages`/`numParams`, then creates application/arranger/project/transport/mixer/groove from `ControllerHost` plus track banks and cursors sized from `ModelSetup`. `src/main/java/de/mossgrabers/bitwig/framework/daw/ModelImpl.java:64`, `:87-139`
- `ensureClip()` creates the default cursor clip; `cleanup()` is currently empty. `src/main/java/de/mossgrabers/bitwig/framework/daw/ModelImpl.java:338-349`
- `ModelSetup` defaults: 8 tracks, 8 scenes, 8 sends, 8 devices in bank, 8 parameter pages, 8 params, 16 drum pad layers, flat track list, plus flags for extra devices/columns. `src/main/java/de/mossgrabers/framework/daw/ModelSetup.java:18`, `:20-47`
- `DataSetup` carries `IHost`, `IValueChanger`, `ColorManager`, `ITransport` and related accessors. `src/main/java/de/mossgrabers/framework/daw/DataSetup.java:16`, `:32`, `:45`, `:56`, `:67`, `:78-89`
- `ISetupFactory` declares model and MIDI access creation; `BitwigSetupFactory.createModel` constructs `DataSetup(new HostImpl(host), ...)` and `ModelImpl`, while `createMidiAccess` returns `MidiDeviceImpl`. `src/main/java/de/mossgrabers/framework/controller/ISetupFactory.java:24`, `:36`, `:44`; `src/main/java/de/mossgrabers/bitwig/framework/BitwigSetupFactory.java:32`, `:52-56`, `:61-64`
- MPD32 declares a flat full track list with 8 tracks, 5 sends, 8 params, 8 param pages and 16 drum pad layers, then calls `factory.createModel`. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java:84-95`

## Connected to

- **owns:** DAW state access and construction of model-side objects; sizing contract for banks/clip handling.
- **owned-by:** [controller-setup](../lifecycle/controller-setup.md) creates it in `createModel` through `ISetupFactory`.
- **joins:** [host](host.md), [data-tree](data-tree.md), [command](../interaction/command.md), [view](../interaction/view.md), [mode](../interaction/mode.md), [configuration](../lifecycle/configuration.md).
- **looks-like-but-is-not:** `ModelSetup` (blueprint, not live DAW state); `DataSetup` (dependency bundle); [host](host.md) (services, not project data); Bitwig's `ControllerHost` API.

## If you change this

- **Hits:** `IModel`/`AbstractModel` changes hit every controller, view, mode and command that reads DAW state; `ModelImpl` changes hit every Bitwig controller; `ModelSetup` default changes affect controllers that do not override the relevant size; changing MPD32's `createModel` hits only MPD32 because it sets counts explicitly.
- **Does not hit:** MIDI bindings/input dispatch, hardware proxies, view/mode activation state, or extension discovery metadata. Host service changes belong to [host](host.md).

## Surfaces

| Surface | Role |
|---|---|
| Commands/views/modes/controllers | read and mutate DAW state through `IModel` |
| `BitwigSetupFactory` / `ModelImpl` | constructs model from `ControllerHost` and `ModelSetup` |
| Bitwig project state (outside repo) | source of live tracks/devices/clips/transport |

## See

- Source: `src/main/java/de/mossgrabers/framework/daw/IModel.java`
- Source: `src/main/java/de/mossgrabers/bitwig/framework/daw/ModelImpl.java`
