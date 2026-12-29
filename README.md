# Shuden: The Last Passage
An original anomaly-spotting horror mod for Minecraft Java 1.21.11 (Fabric). The last train has gone.
Climb from B7 to the surface: **turn back if something is wrong, keep going if nothing is.**

## Status
The game logic is unit tested. The mod has **not** been compiled against Minecraft or played yet.

## Build
- Easiest: push this folder to a GitHub repository, open the Actions tab, download `shuden-mod`.
- Or locally with JDK 25: `./gradlew build` (Windows: `gradlew.bat build`), then take the jar without `-sources` from `build/libs/`.

If the build stops on a version number, take the current values from https://fabricmc.net/develop and edit `gradle.properties`.

## Play
1. Install Fabric Loader and Fabric API for 1.21.11, then put the jar in `mods/`.
2. Make a new **superflat, Peaceful** world used only for this mod. It builds at x=30000, y=200, z=30000 and overwrites blocks there.
3. Choose **Start Game** in the menu, or run `/shuden start`. Leave with `/shuden stop`.

Multiplayer: install on server and clients. Players share one run, and the first to reach an end decides.

## Test checklist
- Menu opens on joining a world; all four entries work.
- HUD hides in the passage and returns after leaving.
- Each anomaly (single player, after starting): `/shuden test <id>`; ids are in `Scene.java`.
- Cleaner's limbs move smoothly; footsteps and ambience play.
- Wrong choice returns to B7; seven correct choices reach the surface.
- Leave, disconnect and rejoin mid-run; position and game mode should be restored.
