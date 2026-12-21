# DrivenByMoss map - how to walk

Start at [AGENTS.md](AGENTS.md). Pick one cluster from its routing table, open the cluster `_index.md` only if you need to choose among cards, then open one card. Cards cite Java source by file + symbol anchor (`path#Symbol`), never by line number; verify there before editing.

## Universes

| Universe | Meaning in this map |
|---|---|
| **live** | In force on the mapped commit. Implement and cite against it. |
| **leftover** | Still present but no longer the main path. None marked in the current mapped scope. |
| **ghost** | Named or filed but not wired. None marked in the current mapped scope. |

Scope covers the shared framework, Bitwig adapters, and the MPD32 controller. MPD32 is marked **live**: branch `feat/mpd32` carries its files, its extension definition is registered in the SPI at `src/main/resources/META-INF/services/com.bitwig.extension.ExtensionDefinition`, and its setup builds in the same framework path as other controllers.

## Verification convention

`status: verified` requires a date, branch and commit plus file + symbol citations (`path#Symbol`, never line numbers); each card records the commit it was checked against (`bd60914` for the original map; `build-and-release` and the cards updated for the MPD32 record-button change re-verified at `1e856ba` on `feat/mpd32`, all dated `verified: 2026-12-20`; the MPD32 note-repeat octave-range/pressure and fader drum-rack fix cards re-verified at `1e856ba` on `feat/mpd32`, dated `verified: 2026-12-21`). `stub` means frontmatter only. `stale` means source moved; re-read the cited file and fix the card. Never mark a card verified from memory.

## Name collisions

- `de.mossgrabers.framework.*` — DAW-agnostic contracts and base classes.
- `de.mossgrabers.controller.*` — portable controller code (configuration, setup, surface, commands, metadata). It does **not** mean "Bitwig controller extension".
- `de.mossgrabers.bitwig.controller.*` — Bitwig-specific extension definitions registered in `META-INF/services/com.bitwig.extension.ExtensionDefinition`.
- `de.mossgrabers.bitwig.framework.*` — Bitwig implementations of framework interfaces (`HostImpl`, `ModelImpl`, `BitwigSetupFactory`, hardware/MIDI implementations, settings UI).
- `ControllerDefinition` (portable metadata/discovery) vs `ControllerExtensionDefinition` (Bitwig SPI adapter that creates the extension and setup).
- `IModel` (live DAW facade) vs `ModelSetup` (sizing blueprint) vs `DataSetup` (host/value-changer/color-manager constructor bundle).
- Views and modes are both feature groups; views target pads/keys/displays, modes target knobs/faders. `ViewManager` and `ModeManager` share `FeatureGroupManager`.

## Rule for cards

A card states the load-bearing why, cites source, and names first-order change impact. `Does not hit` names the obvious next noun that is the wrong one. `effects/CONTEXT.md` routes changes; it does not duplicate the cards' waterfalls.
