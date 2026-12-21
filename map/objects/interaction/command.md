---
type: object
cluster: interaction
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/command/core/TriggerCommand.java
title: Command
description: Trigger, continuous, pitchbend and aftertouch command contracts bound to hardware controls and executed against the model.
---

# Command

`TriggerCommand`, `ContinuousCommand`, `PitchbendCommand` and `AftertouchCommand` are the small action interfaces that hardware controls execute; `Abstract*Command` classes and `NopCommand` provide reusable bases.

## Why this shape

Hardware controls receive raw MIDI/pressure events, but the meaning of a press or turn depends on the controller, active view/mode and shift state. Binding controls to command interfaces (often lambdas or small classes) keeps hardware proxies decoupled from DAW logic and makes behavior testable/replaceable without changing MIDI code. Commands are created and wired in controller setup, then invoked by the bound hardware proxy or active view.

## Shape

- `@FunctionalInterface` contracts: `TriggerCommand.execute(ButtonEvent, velocity)`, `ContinuousCommand.execute(value)`, `PitchbendCommand`, `AftertouchCommand`. `src/main/java/de/mossgrabers/framework/command/core/TriggerCommand.java#execute`; `src/main/java/de/mossgrabers/framework/command/core/ContinuousCommand.java#execute`; `src/main/java/de/mossgrabers/framework/command/core/PitchbendCommand.java`; `src/main/java/de/mossgrabers/framework/command/core/AftertouchCommand.java`
- `NopCommand` implements trigger command as an intentional no-op (used e.g. for Shift button behavior). `src/main/java/de/mossgrabers/framework/command/core/NopCommand.java`; `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java#registerTriggerCommands`
- Abstract bases (`AbstractTriggerCommand`, `AbstractContinuousCommand`, `AbstractPitchbendCommand`, `AbstractAftertouchCommand`) hold model/surface/helper references. `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java`; `src/main/java/de/mossgrabers/framework/command/core/AbstractContinuousCommand.java`; `src/main/java/de/mossgrabers/framework/command/core/AbstractPitchbendCommand.java`; `src/main/java/de/mossgrabers/framework/command/core/AbstractAftertouchCommand.java`
- `AbstractTriggerCommand.execute` routes to `executeShifted` when the surface shift is held, otherwise `executeNormal`; subclasses override either. `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java#execute`; `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java#executeNormal`; `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java#executeShifted`
- Helpers can activate a preferred view for the current track. `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java#activatePreferredView`
- MPD32 commands: `MPD32PlayCommand` toggles play/stop on `DOWN` only because transport buttons do not reliably send release; Shift continues playback. `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32PlayCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32PlayCommand.java#executeShifted`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32StopCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32StopCommand.java#executeShifted`; `MPD32RecordCommand` acts on `DOWN` only: in Mix view it stops a recording clip or toggles clip launcher overdub, with Shift records a new clip, while in Arrange view it toggles arranger overdub, with Shift toggles arranger recording. `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32RecordCommand.java#executeNormal`; `src/main/java/de/mossgrabers/controller/akai/mpd32/command/trigger/MPD32RecordCommand.java#executeShifted`

## Connected to

- **owns:** executable behavior for a control or event; shift-aware dispatch for trigger commands.
- **owned-by:** created/registered in [controller-setup](../lifecycle/controller-setup.md) (`registerTriggerCommands`, `registerContinuousCommands`) or stored in feature groups.
- **joins:** [hardware-io](../surface/hardware-io.md) (controls bind and invoke commands), [control-surface](../surface/control-surface.md), [view](view.md), [mode](mode.md), [model](../daw/model.md).
- **looks-like-but-is-not:** `IHwButton`/`IHwContinuousControl` proxies (they carry/bind a command but are hardware state); a feature group (owns behavior over time, not a single event action); raw MIDI handlers.

## If you change this

- **Hits:** changing a command interface or `AbstractTriggerCommand` affects every bound control/command that uses it; changing a concrete command hits only its controller/control; changing shift routing affects all shift-aware trigger commands.
- **Does not hit:** MIDI parsing/action-matcher binding in [hardware-io](../surface/hardware-io.md), hardware proxy lifecycle, DAW model implementation, or views/modes that merely call commands.

## Surfaces

| Surface | Role |
|---|---|
| Hardware button/knob/fader proxy | invokes bound command with events |
| [control-surface](../surface/control-surface.md) | dispatches aftertouch/grid events to active view commands |
| DAW model | commands call `IModel` data/parameters/transport |
| Developers / agents | add or alter control behavior |

## See

- Source: `src/main/java/de/mossgrabers/framework/command/core/TriggerCommand.java`
- Source: `src/main/java/de/mossgrabers/framework/command/core/AbstractTriggerCommand.java`
