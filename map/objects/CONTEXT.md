# Objects

Cards are clustered by the question an editor asks, not by folder layout in `src/`. Open one card; source remains the truth.

| Cluster | Answers |
|---|---|
| [lifecycle](lifecycle/_index.md) | How a controller extension is discovered, constructed, initialized, configured, flushed and shut down. |
| [interaction](interaction/_index.md) | How views, modes, feature groups and commands model user-facing behavior. |
| [surface](surface/_index.md) | How a hardware surface, its MIDI bindings, controls, displays, grid and colors exist at runtime. |
| [daw](daw/_index.md) | How the DAW facade, host services and data/bank tree expose project state to controllers. |
| [controllers](controllers/_index.md) | What files make up one controller support package, with MPD32 as a worked example. |

Universes: `live` (in force), `leftover` (no longer main path), `ghost` (named, not wired). All cards currently mapped are `live` on branch `feat/mpd32`. See [CONTEXT.md](../CONTEXT.md).
