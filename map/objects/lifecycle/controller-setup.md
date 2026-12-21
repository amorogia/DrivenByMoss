---
type: object
cluster: lifecycle
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java
title: Controller setup
description: Per-controller composition root that builds configuration, model, surface, views/modes and commands in a fixed order.
---

# Controller setup

`IControllerSetup` / `AbstractControllerSetup` is the per-controller composition root: it constructs the configuration, DAW model, control surface, feature groups, commands and layout, then owns the extension's lifecycle entry points.

## Why this shape

Every controller follows the same build order because later pieces depend on earlier ones: surface needs the model and configuration, views/modes need surface and model, commands bind to hardware proxies, and observers must be attached after creation. The base class fixes that order and leaves abstract/hollow hooks for controller-specific pieces. `startup()` is separate and delayed by the extension adapter so construction completes before late initialization.

## Shape

- `IControllerSetup<S, C>` lifecycle contract: `init`, `startup`, `exit`, `flush`, plus surfaces, model, configuration and `test`. `src/main/java/de/mossgrabers/framework/controller/IControllerSetup.java`
- `AbstractControllerSetup` holds `surfaces`, `host`, global/document settings, `factory`, `scales`, `model`, `configuration`, `colorManager`, `valueChanger`. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java`
- `init()` order: `initConfiguration` → `createScales` → `createModel` → `createSurface` → `createModes` → `createObservers` → `createViews` → `registerTriggerCommands` → `registerContinuousCommands` → `layoutControls` → `model.ensureClip` → `configuration.notifyAllObservers`. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#init`
- Default hooks: `createModes`, `createViews`, `registerTriggerCommands`, `registerContinuousCommands`, `layoutControls` are hollow; `createObservers` registers knob-sensitivity observers; `createModel` and `createSurface` are abstract. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModel`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createSurface`
- `addButton` overloads and continuous-control helpers create the hardware proxy, bind MIDI/command and register it on the surface. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#addButton`
- `exit()` clears setting observers, shuts down surfaces, releases USB, calls `model.cleanup()`; `flush()` calls `surface.flush()` per surface inside a catch/log guard. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#exit`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#flush`
- `test()` walks all registered views and modes to exercise the surface. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#test`
- MPD32 setup is a minimal example: custom constructor sets value changer, empty color manager and config; creates model/surface/observers/commands; `startup()` enables note-repeat pressure-to-velocity. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createModel`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createObservers`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerTriggerCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#startup`

## Connected to

- **owns:** controller initialization order and creation of configuration/model/surface/views/modes/commands/observers/layout.
- **owned-by:** [controller-extension](controller-extension.md), which calls `init`/`startup`/`exit`/`flush`.
- **joins:** [configuration](configuration.md), [model](../daw/model.md), [control-surface](../surface/control-surface.md), [feature-group](../interaction/feature-group.md), [command](../interaction/command.md).
- **looks-like-but-is-not:** the Bitwig extension definition ([controller-extension](controller-extension.md)); the controller surface itself ([control-surface](../surface/control-surface.md)); a per-run script.

## If you change this

- **Hits:** every controller extending `AbstractControllerSetup`. Changing `init()` order, observer attachment, helper signatures (`addButton`/`addAbsoluteKnob`), or `exit()` cleanup affects all controllers even if they only override a few hooks.
- **Does not hit:** Bitwig SPI metadata/discovery ([controller-definition](controller-definition.md)), the Bitwig `ControllerHost` wrapper ([host](../daw/host.md)), or a controller-specific command unless that setup calls it.

## Surfaces

| Surface | Role |
|---|---|
| Every controller setup subclass | overrides hooks and registers commands |
| Bitwig extension runtime | triggers `init`, `startup`, `flush`, `exit` through [controller-extension](controller-extension.md) |
| Developers / agents | primary place to add controller wiring |

## See

- Source: `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java`
- Worked example: [mpd32](../controllers/mpd32.md)
