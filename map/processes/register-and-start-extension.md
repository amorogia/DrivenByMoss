---
type: process
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
title: Register and start extension
description: Bitwig discovers an SPI extension definition, constructs its setup, and drives init, delayed startup, flush and exit.
consumes: [../objects/lifecycle/controller-extension.md, ../objects/lifecycle/controller-definition.md]
produces: [../objects/lifecycle/controller-setup.md, ../objects/surface/control-surface.md]
---

# register-and-start-extension

Bitwig discovers a controller extension from `META-INF/services`, constructs its definition and setup, and runs the extension lifecycle.

## Input → Movement → Output

Bitwig reads the SPI registry and metadata/discovery pairs from the controller definition. The extension definition creates a setup with host/factory/settings services and wraps it in `GenericControllerExtension`; Bitwig then calls `init`, `startup` (delayed), recurring `flush`, and finally `exit`. The output is a live setup with configured model, surface, feature groups and bound commands, and later a released extension.

## Why this shape

The SPI requires a no-arg definition class, but a running controller needs services only available from `ControllerHost` after instantiation. Separating the portable definition, the Bitwig adapter and the setup keeps discovery static and cheap while allowing construction/runtime wiring to happen per extension instance. Construction is synchronous in `init`; `startup` is scheduled one second later through the host, and cleanup is explicit in `exit`.

## Steps

1. Bitwig reads `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition` and loads the listed definition classes (one entry per extension, MPD32 included). `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition`
2. The definition exposes identity/ports/discovery through its portable `IControllerDefinition`; Bitwig queries discovery names and optional USB matchers. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java#listHardwareDevices`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerDefinition.java`
3. `createInstance(ControllerHost)` asks the subclass for `getControllerSetup(host)` and constructs a `GenericControllerExtension`. MPD32's `getControllerSetup` builds `MPD32ControllerSetup` with `HostImpl`, `BitwigSetupFactory`, and global/document `SettingsUIImpl`. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java#createInstance`; `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#getControllerSetup`
4. `GenericControllerExtension.init()` calls `setup.init()` synchronously, then schedules `setup.startup()` after 1000 ms. `src/main/java/de/mossgrabers/bitwig/framework/extension/GenericControllerExtension.java#init`
5. `AbstractControllerSetup.init()` builds configuration → scales → model → surface → modes → observers → views → trigger commands → continuous commands → layout → `ensureClip` → `notifyAllObservers`. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#init`
6. On deactivation, `GenericControllerExtension.exit()` calls `setup.exit()`, which clears setting observers, shuts down surfaces, releases USB devices and calls `model.cleanup()`. `src/main/java/de/mossgrabers/bitwig/framework/extension/GenericControllerExtension.java#exit`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#exit`
7. Each extension cycle, `GenericControllerExtension.flush()` calls `setup.flush()`, which calls each surface's `flush()` inside a catch/log guard. `src/main/java/de/mossgrabers/bitwig/framework/extension/GenericControllerExtension.java#flush`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#flush`

## If you change this

- **Hits:** adding/removing an extension updates the SPI file and extension/definition/setup classes; changing `GenericControllerExtension` or `AbstractControllerSetup` lifecycle/order hits every controller; changing setup construction affects host/factory/settings wiring for that controller.
- **Does not hit:** controller-specific MIDI CC bindings or pad mapping, DAW model implementation/internal bank behavior, or display/color rendering. Runtime commands/modes are separate cards.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig extension loader (outside repo) | reads SPI and calls definition/extension lifecycle |
| Users | select/auto-detect controller and enable/disable the extension |
| Controller setup | supplies concrete build hooks |

## See

- Objects: [controller-extension](../objects/lifecycle/controller-extension.md), [controller-definition](../objects/lifecycle/controller-definition.md), [controller-setup](../objects/lifecycle/controller-setup.md), [control-surface](../objects/surface/control-surface.md)
- Source: `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java`
