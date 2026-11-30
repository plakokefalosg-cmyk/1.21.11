# Valkyr Client — Minecraft 1.21.11 (Fabric)

This is a best-effort source port of the supplied 26.2 project to Minecraft 1.21.11 using official Mojang mappings.

## Build with GitHub Actions

1. Upload the contents of this folder to the root of a GitHub repository (include the hidden `.github` folder).
2. Open the **Actions** tab and run **Build Valkyr 1.21.11**.
3. Download the `valkyrclient-1.0.0` artifact from the completed workflow.

The mod targets Java 21, Fabric Loader 0.18.1+, and Fabric API 0.141.1+1.21.11.

## Notes

The 26.2 source used newer rendering and input APIs. Those areas have been adapted to the 1.21.11 Mojang-mapped GUI API, but the first GitHub build is still required to reveal any remaining method or mapping differences.
