# VOIDEX

VOIDEX is a client-side Minecraft Java mod built with Fabric. It combines a compact HUD, toggleable utility modules, and a customizable ClickGUI.

The current development target is **Minecraft: Java Edition 26.4**.

## Getting started

- Press **Right Control (RCTRL)** in-game to open or close the ClickGUI.
- Switch between HUD, Player, Visuals, and Misc categories.
- Toggle modules independently.
- The menu is designed to stay open without pausing the game.

## Included modules

- **FPS** — current frame rate.
- **Ping** — connection latency when server information is available.
- **Coordinates** — current block X, Y, and Z.
- **Armor Status** — equipped armor and remaining durability.
- **Food Stats** — hunger and saturation values.
- **Speed** — estimated horizontal movement speed.
- **Facing** — cardinal direction.
- **Clock** — local computer time.
- **Fullbright** — increases world brightness while enabled and restores the previous setting when disabled.

## ClickGUI

The current redesign uses the Eclipse dark interface with an Electric Blue accent, category tabs, module search, an active-module counter, a module details panel, theme presets, a pulsing header accent, and a resize handle. Some interactions and settings still need in-game verification and refinement.

## Compatibility target

| Component | Version |
| --- | --- |
| Minecraft: Java Edition | 26.4 |
| Mod loader | Fabric |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.169.3+26.4 or newer compatible 26.4 build |
| Java | 25 or newer |

VOIDEX is being migrated from Minecraft 26.3. A successful CI build confirms compilation; it does not replace testing in a real Minecraft 26.4 installation.

## Building from source

You'll need JDK 25 and an internet connection for Gradle to download the required dependencies.

```sh
gradle build
```

The compiled JAR will be in `build/libs/`.

## Documentation

See the [project documentation](docs/wiki/Home.md) for installation, controls, modules, and troubleshooting.

## License

See [LICENSE](LICENSE) for the terms that apply to this project.
