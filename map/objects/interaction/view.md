---
type: object
cluster: interaction
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java
title: View
description: Feature group that implements pad/keyboard/display behavior, registered under a Views ID and driven by the active surface.
---

# View

`IView` / `AbstractView` is a feature group for pad, keyboard and display behavior, identified by the `Views` enum and activated through `ViewManager`.

## Why this shape

Only pad/grid-based controllers need view behavior, and each view maps notes/buttons to a particular interaction mode (selection, scales, drum pads, etc.). Views extend the common feature-group lifecycle so they can be switched, made temporary, synchronized and observed like modes, while their drawing and note handling stay polymorphic. Concrete views choose how to render the grid and control surface without the surface knowing the view type.

## Shape

- `IView` is the feature-group contract for views; `Views` is the closed enum of view IDs. `src/main/java/de/mossgrabers/framework/featuregroup/IView.java`; `src/main/java/de/mossgrabers/framework/view/Views.java`
- `AbstractView<S, C>` extends `AbstractFeatureGroup` and implements `IView`; constructor obtains `Scales` and builds a `KeyManager` with the surface pad grid. `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#AbstractView`
- `onActivate()` updates the note mapping; `updateControlSurface()` refreshes controls; `drawGrid()` redraws pads. `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#onActivate`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#updateControlSurface`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#drawGrid`
- Views are registered through `ViewManager.register`, which deactivates them initially; selection/activation is governed by [feature-group](feature-group.md). `src/main/java/de/mossgrabers/framework/featuregroup/ViewManager.java#register`
- Surface dispatch: grid notes go to the active view's `onGridNote`/`onGridNoteLongPress`; update calls active view's `updateControlSurface` and `drawGrid`. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleNoteOn`
- MPD32 registers no views: it does not override `createViews`, so the base no-op applies and pad note mappings are handled by key translation instead. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#createSurface`

## Connected to

- **owns:** pad/key/display behavior, note-to-grid mapping, active-view control and grid rendering.
- **owned-by:** [feature-group](feature-group.md) manager ([control-surface](../surface/control-surface.md)); created in [controller-setup](../lifecycle/controller-setup.md) `createViews`.
- **joins:** [command](command.md), [mode](mode.md) (views often switch modes, but have separate managers), [control-surface](../surface/control-surface.md), [display-and-color](../surface/display-and-color.md), [model](../daw/model.md).
- **looks-like-but-is-not:** a `Mode` (modes own knob/fader assignments); the `Views` enum alone (only IDs); a physical pad grid (hardware proxy in [hardware-io](../surface/hardware-io.md)).

## If you change this

- **Hits:** only controllers that register views for concrete view edits; changing `AbstractView` hits every subclass; changing surface grid dispatch or refresh hits active-view input/update for all surfaces.
- **Does not hit:** modes/knob assignments, MIDI input parsing/binding, DAW bank/model implementation, or MPD32 (no views registered). Changing `Views` IDs can affect view manager keys and code referencing those IDs.

## Surfaces

| Surface | Role |
|---|---|
| Surface pad grid / buttons | sends grid and button events to active view |
| [control-surface](../surface/control-surface.md) | dispatches grid notes and requests refresh from active view |
| Users | interact with pads/keys/displays |
| Developers / agents | add or change view behavior |

## See

- Source: `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java`
- Source: `src/main/java/de/mossgrabers/framework/featuregroup/IView.java`
