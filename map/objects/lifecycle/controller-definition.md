---
type: object
cluster: lifecycle
universe: live
status: verified
verified: 2026-12-20
branch: feat/mpd32
commit: bd60914
entity: src/main/java/de/mossgrabers/framework/controller/IControllerDefinition.java
title: Controller definition
description: Portable metadata and MIDI/USB auto-detection description for a controller.
---

# Controller definition

`IControllerDefinition` / `DefaultControllerDefinition` (and a controller-specific subclass) describe a controller's identity, port counts and auto-detection names without depending on Bitwig extension runtime classes.

## Why this shape

Bitwig needs static metadata (UUID, vendor/model, ports, discovery names) before a controller instance exists, and the definition is created in the extension-definition constructor. Keeping it as a small portable data object lets the Bitwig adapter delegate discovery and lets multiple controller variants share the default implementation and its platform-specific discovery helpers.

## Shape

- `IControllerDefinition` exposes UUID/id, name/author/version, hardware vendor/model, MIDI in/out port counts, OS-specific discovery pairs, and optional `UsbMatcher`. `src/main/java/de/mossgrabers/framework/controller/IControllerDefinition.java:20`, `:27`, `:35`, `:43`, `:52`, `:60`, `:68`, `:76`, `:84`, `:92`, `:101`, `:109`
- `DefaultControllerDefinition` stores constructor values, defaults name to empty and author to Jürgen Moßgraber, returns package implementation version, and defaults discovery to an empty list / USB to `null`. `src/main/java/de/mossgrabers/framework/controller/DefaultControllerDefinition.java:22`, `:42-51`, `:80-83`, `:128-131`, `:136-139`
- Discovery helpers generate Windows/Linux name variations and single-pair entries. `src/main/java/de/mossgrabers/framework/controller/DefaultControllerDefinition.java:148-158`, `:168-175`, `:186-211`, `:221-257`
- MPD32 definition: UUID `4716CA4E-D505-41BC-8AB6-8A5D8CB718D3`, model `MPD32`, vendor `Akai`, one MIDI in and one MIDI out; discovery uses port name `Akai MPD32 Port 1`, with Linux device variants. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerDefinition.java:20-23`, `:31`, `:37-53`
- The Bitwig adapter lists discovery pairs and converts optional USB matchers into Bitwig matchers. `src/main/java/de/mossgrabers/bitwig/framework/extension/AbstractControllerExtensionDefinition.java:125-146`, `:151-174`

## Connected to

- **owns:** controller identity, declared port counts, MIDI/USB auto-detection metadata.
- **owned-by:** [controller-extension](controller-extension.md) (the Bitwig adapter holds it).
- **joins:** [hardware-io](../surface/hardware-io.md) (MIDI input/output creation at runtime) and Bitwig auto-detection.
- **looks-like-but-is-not:** `...ControllerExtensionDefinition` (the Bitwig SPI runtime adapter); the runtime setup/surface; user configuration.

## If you change this

- **Hits:** Bitwig's controller list/auto-detection, saved/recognized extension identity (UUID), required MIDI port count, and platform-specific port matching.
- **Does not hit:** runtime setup logic, CC/note bindings or pad mapping in the surface, DAW model setup, or a controller's commands. Port count changes also require matching creation in setup, but that is a separate edit.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig extension loader (outside repo) | reads UUID, names, port counts and discovery pairs |
| Controller extension adapter | delegates metadata/discovery |
| Developers / agents | edit when adding hardware identity or discovery strings |

## See

- Source: `src/main/java/de/mossgrabers/framework/controller/IControllerDefinition.java`
- Source: `src/main/java/de/mossgrabers/framework/controller/DefaultControllerDefinition.java`
