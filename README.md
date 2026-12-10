# VOIDEX

VOIDEX is a small client-side Minecraft mod made to keep useful information close at hand without covering the screen. It brings together a compact HUD and a simple module menu, using a dark interface with purple accents.

The first release is being built for **Minecraft: Java Edition 26.3** with **Fabric**.

## Getting started

- Press **Right Control (RCTRL)** in-game to open or close the module menu.
- Choose a category from the sidebar.
- Select a module to turn it on or off.
- The menu can be used while playing; it does not pause the game.

## What's included

### HUD modules

- **FPS** — shows your current frame rate.
- **Ping** — shows your connection latency when server information is available.
- **Coordinates** — displays your current block X, Y and Z coordinates.
- **Armor Status** — shows equipped armor and its remaining durability.
- **Food Stats** — displays your hunger and saturation values.
- **Speed** — estimates horizontal movement speed from player velocity.
- **Facing** — shows the cardinal direction you're looking.
- **Clock** — displays your computer's local time.

### Visual module

- **Fullbright** — makes the world brighter while enabled and restores the previous brightness setting when switched off.

## Compatibility

| Component | Version |
| --- | --- |
| Minecraft: Java Edition | 26.3 |
| Mod loader | Fabric |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |

This build targets **26.3**. It has not been declared compatible with 26.4; we'll handle that as a separate update rather than rushing the first release.

## Build status

The latest GitHub Actions run completed successfully, including the JAR upload:

[View the successful build](https://github.com/FEDIBETI/VOIDEX/actions/runs/48600668063)

Open the run's **Artifacts** section and download the `VOIDEX` artifact. Extract the ZIP to get the mod JAR.

A successful CI build confirms that the project compiles. It does not replace testing the mod in a real Minecraft installation, so in-game verification is still part of the first-release checklist.

## Building from source

You'll need JDK 25 and an internet connection for Gradle to download the required build dependencies.

```sh
./gradlew build
```

On Windows, use:

```powershell
.\gradlew.bat build
```

The compiled JAR will be in `build/libs/`.

## Project notes

VOIDEX is still an early project. The goal for this first build is to get the core menu and HUD modules working cleanly before adding larger features such as draggable HUD layouts, saved settings, and more customization.

For setup help and module notes, see the [project wiki](docs/wiki/Home.md).

## License

See [LICENSE](LICENSE) for the terms that apply to this project.
