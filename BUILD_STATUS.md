# Build status

- Target: Minecraft 1.21.1 / NeoForge 21.1.267 / Java 21.
- Original GUI texture, Flight-effect texture, and icon: verified byte-for-byte against the supplied Fabric JAR.
- Static verification: 37/37 checks passed, including JSON parsing, NeoForge TOML parsing after Gradle property expansion, resource existence, mixin source references, access-transformer entries, payment-bypass hooks, and absence of Fabric API references in source/resources.
- Mixin annotation processing: configured to generate `bigbeacons.refmap.json`; the mixin config is registered both in `neoforge.mods.toml` and the JAR manifest.
- Local Gradle compilation: not run because Gradle is not installed and the environment cannot access external distribution hosts.
- Minecraft client/server smoke test: not run.
- GitHub Actions build workflow: included, not executed from this session.

This is a NeoForge source project, not a compiled or tested mod JAR. Use the included GitHub Actions workflow or build with Java 21 and Gradle 8.10.2, then test in a backup world before using it in the main modpack.