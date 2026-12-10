# VOIDEX

**VOIDEX** is a client-side Fabric mod for Minecraft: Java Edition **26.3**, built around a dark black-and-purple HUD and a toggleable in-game module menu.

## Current project configuration

- **Minecraft:** Java Edition 26.3
- **Mod loader:** Fabric
- **Menu keybind:** Right Control (RCTRL)
- **Theme:** Dark charcoal with purple accents
- **Build:** Java 25 / Gradle

## Implemented modules

### HUD
- **FPS** — current frames per second.
- **Ping** — server latency in milliseconds.
- **Coordinates** — current X, Y and Z block position.
- **Armor Status** — equipped armor and remaining durability.
- **Food Stats** — hunger level and saturation.

### Visuals
- **Fullbright** — enhanced full-bright world lighting using the Minecraft 26.3 lightmap rendering state. The module restores the previous gamma value when disabled.

## ClickGUI

Open the module menu with **RCTRL**. Modules can be toggled independently from the sidebar categories. The menu shows each category's enabled-module count and the selected category's active/total count.

## Build verification

GitHub Actions builds the mod with Java 25 and uploads the compiled JAR as a workflow artifact.

Latest verified build: [GitHub Actions run](https://github.com/FEDIBETI/VOIDEX/actions/runs/48598688065).

To build locally, use:

```sh
./gradlew build
```

The compiled mod JAR is produced in `build/libs/`.

## Planned improvements

- More Player and Misc modules.
- Additional HUD elements and layout customization.
- Configurable module settings and visual themes.
- Persistent settings between game launches.

VOIDEX is under active development. Features listed under **Implemented modules** have passed the project CI build; planned improvements are not yet implemented.
