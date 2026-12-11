# Troubleshooting

## The game does not launch

- Confirm that you're using Minecraft Java Edition 26.4.
- Confirm that Fabric Loader 0.20.1 or newer is selected.
- Make sure Java 25 or newer is being used.
- Install Fabric API 0.169.3+26.4 or a newer compatible 26.4 release.
- Remove duplicate or incompatible copies of the mod from the `mods` folder.

## RCTRL does not open the menu

Another mod or application may already be using Right Control. Check your keybinds and look for the VOIDEX menu binding. If needed, temporarily disable conflicting keybinds.

## Ping displays a placeholder

Ping information may not be available in some connection states, including when you're not connected to a server.

## I downloaded the wrong file

The GitHub Actions artifact downloads as a ZIP archive. Extract it first, then place the JAR inside your Minecraft `mods` folder.

## A 26.3 build does not work on 26.4

That is expected for a version-specific build. Use a VOIDEX artifact built for Minecraft 26.4.

## Still stuck?

Open an issue on the [VOIDEX GitHub repository](https://github.com/FEDIBETI/VOIDEX) and include your Minecraft version, Fabric Loader version and relevant error message. Avoid posting private account information.
