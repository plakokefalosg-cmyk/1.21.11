# Valkyr Client — Minecraft 1.21.11 (Fabric)

Client-side HUD and utility mod. This port targets Minecraft 1.21.11, Fabric Loader 0.20.1, Fabric API 0.141.1+1.21.11, and Java 21.

## Build

Use JDK 21 and Gradle 9.2.1 or run the included GitHub Actions workflow.

    gradle build

The built mod JAR is written to `build/libs/`. Put the JAR in the instance `mods` folder together with Fabric API. Do not put the source ZIP in `mods`.

## Controls

- Right Shift: open the menu
- C: hold to zoom
- G: toggle sneak helper
- N: waypoint key

The in-game menu key can also be changed under Options → Controls → Key Binds → Valkyr Client.

## Compatibility note

The project source has been retargeted to 1.21.11 and its Fabric metadata declares the 1.21.11 client entrypoint. A successful build and an in-game launch are still required to verify every Minecraft/Fabric API call; this environment does not have Gradle installed and cannot download it, so I cannot honestly certify a compiled JAR here.
