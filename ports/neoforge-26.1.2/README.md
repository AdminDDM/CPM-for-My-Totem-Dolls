# NeoForge 26.1.2 build

Java 25. Tested with NeoForge 26.1.2.130, Customizable Player Models 0.6.28a, and My Totem Doll 2.6.0 (both dependencies must be the NeoForge builds).

`./gradlew build` uses ModDevGradle. Alternatively, `./build-local.sh` builds the same mod against an installed Minecraft/NeoForge toolchain: supply the patched game client, NeoForge runtime libraries, MixinExtras, CPM, and My Totem Doll on `TOTEM_COMPILE_CLASSPATH`. The output is in `build/libs/`.
