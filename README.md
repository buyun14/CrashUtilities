# CrashUtilities
Minecraft Mod Utilities for Server Owner

Desciption on:
https://www.curseforge.com/minecraft/mc-mods/crash-utilities

## Minecraft 26.3 (Fabric)

This branch is the **Fabric** port of Crash Utilities for Minecraft 26.3.

Build with JDK 25 using `./gradlew build`. The mod JAR is written to `build/libs` and
requires Fabric Loader 0.20.1 or newer plus Fabric API 0.169.4+26.3 for Minecraft 26.3.

The NeoForge version of this mod lives on the `master` branch.

### Differences to the NeoForge build

* The server config is a plain TOML file at `config/crashutilities-server.toml`. It keeps
  the same sections and keys as the NeoForge `crashutilities-server.toml`, so an existing
  config file can be copied over. It is reloaded on every datapack reload (`/reload`).
* Curios is NeoForge/Forge only, so the inventory screens and `/cu i read` no longer show
  Curios slots.
* The open-GUI keybind is `U` while holding <kbd>Ctrl</kbd> (Fabric key mappings have no
  modifier support, the modifier is checked when the key is pressed).
* The client GUI, all commands and the chunk/entity/block entity tooling work as before.

### Access widener

The NeoForge access transformer was replaced by
`src/main/resources/crashutilities.accesswidener`, which is declared in `fabric.mod.json`.
