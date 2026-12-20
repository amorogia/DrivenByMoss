---
type: process
status: verified
verified: 2026-12-20
branch: feat/mpd32
commit: 1e856ba
title: Build and release
description: Maven compiles Java 21 sources, shades dependencies, renames the jar to a .bwextension and assembles the install zip.
consumes: [../objects/controllers/controller-anatomy.md]
produces: [../objects/lifecycle/controller-extension.md]
---

# build-and-release

The local Nix flake opens a JDK 21/Maven/Git dev shell; Maven resolves dependencies, compiles and shades the Java 21 extension, copies the jar to a `.bwextension`, assembles a release zip with manual/license/resources, and the release scripts target the Bitwig extension directory.

## Input → Movement → Output

Source, `flake.nix`/`.envrc` (dev shell), `pom.xml`, the assembly descriptor and release scripts drive Maven through compile, jar manifest, shade, copy-rename, license collection and assembly. The shaded jar is renamed to `DrivenByMoss.bwextension` in `${bitwig.extension.directory}`; the assembly zip includes that file, `LICENSE`, the manual, `THIRD-PARTY.txt` and `resources/`. The output is an installable Bitwig extension package/zip that Bitwig loads from its extension directory.

## Why this shape

Bitwig loads a single `.bwextension` artifact containing the extension definitions and bundled libraries, while the repository keeps readable Java sources and separate resources. The jar manifest carries implementation version so controller definitions report the package version, the shade plugin merges runtime dependencies but excludes Bitwig's extension API, and the assembly zip adds legal/manual/resources files for distribution. Platform release scripts only select JDK 21 and run the same Maven goal list with the output directory override. A local Nix flake pins JDK 21, Maven and Git and exports `JAVA_HOME` for Linux development; `.envrc` can load that shell through direnv.

## Steps

1. Open the dev shell from the repo root with `nix develop` (or `direnv allow`, which reads `.envrc:1` `use flake`). The flake defines the `x86_64-linux` `devShells.default` with JDK 21, Maven and Git, exports `JAVA_HOME`, and prints build/install commands. `flake.nix:16-32`; `.envrc:1`. Note `.gitignore:15` ignores `flake.nix`, so do not assume every clone includes it.
2. `pom.xml` declares project version `26.7.3` and repositories for the repo-local Maven repository, Maven Central and Bitwig; it depends on `com.bitwig:extension-api:21` plus runtime libraries. `pom.xml:5-9`, `:22-37`, `:39-76`
3. Compile uses Maven compiler plugin with source/target Java 21; an enforcer plugin requires Maven ≥3.9.0. `pom.xml:104-126`, `:82-102`
4. The jar plugin enables default implementation entries in the manifest; `DefaultControllerDefinition.getVersion` reads the package implementation version for extension metadata. `pom.xml:128-139`; `src/main/java/de/mossgrabers/framework/controller/DefaultControllerDefinition.java:80-83`
5. The shade plugin runs at package phase, excludes `com.bitwig:extension-api` and filters `META-INF` from bundled libraries. `pom.xml:141-192`
6. The copy-rename plugin runs at install phase and copies `target/<finalName>.jar` to `${bitwig.extension.directory}/DrivenByMoss.bwextension`. `pom.xml:194-211`
7. The license plugin collects third-party licenses; the assembly plugin packages `src/assembly/dep.xml`. `pom.xml:243-263`, `:213-230`; `src/assembly/dep.xml:1-36`
8. The assembly descriptor produces a zip containing `LICENSE*`, `DrivenByMoss-Manual.pdf`, `THIRD-PARTY.txt`, `*.bwextension` from the extension directory, and `resources/`. `src/assembly/dep.xml:3-35`
9. Build inside the shell with `mvn clean install package -Dbitwig.extension.directory=target` (the same command the flake shell prints); install into Bitwig with `mvn clean install -Dbitwig.extension.directory="$HOME/Bitwig Studio/Extensions"`. Without an interactive shell, use `nix develop --command <mvn command>`. Platform scripts set JDK 21 and run the build command; the README directs developers to run `mvn install` and install using the manual. `flake.nix:30-31`; `release-linux.sh:1-10`; `release-macos.sh:1-2`; `release-windows.cmd:1-2`; `README.md:4-14`

## If you change this

- **Hits:** changing the version affects artifact naming and controller-reported version; changing `pom.xml` dependencies/plugins or `dep.xml` affects every packaged controller and the installable zip; changing `${bitwig.extension.directory}` or copy-rename output changes where `.bwextension` lands; adding resources changes packaged contents; changing `flake.nix` or `.envrc` changes the local JDK/Maven dev shell only.
- **Does not hit:** controller runtime bindings/views/modes or DAW model behavior (unless dependencies/API change), SPI registration itself, or other controllers' source. It also does not update Bitwig's out-of-tree extension directory unless the copied `.bwextension`/zip is installed there.

## Surfaces

| Surface | Role |
|---|---|
| Maven + JDK 21 + repositories | build dependencies and artifacts |
| Nix flake / direnv (`flake.nix`, `.envrc`) | provides the JDK 21/Maven/Git shell and `JAVA_HOME` |
| Bitwig Studio extension directory (outside repo) | consumes installed `.bwextension`/release zip |
| Distributors/users | download zip and follow manual install steps |
| Release scripts (Linux/macOS/Windows) | invoke clean install package with target directory |

## See

- Objects: [controller-anatomy](../objects/controllers/controller-anatomy.md), [controller-extension](../objects/lifecycle/controller-extension.md)
- Source: `pom.xml`
- Source: `src/assembly/dep.xml`
- Source: `flake.nix`
