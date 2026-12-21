# DrivenByMoss - System map

Walkable catalog of the DrivenByMoss core framework and one worked controller (`MPD32`). Source code is the source of truth; every card cites it by file + symbol anchor (`path#Symbol`), never by line number. Use this file to choose a cluster, then open one card. Do not read the whole map.

## Scope

Mapped: shared framework (`de.mossgrabers.framework.*`), Bitwig adapters (`de.mossgrabers.bitwig.*`), and the MPD32 controller on branch `feat/mpd32`. Not mapped: the other 54 controller families. See [CONTEXT.md](CONTEXT.md) for universes, verification conventions and name collisions.

## Where things live

| Folder | What it holds |
|---|---|
| [objects/lifecycle/](objects/lifecycle/_index.md) | extension registration, setup lifecycle, definitions, configuration |
| [objects/interaction/](objects/interaction/_index.md) | feature groups, views, modes, commands |
| [objects/surface/](objects/surface/_index.md) | control surface runtime, hardware/MIDI I/O, displays/grid/color |
| [objects/daw/](objects/daw/_index.md) | DAW model facade, host services, data and banks |
| [objects/controllers/](objects/controllers/_index.md) | anatomy of a controller support package; MPD32 worked example |
| [processes/](processes/_index.md) | real movements: start extension, handle MIDI, switch view/mode, build/release |
| [effects/CONTEXT.md](effects/CONTEXT.md) | change-impact index: open these cards before changing X |
| `_templates/` | card starters: object, process, entry, CONTEXT |
| `_tools/` | `index.py` regenerates `_index.md`; `links.py` checks links and input paths |
| `_meta/schema.md` | closed node types and frontmatter fields |

## Route by question

| If the question is about | Go to | Then stop at |
|---|---|---|
| how an extension is discovered and started | [lifecycle/controller-extension.md](objects/lifecycle/controller-extension.md) | its Hits list |
| what `init()` builds and in what order | [lifecycle/controller-setup.md](objects/lifecycle/controller-setup.md) | the init order in Shape |
| metadata and hardware auto-detection | [lifecycle/controller-definition.md](objects/lifecycle/controller-definition.md) | discovery pairs in Shape |
| settings and observers | [lifecycle/configuration.md](objects/lifecycle/configuration.md) | its Hits list |
| views vs modes and why both share a manager | [interaction/feature-group.md](objects/interaction/feature-group.md) | the manager rules in Shape |
| pad/key views | [interaction/view.md](objects/interaction/view.md) | its Shape/Hits |
| knob/fader modes | [interaction/mode.md](objects/interaction/mode.md) | its Shape/Hits |
| button/knob command contracts | [interaction/command.md](objects/interaction/command.md) | its Hits list |
| how MIDI and hardware controls are represented | [surface/control-surface.md](objects/surface/control-surface.md) | its Shape |
| binding CC/notes, hardware proxies, displays | [surface/hardware-io.md](objects/surface/hardware-io.md) | bind/rebind path in Shape |
| colors, text/graphic displays, pad grid | [surface/display-and-color.md](objects/surface/display-and-color.md) | its Hits list |
| DAW state and bank windows | [daw/model.md](objects/daw/model.md) and [daw/data-tree.md](objects/daw/data-tree.md) | whichever matches the change |
| host services (scheduling, logging, factory) | [daw/host.md](objects/daw/host.md) | its Shape |
| how a controller package is put together | [controllers/controller-anatomy.md](objects/controllers/controller-anatomy.md) | the file checklist |
| a concrete minimal controller | [controllers/mpd32.md](objects/controllers/mpd32.md) | its Shape |
| opening the Nix dev shell or building/installing locally | [processes/build-and-release.md](processes/build-and-release.md) | its Steps |
| what a specific change touches | [effects/CONTEXT.md](effects/CONTEXT.md) | the listed cards' Hits lists |

## Colliding names (decide without opening a card)

| Name / package | Means |
|---|---|
| `de.mossgrabers.framework.*` | DAW-agnostic core contracts and base classes (controllers, model interfaces, views, commands, hardware proxies). |
| `de.mossgrabers.controller.<vendor>.<device>.*` | A controller implementation: portable definition, setup, surface, configuration, commands/views/modes. **Not** Bitwig-specific. |
| `de.mossgrabers.bitwig.*` | Bitwig adapters and wiring: SPI extension definition, `HostImpl`, `ModelImpl`, `BitwigSetupFactory`, `HwSurfaceFactoryImpl`, `MidiInputImpl`, settings UI. |
| `...ControllerDefinition` vs `...ControllerExtensionDefinition` | First is portable metadata/discovery (`IControllerDefinition`); second is the Bitwig SPI class extending `AbstractControllerExtensionDefinition` that creates the runtime extension. Both exist for MPD32. |
| view vs mode | Both are feature groups managed by `ViewManager`/`ModeManager`. Views own pad/keyboard/display behavior; modes own knob/fader assignments. |
| `IModel` vs `ModelSetup` vs `DataSetup` | `IModel` is the live DAW facade; `ModelSetup` is the sizing/config blueprint passed to it; `DataSetup` bundles host/value-changer/color-manager/transport constructor inputs. |
| `IHw*` vs Bitwig hardware API | `IHw*` are framework proxies created by `IHwSurfaceFactory`; Bitwig `Hardware*` objects are wrapped inside them. |

## One rule

Choose the cluster by the question, open one card, then follow its `See` link to source before editing. If a card and source disagree, source wins and the card is stale.
