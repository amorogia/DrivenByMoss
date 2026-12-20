---
type: object
cluster: daw
universe: live
status: verified
verified: 2026-12-20
branch: feat/mpd32
commit: bd60914
entity: src/main/java/de/mossgrabers/framework/daw/IHost.java
title: Host
description: Framework host-service interface and Bitwig HostImpl wrapper for scheduling, logging, capabilities, surfaces, OSC/USB and graphics.
---

# Host

`IHost` is the framework's host-services interface; `HostImpl` wraps Bitwig's `ControllerHost` and backs scheduling, logging, capability flags, hardware-surface creation, OSC/USB and bitmap services.

## Why this shape

Controllers need host capabilities that either exist in Bitwig or may vary by DAW, such as task scheduling, notifications, supported features, surface/lighting creation, USB devices and bitmaps. `IHost` keeps controller/framework code independent of `ControllerHost`; `HostImpl` is the single Bitwig adapter, constructed per extension setup and also inside `DataSetup` for model construction. `BitwigSetupFactory` uses the raw `ControllerHost` to create the model, MIDI access and runtime pieces.

## Shape

- `IHost` exposes name/version, capability and note-attribute support, restart, `scheduleTask`, `error`/`println`, notifications, surface factory creation, OSC connections, bitmap creation and `releaseUsbDevices`. `src/main/java/de/mossgrabers/framework/daw/IHost.java:28`, `:35`, `:43`, `:52`, `:61`, `:67`, `:76`, `:84`, `:93`, `:101`, `:119`, `:129`, `:176`, `:201`
- `HostImpl` implements `IHost` over a `ControllerHost`; static capability set advertises note-repeat, quantization, cue volume, slot chains, drum device, crossfader, device layers, pinning, parameter pages, effect bank, browser preview and MPE pitch range. `src/main/java/de/mossgrabers/bitwig/framework/daw/HostImpl.java:58`, `:66-91`
- Constructor stores `ControllerHost` and reads device metadata files. `src/main/java/de/mossgrabers/bitwig/framework/daw/HostImpl.java:102-107`
- Service implementations delegate to Bitwig: name/version, support checks, restart, scheduling, errors/logging, OSC client/server, bitmap creation, USB release, surface factory creation and `getControllerHost`. `src/main/java/de/mossgrabers/bitwig/framework/daw/HostImpl.java:112`, `:120`, `:142`, `:150`, `:159`, `:167`, `:175-196`, `:204-240`, `:248-300`, `:311`
- MPD32 extension definition creates a `HostImpl` for setup plus a `BitwigSetupFactory` over the same `ControllerHost`; `BitwigSetupFactory.createModel` creates another `HostImpl` for `DataSetup`. `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java:46-49`; `src/main/java/de/mossgrabers/bitwig/framework/BitwigSetupFactory.java:52-56`

## Connected to

- **owns:** host services abstraction and Bitwig adapter.
- **owned-by:** created directly in [controller-extension](../lifecycle/controller-extension.md) `getControllerSetup` and inside [model](model.md) construction.
- **joins:** [control-surface](../surface/control-surface.md) (surface factory), [hardware-io](../surface/hardware-io.md) (hardware proxies/MIDI), [model](model.md) (`DataSetup` host), [controller-setup](../lifecycle/controller-setup.md) (init/exit calls host/USB release/logging).
- **looks-like-but-is-not:** `ISetupFactory`/`BitwigSetupFactory` (creates model/MIDI access); Bitwig `ControllerHost` itself; `IModel` (project data, not services).

## If you change this

- **Hits:** every controller via setup/surface/model creation. Changing a capability flag, scheduling behavior, surface factory creation, error/logging or `releaseUsbDevices` affects all extensions; changing `HostImpl` influences Bitwig runtime calls everywhere.
- **Does not hit:** controller-specific MIDI CC bindings, views/modes/commands, DAW data interfaces/bank behavior, or extension discovery metadata. Changing a single controller's setup does not require editing `IHost` unless it needs a new service.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig `ControllerHost` API (outside repo) | delegated host implementation |
| Extension definitions / setup | construct `HostImpl` |
| Surfaces/models/commands | call scheduling, errors, capability checks, surface creation |
| Bitwig update thread | runs scheduled tasks |

## See

- Source: `src/main/java/de/mossgrabers/framework/daw/IHost.java`
- Source: `src/main/java/de/mossgrabers/bitwig/framework/daw/HostImpl.java`
