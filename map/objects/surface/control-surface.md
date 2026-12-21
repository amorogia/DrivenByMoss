---
type: object
cluster: surface
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java
title: Control surface
description: Runtime hub for one hardware surface: managers, MIDI input dispatch, control registries, displays/pads and scheduled flush.
---

# Control surface

`IControlSurface` / `AbstractControlSurface` is the runtime hub for a hardware surface: it owns the active view/mode managers, MIDI input/output references, control registries, displays/pad grid, and scheduled flushing.

## Why this shape

Controllers differ in hardware but every surface needs the same runtime plumbing: receive raw MIDI, map it through bound controls or grids, route grid/aftertouch events to the active view, track hardware proxies/displays, and batch output updates on Bitwig's update cycle. `AbstractControlSurface` centralizes that plumbing so a concrete surface mainly supplies hardware identifiers, CC/note constants and surface-specific mapping state.

## Shape

- `IControlSurface<C>` exposes surface ID, view/mode managers, configuration, displays, pad grid, light guide, input/output, factory and lifecycle methods. `src/main/java/de/mossgrabers/framework/controller/IControlSurface.java`
- `AbstractControlSurface<C>` fields hold host, surface factory, configuration, color manager, MIDI input/output, `surfaceID`, managers, control maps (`continuous`, `buttons`, `lights`), displays, pad grid/light guide and key translation table. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#AbstractControlSurface`
- Constructor creates the hardware surface factory through the host, sets the MIDI callback to `handleMidi`, and creates pads/light guide. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#AbstractControlSurface`
- Control accessors: `getButton`, `getContinuous`, `getLight`, displays/pad grid; `setKeyTranslationTable` also updates the default note input. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#getButton`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#getContinuous`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#setKeyTranslationTable`
- `handleMidi` decodes status/channel and dispatches note off/on, poly/channel aftertouch, CC, program change and pitchbend; CC/note/pitchbend are handled by bound proxies unless overridden, aftertouch goes to active view. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleMidi`
- Grid notes reach the active view's `onGridNote`/`onGridNoteLongPress`; refresh calls active view's `updateControlSurface` and `drawGrid`. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleNoteOn`
- `flush()` increments a counter and schedules `flushHandler` after 1 ms; `flushHardware()` flushes text displays, surface factory and continuous controls; `shutdown()` cleans up controls. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#flush`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#flushHardware`; `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#shutdown`
- MPD32 surface uses no output, no pad grid and an 800×300 logical size; it translates pad notes into a key table rather than using `IPadGrid`. `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#MPD32ControlSurface`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java#updatePadNoteMapping`

## Connected to

- **owns:** per-surface managers, MIDI callback routing, control/display registries, key translation and flush scheduling.
- **owned-by:** [controller-setup](../lifecycle/controller-setup.md) creates it in `createSurface`.
- **joins:** [hardware-io](hardware-io.md), [display-and-color](display-and-color.md), [feature-group](../interaction/feature-group.md), [command](../interaction/command.md), [model](../daw/model.md).
- **looks-like-but-is-not:** Bitwig's `HardwareSurface` (wrapped by `HwSurfaceFactoryImpl`); `IMidiInput` (raw port wrapper); a controller's physical surface (this is the framework runtime object).

## If you change this

- **Hits:** every controller by inheritance. MIDI dispatch, flush scheduling, key translation, manager ownership or display/control accessors affect all surfaces; changes in `MPD32ControlSurface` hit only MPD32 pad mapping/constants.
- **Does not hit:** Bitwig SPI registration/discovery, `ModelImpl` construction, DAW data/bank interfaces, or command implementations (unless called differently).

## Surfaces

| Surface | Role |
|---|---|
| [controller-setup](../lifecycle/controller-setup.md) | constructs and wires the surface |
| [hardware-io](hardware-io.md) / MIDI input | delivers events, binds controls |
| Views/modes/commands | read surface state and request updates |
| Bitwig update thread (via host scheduling) | runs flush callbacks |

## See

- Source: `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java`
- Source: `src/main/java/de/mossgrabers/framework/controller/IControlSurface.java`
