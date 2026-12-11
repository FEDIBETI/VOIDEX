# Installation

The current development target for VOIDEX is **Minecraft: Java Edition 26.4**.

## Before you start

Use a Minecraft 26.4 Fabric installation with:

- Fabric Loader 0.20.1 or newer
- Java 25 or newer
- Fabric API **0.169.3+26.4** or a newer compatible 26.4 release

## Download the mod

1. Open the [VOIDEX GitHub Actions page](https://github.com/FEDIBETI/VOIDEX/actions).
2. Open the latest build run and confirm its conclusion is **Success**.
3. Find the **Artifacts** section.
4. Download the artifact named **VOIDEX**.
5. Extract the ZIP archive to get the compiled mod JAR.

Do not use an artifact from a failed or still-running build.

## Add it to Minecraft

1. Open your Minecraft game directory.
2. Find or create the `mods` folder.
3. Put the VOIDEX JAR and the matching Fabric API JAR in that folder.
4. Start the Fabric profile for Minecraft 26.4.

## Important

VOIDEX is being migrated from 26.3. Treat the 26.4 build as a development build until its CI build succeeds and it has been checked in-game. Do not assume a JAR built for 26.3 works on 26.4.
