# Port status — Minecraft 1.21.11

Updated project configuration: Minecraft 1.21.11, Fabric Loader 0.20.1, Fabric API 0.141.1+1.21.11, Java 21. The root `fabric.mod.json` includes a client entrypoint and version constraints.

CI is configured to run Gradle 9.2.1 and upload build JAR artifacts.

**Not yet verified:** this environment has Java 21 but no Gradle executable and outbound network/DNS is unavailable, so dependency resolution and compilation could not be run. The JAR has not been built or tested in Minecraft. Treat the first CI build result as the compile check; any compiler errors it reports still need correction.
