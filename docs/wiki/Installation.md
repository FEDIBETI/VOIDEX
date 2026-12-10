# Installation

This guide is for the first VOIDEX build, which targets **Minecraft: Java Edition 26.3**.

## Before you start

Make sure your Minecraft installation uses:

- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1 or newer
- Java 25 or newer

You will also need the matching Fabric API dependency for this build.

## Download the mod

1. Open the [latest successful GitHub Actions build](https://github.com/FEDIBETI/VOIDEX/actions/runs/48600668063).
2. Find the **Artifacts** section.
3. Download the artifact named **VOIDEX**.
4. Extract the downloaded ZIP archive. It contains the compiled mod JAR.

## Add it to Minecraft

1. Open the Minecraft game directory.
2. Find or create the `mods` folder.
3. Put the VOIDEX JAR and the required Fabric API JAR in that folder.
4. Start the Fabric profile for Minecraft 26.3.

If Minecraft fails to start, check that the game, loader, Java and dependency versions match the requirements above.

## Important

This build is specifically for 26.3. Do not assume it works on 26.4 or another Minecraft version. Compatibility for newer versions will be handled separately.
