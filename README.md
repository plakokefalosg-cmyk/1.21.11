# Valkyr Client — Minecraft 1.21.11 port attempt

Target: Fabric / Minecraft 1.21.11 / Java 21.

This package corrects the project toolchain and Fabric metadata for the last obfuscated Minecraft release. The Java sources were originally written for Minecraft 26.2 and still require API migration (notably GUI rendering, screen input, HUD registration, and resource identifiers). Therefore this is a **porting work-in-progress**, not a verified working mod yet.

## Build

Push the extracted project contents to GitHub. The workflow at `.github/workflows/build.yml` runs `gradle build` and uploads a JAR only if compilation succeeds. Use the GitHub Actions compile errors to continue the source migration.

Do not install this until the Actions build succeeds and the resulting JAR contains `fabric.mod.json` and the compiled `dev/valkyr/client` classes.
