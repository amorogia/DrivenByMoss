---
type: object
cluster: lifecycle
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/configuration/Configuration.java
title: Configuration
description: Per-controller settings model and observer registry exposed through Bitwig global and document settings UI.
---

# Configuration

`Configuration` / `AbstractConfiguration` holds a controller's user settings, registers them with Bitwig's global or document settings UI, and notifies registered setting observers when values change.

## Why this shape

Settings belong to one controller but are surfaced in two Bitwig scopes (global preferences and document/project state). Keeping one configuration object passed to model, surface and commands lets them read current values directly while observers react to changes without direct UI coupling. `init` is separate from construction so settings are only registered once host settings UIs exist.

## Shape

- `Configuration` contract includes `init(globalSettings, documentSettings)`, setting observer add/remove/notify/clear, and typed getters for hundreds of per-controller options. `src/main/java/de/mossgrabers/framework/configuration/Configuration.java`
- `AbstractConfiguration` constructor takes `IHost`, `IValueChanger` and arpeggiator modes; stores them and initializes `Views`. `src/main/java/de/mossgrabers/framework/configuration/AbstractConfiguration.java#AbstractConfiguration`
- Observer registry is a map of setting ID → observers: `addSettingObserver`, `removeSettingObserver`, `clearSettingObservers`; `notifyAllObservers` runs callbacks. `src/main/java/de/mossgrabers/framework/configuration/AbstractConfiguration.java#addSettingObserver`; `src/main/java/de/mossgrabers/framework/configuration/AbstractConfiguration.java#notifyAllObservers`
- `AbstractControllerSetup.initConfiguration()` calls `configuration.init(globalSettings, documentSettings)` first in `init()`; `exit()` clears observers. `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#initConfiguration`; `src/main/java/de/mossgrabers/framework/controller/AbstractControllerSetup.java#exit`
- `SettingsUIImpl` implements the settings UI over Bitwig `ControllerHost` preferences/document state and is constructed separately for each scope in the extension definition. `src/main/java/de/mossgrabers/bitwig/framework/configuration/SettingsUIImpl.java`; `src/main/java/de/mossgrabers/bitwig/controller/akai/mpd32/MPD32ControllerExtensionDefinition.java#getControllerSetup`
- MPD32 registers only exclude-deactivated-items (global) and note repeat (document), with the note-repeat octave range pinned to `0`. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32Configuration.java#init`

## Connected to

- **owns:** user-facing settings values, settings UI registration, setting-change observers.
- **owned-by:** [controller-setup](controller-setup.md) creates it and passes it to model/surface/commands.
- **joins:** [model](../daw/model.md) (receives configuration), [control-surface](../surface/control-surface.md), and views/modes/commands that read settings.
- **looks-like-but-is-not:** `ISettingsUI` / `SettingsUIImpl` (the Bitwig settings dialog adapter); `ModelSetup` (model sizing, not user preferences); `ModelSetup` changes do not change settings.

## If you change this

- **Hits:** settings registration order, IDs/defaults, observer lifecycle, and any command/view/setup that reads that setting. Adding a setting can affect MPD32 only when its `MPD32Configuration.init` registers it.
- **Does not hit:** MIDI bindings by themselves, DAW model construction (`ModelImpl`), or hardware proxies; those only change if code consuming the setting changes.

## Surfaces

| Surface | Role |
|---|---|
| Bitwig preferences / document state (outside repo via `SettingsUIImpl`) | stores setting widgets/values |
| Controller setup, commands, views, modes | read settings and register observers |
| Users | change global/document settings in Bitwig |

## See

- Source: `src/main/java/de/mossgrabers/framework/configuration/AbstractConfiguration.java`
- Source: `src/main/java/de/mossgrabers/framework/configuration/Configuration.java`
