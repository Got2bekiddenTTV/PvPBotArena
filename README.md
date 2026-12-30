# PvP Bot Arena

Fabric mod project for Minecraft Java 26.4.1.

## Included in this first source commit
- Fabric entrypoints and Gradle/Loom build configuration.
- Client GUI opened with **O**.
- Kit selector: SMP, Diamond SMP, UHC, Neth Pot, Diamond Pot, Sword & Axe.
- Tier selector: LT6, HT6, LT5, HT5, LT4, HT4, LT3, HT3, LT2, HT2, LT1, HT1.

## Not implemented yet
This is the initial project foundation, not a complete playable PvP simulator:
- Player-shaped bot entities and skin rendering.
- Username/UUID and skin importing. NameMC can help discover names; public profile and skin data should be resolved through official Minecraft profile services.
- Functional kit item loadouts.
- Tier-specific combat AI.
- Arena generation and selection.
- Match flow and statistics.

Buttons for unfinished features intentionally display a status message.

## Build
Requirements: JDK 25 and Gradle 9.8. Fabric's 26.4 setup guidance recommends Loom 1.19 and Loader 0.20.1. Open this repository in IntelliJ IDEA, let Gradle sync, then run:

```powershell
gradle build
```

If successful, the mod JAR appears in `build/libs/`.

Install Fabric Loader for Minecraft 26.4.1 and the matching Fabric API, then copy the JAR into `.minecraft/mods`.

## Version pins
- Minecraft: 26.4.1
- Fabric Loader: 0.20.1
- Fabric API: 0.170.1+26.4.1
- Fabric Loom: 1.19-SNAPSHOT
- Java: 25

The source has been committed to GitHub but has not yet been compiled or launched in Minecraft. The first local build is the compatibility check.
