---
type: object
cluster: surface
universe: live
status: verified
verified: 2026-12-21
branch: feat/mpd32
commit: 1e856ba
entity: src/main/java/de/mossgrabers/framework/controller/color/ColorManager.java
title: Display, grid and color
description: Abstract text/graphic displays, pad grid and light guide, plus color-index mapping from semantic keys to controller colors.
---

# Display, grid and color

`IDisplay` / `ITextDisplay` / `IGraphicDisplay`, `IPadGrid` / `ILightGuide`, and `ColorManager` / `ColorEx` / `IGraphicsContext` form the output-side abstractions used by surfaces and views.

## Why this shape

Output hardware varies widely: some controllers have text cells, some graphical displays, some pad grids with RGB LEDs, some no output at all. Views render semantic content into buffers/grid updates and look up semantic color keys; `ColorManager` translates those keys to controller-specific color indices and RGB values. This keeps view logic independent of a device's color palette and display protocol. Surfaces with no output (like MPD32) still compile against the same abstractions by using no displays and an all-black palette.

## Shape

- `IDisplay` is the base display interface; `ITextDisplay` addresses rows/columns/cells/blocks, supports `writeLine`, `flush` and `forceFlush`, and binds an `IHwTextDisplay` proxy. `src/main/java/de/mossgrabers/framework/controller/display/IDisplay.java:12`; `src/main/java/de/mossgrabers/framework/controller/display/ITextDisplay.java:15`, `:22`, `:30`, `:60`, `:71`, `:82`, `:92`, `:129`, `:137`, `:147`, `:153`, `:159`, `:167`
- `IGraphicDisplay` extends `IDisplay` for graphical output and uses bitmap/canvas types; `IGraphicsContext` exposes drawing primitives such as `fillRectangle`. `src/main/java/de/mossgrabers/framework/controller/display/IGraphicDisplay.java:28`; `src/main/java/de/mossgrabers/framework/graphics/IGraphicsContext.java:15`, `:26`
- `IPadGrid` extends `ILightGuide` as the abstract pad grid; `ILightGuide` controls LEDs above keys with `light(note, color)` variants. `src/main/java/de/mossgrabers/framework/controller/grid/IPadGrid.java:12`; `src/main/java/de/mossgrabers/framework/controller/grid/ILightGuide.java:12`, `:20`, `:31`
- `ColorManager` registers key→color-index mappings and color-index→RGB colors; `getColorIndex` errors on missing keys, `registerColor` checks index range 0..127. `src/main/java/de/mossgrabers/framework/controller/color/ColorManager.java:20`, `:39-56`, `:65-83`, `:92-97`, `:107-109`
- `ColorEx` holds RGB constants (black/white/grays/red/etc.) used across colors and graphics. `src/main/java/de/mossgrabers/framework/controller/color/ColorEx.java:12-28`
- MPD32 has no color output: setup registers off/on/hi button states to index 0 and color 0 to black; its surface passes no output/pad grid. `src/main/java/de/mossgrabers/controller/akai/mpd32/MPD32ControllerSetup.java:66-71`; `src/main/java/de/mossgrabers/controller/akai/mpd32/controller/MPD32ControlSurface.java:82-85`

## Connected to

- **owns:** display buffers, pad-grid/light-guide abstractions, semantic-color to device-color mapping.
- **owned-by:** color manager created in [controller-setup](../lifecycle/controller-setup.md) and passed to model/surface; displays/pads held by [control-surface](control-surface.md).
- **joins:** [view](../interaction/view.md) (draws grid/display), [hardware-io](hardware-io.md) (light/display proxies), [model](../daw/model.md) (provides ColorManager/scales).
- **looks-like-but-is-not:** `java.awt.Color`/Bitwig `Color` (wrapped/represented by `ColorEx`); `IHwLight`/`IHwTextDisplay` proxies (hardware side); `ColorManager` is not a DAW color picker.

## If you change this

- **Hits:** changing `ColorManager` key/index registration or `ColorEx` constants affects every controller's LED/color resolution; changing `ITextDisplay`/`IGraphicDisplay` contracts hits implementations and views that draw; changing MPD32 palette affects no visible output.
- **Does not hit:** MIDI input handling/bindings, feature-group activation, DAW model/bank data, or controllers without displays/LEDs (including MPD32).

## Surfaces

| Surface | Role |
|---|---|
| Views/displays | write text/graphics/pad colors to display/pad abstractions |
| Hardware proxies via [hardware-io](hardware-io.md) | forward light/display state to hardware |
| Users | see display text, pad colors and LED states |
| Developers / agents | edit palette mapping or display/grid contracts |

## See

- Source: `src/main/java/de/mossgrabers/framework/controller/color/ColorManager.java`
- Source: `src/main/java/de/mossgrabers/framework/controller/display/ITextDisplay.java`
