---
type: object
cluster: daw
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/daw/data/IItem.java
title: Data tree and banks
description: Item/channel/device/parameter contracts and bank windows exposing DAW collections to controllers with observers and paging.
---

# Data tree and banks

The DAW data contracts (`IItem`, `IChannel`, `ITrack`, `IDevice`, `ICursor`, `IParameter`, etc.) and their bank interfaces (`IBank<T>`, `ITrackBank`, `ISlotBank`, `IParameterBank`, `IDrumPadBank`, ...) are the object tree controllers traverse to read and change project state.

## Why this shape

A controller only sees a page/window of a potentially large DAW structure. Banks model that window with a fixed page size, item access, selection/scrolling and observer callbacks, while item interfaces expose existence, names, selection and typed operations. Cursors (`ICursorTrack`, `ICursorDevice`, `ICursor`) represent the current focus separately from the bank window, so views/commands can follow the user's selected track/device while still paging through collections. Interfaces keep Bitwig `Track`/`Device`/`Parameter` implementations behind the framework boundary.

## Shape

- `IItem` is the base: existence, index/position, name, selection state, observers. `src/main/java/de/mossgrabers/framework/daw/data/IItem.java:17`, `:24`, `:32`, `:40`
- `IChannel` extends `IItem` with activation, channel type, volume/pan/send parameters and related state; `ITrack` extends `IChannel` with arm/monitor/group/crossfade/quantization operations. `src/main/java/de/mossgrabers/framework/daw/data/IChannel.java:19`, `:26-42`; `src/main/java/de/mossgrabers/framework/daw/data/ITrack.java:19`, `:40-239`
- `IDevice` extends `IItem`; `ICursor` exposes previous/next selection/navigation; `ICursorDevice` extends `ISpecificDevice` and `ICursor` and adds a sibling device bank and slot chains. `src/main/java/de/mossgrabers/framework/daw/data/IDevice.java:12`, `:25`; `src/main/java/de/mossgrabers/framework/daw/data/ICursor.java:12`, `:19-46`; `src/main/java/de/mossgrabers/framework/daw/data/ICursorDevice.java:15`, `:34-42`
- `IParameter` extends `IItem` and exposes increment/displayed value/editing operations. `src/main/java/de/mossgrabers/framework/parameter/IParameter.java:16`, `:23`, `:31`
- `IBank<T>` extends `IObserverManagement` and defines page size, item count, item access, selection/selection observers, page observers, scrolling/selection navigation and skip-disabled behavior. `src/main/java/de/mossgrabers/framework/daw/data/bank/IBank.java:23`, `:30`, `:38`, `:46`, `:55`, `:63`, `:79`, `:95`, `:141-229`
- Specialized banks: `ITrackBank` extends `IChannelBank<ITrack>`; `ISlotBank` extends `IBank<ISlot>`; `IParameterBank` extends `IBank<IParameter>`; `IDrumPadBank` extends `ILayerBank`; `ISceneBank`, `IDeviceBank`, `IMarkerBank`, `IParameterPageBank` also extend `IBank`. `src/main/java/de/mossgrabers/framework/daw/data/bank/ITrackBank.java:22`; `src/main/java/de/mossgrabers/framework/daw/data/bank/ISlotBank.java:17`; `src/main/java/de/mossgrabers/framework/daw/data/bank/IParameterBank.java:16`; `src/main/java/de/mossgrabers/framework/daw/data/bank/IDrumPadBank.java:18`; `src/main/java/de/mossgrabers/framework/daw/data/bank/ILayerBank.java:15`; `src/main/java/de/mossgrabers/framework/daw/data/bank/ISceneBank.java:15`; `src/main/java/de/mossgrabers/framework/daw/data/bank/IDeviceBank.java:15`; `src/main/java/de/mossgrabers/framework/daw/data/bank/IMarkerBank.java:15`; `src/main/java/de/mossgrabers/framework/daw/data/bank/IParameterPageBank.java:12`
- Shared bank bases: `AbstractBank<T>` and `AbstractItemBank<T>`; Bitwig implementations include `TrackBankImpl`, `DeviceBankImpl`, `TrackImpl`, `DeviceImpl`, `SlotImpl`, `CursorTrackImpl`. `src/main/java/de/mossgrabers/framework/daw/data/bank/AbstractBank.java:24`; `src/main/java/de/mossgrabers/framework/daw/data/bank/AbstractItemBank.java:22`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/TrackImpl.java:40`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/DeviceImpl.java:19`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/SlotImpl.java:22`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/CursorTrackImpl.java:30`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/bank/TrackBankImpl.java:24`; `src/main/java/de/mossgrabers/bitwig/framework/daw/data/bank/DeviceBankImpl.java:24`
- MPD32 uses cursor-track or triggered/selected-drum-pad volume/pan/send bank items (faders rebind on drum-pad selection/trigger and Shift), cursor-device parameter bank and drum pad bank (scrolling/indication). `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java:253-284`, `:287-327`, `:161-166`, `:372-389`

## Connected to

- **owns:** DAW data/item contracts and bank window/observer contracts.
- **owned-by:** exposed by [model](model.md) (IModel getters) and implemented under `de.mossgrabers.bitwig.framework.daw.data`.
- **joins:** [model](model.md), [command](../interaction/command.md) (parameters), [view](../interaction/view.md)/[mode](../interaction/mode.md), [mpd32](../controllers/mpd32.md) (cursor track/device/drum/parameter banks).
- **looks-like-but-is-not:** `ModelSetup` (bank sizing blueprint); `IValueChanger` (value scaling); Bitwig `Track`/`Device` API; a flat list (banks are windows with selection/page semantics).

## If you change this

- **Hits:** changing `IBank`/`AbstractBank` affects all banks and controllers that page/select; changing `IItem`/`IChannel`/`ITrack`/`IParameter` contracts hits implementations and every command/view/mode using them; changing Bitwig item/bank implementations affects runtime state for all controllers.
- **Does not hit:** hardware bindings/MIDI dispatch, host services, view/mode activation state, or extension discovery. Changing a controller's use of a bank (e.g. MPD32 drum mapping) does not change the bank contract.

## Surfaces

| Surface | Role |
|---|---|
| Commands/views/modes | read and manipulate items/parameters through banks/cursors |
| [model](model.md) accessors | return current track/device/scene/slot banks and cursors |
| Bitwig project state (outside repo) | underlying tracks, devices, parameters, clips, scenes |
| Observers | receive selection/page/value changes |

## See

- Source: `src/main/java/de/mossgrabers/framework/daw/data/IItem.java`
- Source: `src/main/java/de/mossgrabers/framework/daw/data/bank/IBank.java`
