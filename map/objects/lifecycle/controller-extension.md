---
type: object
cluster: lifecycle
universe: live
status: verified
verified: 2026-12-20
branch: feat/mpd32
commit: bd60914
entity: src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java
title: Controller extension
description: Bitwig SPI adapter and ControllerExtension instance that construct and drive a controller setup.
---

# Controller extension

`AbstractControllerExtensionDefinition` is the Bitwig extension-definition adapter, and `GenericControllerExtension` is the Bitwig `ControllerExtension` instance that delegates lifecycle calls to the controller's setup.

## Why this shape

Bitwig discovers `ControllerExtensionDefinition` subclasses by no-arg constructor through `META-INF/services`, while the reusable controller code lives in portable packages. The adapter bridges that boundary: it exposes the portable `IControllerDefinition` metadata and creates one `GenericControllerExtension` whose `init`/`exit`/`flush` forward to `IControllerSetup`. Bitwig-specific wiring stays out of controller logic.

## Shape

- SPI registry lists every extension definition class (55 entries); MPD32 is line 9. `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition:1-55`, `:9`
- `AbstractControllerExtensionDefinition<S, C>` extends Bitwig `ControllerExtensionDefinition` and is constructed with an `IControllerDefinition`. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:41`, `:51-54`
- Delegates UUID, version, author, vendor/model, and port counts; version comes from the definition using the package implementation version. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:59-71`, `:84-87`, `:90-112`, `:125-136`; `src/main/java/de/mossgrabers/framework/controller/DefaultControllerDefinition.java:80-83`
- Requires Bitwig extension API version 21; help file is `DrivenByMoss-Manual.pdf`. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:76-79`, `:117-120`
- Discovery feeds Bitwig from the portable definition; optional USB matchers are built only when `claimUSBDevice()` is non-null. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:141-174`
- `createInstance(ControllerHost)` returns `new GenericControllerExtension(getControllerSetup(host), this, host)`; `getControllerSetup` is the abstract factory hook. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:179-182`, `:191`
- `GenericControllerExtension.init()` calls `setup.init()` synchronously, then schedules `setup.startup()` after 1000 ms; `exit()` and `flush()` delegate directly. `src/main/java/de/mossgrabers/bitwig/framework/extension/GenericControllerExtension.java:31-35`, `:40-55`, `:60-72`
- MPD32 wiring: definition constructs `MPD32ControllerDefinition` and `getControllerSetup` assembles `HostImpl`, `BitwigSetupFactory`, and global/document `SettingsUIImpl` with `MPD32ControllerSetup`. `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java:25`, `:30-33`, `:46-49`

## Connected to

- **owns:** SPI registration and the Bitwig runtime adapter for one controller extension.
- **owned-by:** Bitwig Studio extension loader (outside this repo) via `META-INF/services`.
- **joins:** [controller-definition](controller-definition.md) (metadata/discovery) and [controller-setup](controller-setup.md) (init/exit/flush behavior) into one Bitwig extension.
- **looks-like-but-is-not:** Bitwig's `ControllerExtensionDefinition` platform class; the portable `IControllerDefinition` ([controller-definition](controller-definition.md)); the setup itself ([controller-setup](controller-setup.md)).

## If you change this

- **Hits:** [controller-definition](controller-definition.md) metadata usage, [controller-setup](controller-setup.md) construction and lifecycle timing, and the SPI class list for every controller extension.
- **Does not hit:** command/view/mode behavior, DAW model wiring, or other controllers beyond their own extension-definition classes. Changing a controller's behavior usually does not require touching this adapter.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig Studio extension loader (outside repo) | reads SPI, instantiates definition, calls `createInstance` and lifecycle methods |
| Users in Bitwig's controller chooser | read name/vendor/model and auto-detection |
| Developers / agents | add or change controller extension classes |

## See

- Source: `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java`
- Source: `src/main/java/de/mossgrabers/bitwig/framework/extension/GenericControllerExtension.java`
