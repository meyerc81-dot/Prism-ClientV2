# Prism Client (Fabric, Minecraft 1.21.4)

Visual-only client mod. No hacks.

- Clean HUD: FPS, CPS, coordinates, clock, WASD keystrokes
- Custom sky colors (5 presets) and a built-in resource pack (custom sun, moon, clouds), always on
- Press L in game to open the menu

## Install
Drop the jar into `.minecraft/mods` along with Fabric Loader and Fabric API (1.21.4).

## Get the jar without installing anything
1. Create a GitHub repo and upload this whole folder (including the .github folder).
2. Open the Actions tab, run "Build Prism Client".
3. Download the artifact "prism-client-jar" and unzip it.

## Build locally
`gradle build` (Java 21), jar ends up in build/libs/.
