---
type: object
cluster: interaction
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java
title: Feature group
description: Shared activation state machine behind views and modes, including temporary groups, previous history and sibling sync.
---

# Feature group

`IFeatureGroup` / `AbstractFeatureGroup` is the common base for views and modes, and `FeatureGroupManager` is the shared registration and activation state machine behind `ViewManager` and `ModeManager`.

## Why this shape

Views and modes differ in what they control but share the same lifecycle needs: register instances by enum ID, activate/deactivate with callbacks, support temporary overlay groups, remember the previous group, sync related managers and notify observers. One generic manager avoids two divergent state machines and lets a view or mode be swapped without touching the surface.

## Shape

- `IFeatureGroup` defines `getName`, `onActivate`, `onDeactivate`, button color lookup and control-surface update hooks. `src/main/java/de/mossgrabers/framework/featuregroup/IFeatureGroup.java`
- `AbstractFeatureGroup<S, C>` provides the shared base for concrete views and modes. `src/main/java/de/mossgrabers/framework/featuregroup/AbstractFeatureGroup.java`
- `FeatureGroupManager<E, F>` stores `featureGroups`, active/default/previous/temporary IDs, connected managers and listeners; `ViewManager` and `ModeManager` are the two concrete subclasses. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java`; `src/main/java/de/mossgrabers/framework/featuregroup/ViewManager.java`; `src/main/java/de/mossgrabers/framework/featuregroup/ModeManager.java`
- `register` and `get` manage instances by enum ID; `setActive` deactivates the old group, updates `previousID`/`activeID`, calls `onActivate`, optionally syncs sibling managers, and notifies observers. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#register`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#get`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setActive`
- `setTemporary` overlays a temporary group without changing `activeID`; `restore` (used by previous/history) returns to the previous active group. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setTemporary`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#restore`
- `getActive` returns temporary if set, otherwise active; `getActiveIDIgnoreTemporary` exposes the underlying active ID. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#getActive`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#getActiveIDIgnoreTemporary`
- `ViewManager` deactivates a view on registration and tracks preferred views per track; `ModeManager` adds no extra policy. `src/main/java/de/mossgrabers/framework/featuregroup/ViewManager.java#register`
- Managers notify connected listeners when active state changes. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java`

## Connected to

- **owns:** registered feature-group instances and active/previous/temporary selection state for views and modes.
- **owned-by:** [control-surface](../surface/control-surface.md) holds one `ViewManager` and one `ModeManager`; [controller-setup](../lifecycle/controller-setup.md) creates/registers groups in `createViews`/`createModes`.
- **joins:** [view](view.md), [mode](mode.md), [command](command.md) (commands call `setActive`/`setTemporary`), [control-surface](../surface/control-surface.md) (renders and dispatches to the active group).
- **looks-like-but-is-not:** the `Views`/`Modes` enums (IDs only); the surface itself; a rendering widget. A feature group is behavior/state, not the physical control.

## If you change this

- **Hits:** activation/deactivation for every view and mode, temporary overlay behavior, shortcut/button behavior that switches groups, sibling Manager sync, observer notifications and surface refresh.
- **Does not hit:** MIDI/CC/note bindings, hardware proxy implementation, DAW data/banks, or the internal rendering/behavior of a specific view or mode (edit that card/file instead).

## Surfaces

| Surface | Role |
|---|---|
| [control-surface](../surface/control-surface.md) | reads active group for input dispatch and display/grid refresh |
| Commands / shortcuts | call `setActive`, `setTemporary`, `restore` |
| Surface observers / UI | receive active-change notifications |
| Developers / agents | edit when changing switching semantics for all views/modes |

## See

- Source: `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java`
- Source: `src/main/java/de/mossgrabers/framework/featuregroup/AbstractFeatureGroup.java`
