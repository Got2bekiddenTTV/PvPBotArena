# PvP Bot Arena

Fabric mod project for Minecraft Java 26.4.1.

## Current project contents

### Existing Fabric shell
- Fabric entrypoints and Gradle/Loom build configuration.
- Basic client menu opened with **O**.
- Kit selector for SMP, Diamond SMP, UHC, Neth Pot, Diamond Pot, and Sword & Axe.
- Tier selector for LT6 through HT1.

### Added simulator core models
The `core` package now contains reusable logic/data models for:
- Bot profiles, six combat styles, tier-based starting parameters, and an adaptive tuning helper.
- A combat decision engine that selects approach, strafe, retreat, block, heal, attack, and sprint-reset actions from an observation.
- Version-neutral kit blueprints.
- Five built-in arena templates and spawn-point definitions.
- Elo rating updates, win/loss streaks, and rating divisions.
- Match statistics counters.
- Event-based replay recording.
- Single-elimination tournament bracket progression.
- Eight training drill definitions.
- Cosmetic loadout data.
- Public Java username / UUID / skin texture lookup using public profile endpoints only.

These are core systems and data models. They are not all wired into Minecraft gameplay yet. In particular, a combat decision is not itself a moving/attacking Minecraft entity, a kit blueprint does not yet grant inventory items, and an arena template does not yet place blocks in a world.

## Still required for a playable release
- Custom player-model bot entity, player skin renderer integration, navigation, and server-side combat execution.
- Wire the combat brain to actual Minecraft entity observations and actions.
- Apply kit blueprints to real player/bot inventories and armor slots.
- Generate, reset, save, and load arena structures in a Minecraft world.
- Add GUI screens for bot selection, profile lookup, arenas, training, ranked, tournaments, stats, replays, and cosmetics.
- Persist player settings, ratings, match history, replay files, bot presets, and custom arenas.
- Run a full Gradle build and test in the exact Minecraft/Fabric version.

## Public profile lookup and privacy
Username lookup is intended for public profile data only (username, UUID, skin texture URL, optional cape URL). The mod must never request Microsoft credentials, session tokens, or impersonate another player's account. NameMC can be used as a manual name-discovery reference; this project does not scrape it.

## Build

Requirements and dependency pins are in `gradle.properties` and `build.gradle`. Open the repository in IntelliJ IDEA with a compatible JDK and allow Gradle to sync. Then run:

```powershell
gradle build
```

If successful, the mod JAR appears in `build/libs/`.

**Build status:** The source has not yet been verified by a successful Gradle build or launched in Minecraft. Treat compatibility as unverified until CI/local build and an in-game smoke test pass.
