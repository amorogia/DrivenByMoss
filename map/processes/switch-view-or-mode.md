---
type: process
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
title: Switch view or mode
description: A command or surface action activates, temporarily overlays or restores a feature group, updating sibling managers and view refresh.
consumes: [../objects/interaction/feature-group.md, ../objects/interaction/command.md]
produces: [../objects/interaction/view.md, ../objects/interaction/mode.md]
---

# switch-view-or-mode

A feature-group change request selects a new view or mode (or a temporary overlay), runs deactivate/activate hooks, synchronizes connected managers, notifies observers, and refreshes the active view's controls/grid.

## Input → Movement → Output

A command or controller logic calls `ViewManager`/`ModeManager` `setActive`, `setTemporary` or `restore` with an enum ID. The manager validates the ID, deactivates the current temporary/active group, records previous/active state, invokes the new group's `onActivate`, optionally syncs connected managers, and notifies listeners. The output is a new active group whose activation hooks and next surface refresh update controls, notes and grid drawing.

## Why this shape

Views and modes share switching behavior but have different roles. Centralizing activation in `FeatureGroupManager` gives temporary overlays and restore semantics, previous-ID history, sibling synchronization and observer notifications once. The surface can then ask only "what is active?" when routing grid notes or requesting redraws instead of tracking transitions itself.

## Steps

1. During setup `init()`, `createModes` runs after the surface, `createObservers` runs next, then `createViews`; controllers register instances with their manager (`FeatureGroupManager.register`). `ViewManager.register` additionally calls `view.onDeactivate()` so a view starts inactive. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#init`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#register`; `src/main/java/de/mossgrabers/framework/featuregroup/ViewManager.java#register`
2. A command invokes a manager transition. `setActive(id)` delegates to the private implementation; `setTemporary(id)` overlays a group; `AbstractTriggerCommand.activatePreferredView` shows the common pattern of activating a view and storing it as preferred for the current track. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setActive`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setTemporary`; `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java#activatePreferredView`
3. `setActive` resolves null to default, returns early if already active, deactivates the current active/temporary group, clears temporary state, saves previous ID, sets active ID, calls the new group's `onActivate`, syncs connected managers when requested, and notifies observers. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setActive`
4. `setTemporary` deactivates current group, sets `temporaryID`, and activates it without changing `activeID`; `restore` returns to the stored active/previous group. `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#setTemporary`; `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java#restore`
5. The new view's `onActivate` updates note mapping (`AbstractView`); a mode runs its own `onActivate` hook. `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#onActivate`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractMode.java#onActivate`
6. Surface refresh reads the active view: `updateViewControls` calls `updateControlSurface` and `updateGrid` calls `drawGrid`; grid input goes to the active view. `src/main/java/de/mossgrabers/framework/controller/AbstractControlSurface.java#handleNoteOn`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#updateControlSurface`; `src/main/java/de/mossgrabers/framework/featuregroup/AbstractView.java#drawGrid`
7. MPD32 does not participate: its setup does not override `createViews`/`createModes` (both base no-ops) and it has no modes ("hard wired"). `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createViews`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#createModes`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerContinuousCommands`

## If you change this

- **Hits:** changing `FeatureGroupManager` activation/temporary/restore/observer logic hits every view and mode switch on every controller; adding/removing view/mode registrations changes only that controller; changing `AbstractView.onActivate` affects all views; changing `AbstractMode` hooks affects all modes.
- **Does not hit:** MIDI input dispatch/binding, hardware proxy creation, DAW model/bank data, color mapping, or MPD32 (no views/modes registered). Editing one concrete view's drawing or one mode's parameter binding does not change switching rules.

## Surfaces

| Surface | Role |
|---|---|
| Commands / controller logic | call `setActive`, `setTemporary`, `restore` |
| `ViewManager` / `ModeManager` | hold feature groups and activation state |
| Surface observers / refresh | receive notifications and redraw active view |
| Users | switch views/modes via buttons/pads/controls |

## See

- Objects: [feature-group](../objects/interaction/feature-group.md), [command](../objects/interaction/command.md), [view](../objects/interaction/view.md), [mode](../objects/interaction/mode.md)
- Source: `src/main/java/de/mossgrabers/framework/featuregroup/FeatureGroupManager.java`
