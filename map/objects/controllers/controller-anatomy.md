---
type: object
cluster: controllers
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition
title: Controller anatomy
description: File and wiring checklist for one controller support package: SPI extension definition, portable definition, setup, surface, config and optional feature groups/commands.
---

# Controller anatomy

A controller support package is the set of files registering one hardware device in DrivenByMoss; this card is the checklist of pieces, using MPD32 to anchor paths.

## Why this shape

The repo separates three concerns: portable controller behavior (`de.mossgrabers.controller.<vendor>.<device>.*`), Bitwig wiring (`de.mossgrabers.bitwig.controller.<vendor>.<device>.*`), and shared framework contracts. Bitwig can only load an SPI-listed subclass of `ControllerExtensionDefinition`; that class must be thin and delegate to a setup built from portable definition/setup/surface classes. Keeping the pieces separate lets framework changes and controller behavior evolve independently.

## Shape

Checklist for a controller (MPD32 paths in parentheses):

1. **SPI registration** — one entry in `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition` (one entry per extension, MPD32 included) naming the Bitwig extension definition class. `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition`
2. **Bitwig extension definition** — extends `AbstractControllerExtensionDefinition<S, C>` and constructs the portable definition in its no-arg constructor; `getControllerSetup(ControllerHost)` assembles `HostImpl`, `BitwigSetupFactory`, and global/document `SettingsUIImpl` around the portable setup. `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#MPD32ControllerExtensionDefinition`; `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#getControllerSetup`; `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java#getControllerSetup`
3. **Portable controller definition** — extends `DefaultControllerDefinition`; supplies UUID, vendor/model, port counts and OS-specific MIDI discovery pairs. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerDefinition.java`
4. **Controller setup** — extends `AbstractControllerSetup<S, C>`; creates configuration/value changer/color manager, model (`ModelSetup` + `factory.createModel`), surface (`createSurface`), observers, commands, optional views/modes, and layout. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#MPD32ControllerSetup`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createModel`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createObservers`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerTriggerCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#layoutControls`
5. **Control surface** — extends `AbstractControlSurface<C>` when the device needs CC/note constants, custom MIDI routing or state (MPD32 keeps pad-translation state and CC constants here). `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#MPD32ControlSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#updatePadNoteMapping`
6. **Configuration** (optional) — extends `AbstractConfiguration` and overrides `init` to register settings. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32Configuration.java#init`
7. **Commands / views / modes** (optional) — concrete `AbstractTriggerCommand`/`TriggerCommand` classes or lambdas registered in setup; views/modes registered through `createViews`/`createModes` when the controller has grid and/or mode behavior. MPD32 has commands only. `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32PlayCommand.java`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`

## Connected to

- **owns:** the per-controller file set and registration path.
- **owned-by:** the DrivenByMoss source tree; every concrete controller implements this shape.
- **joins:** [controller-extension](../lifecycle/controller-extension.md), [controller-definition](../lifecycle/controller-definition.md), [controller-setup](../lifecycle/controller-setup.md), [control-surface](../surface/control-surface.md), [configuration](../lifecycle/configuration.md), [command](../interaction/command.md), [view](../interaction/view.md), [mode](../interaction/mode.md).
- **looks-like-but-is-not:** [mpd32](mpd32.md) (one worked instance); `de.mossgrabers.controller.*` is not Bitwig-specific wiring; `ControllerDefinition` is not the SPI `ControllerExtensionDefinition`.

## If you change this

- **Hits:** adding or removing a controller touches the SPI file, extension definition, portable definition, setup and usually surface/configuration/commands; changing a base framework contract or `AbstractControllerSetup`/`AbstractControlSurface` affects every controller implementing this shape.
- **Does not hit:** unrelated controller packages when editing one controller's own files; DAW model internals; other controllers' SPI entries; release packaging unless the new resources/artifacts change (see [build-and-release](../processes/build-and-release.md)).

## Surfaces

| Surface | Role |
|---|---|
| Bitwig extension loader (outside repo) | reads SPI and instantiates the Bitwig extension definition |
| Users | select/auto-detect the controller and use its controls |
| Developers / agents | add a controller by filling this checklist |

## See

- Source: `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition`
- Worked example: [mpd32](mpd32.md)
