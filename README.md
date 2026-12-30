# PvP Bot Arena

Fabric mod project for Minecraft Java **26.4.1**.

## Current implementation

### Fabric foundation
- Fabric entrypoints and Gradle/Loom build configuration.
- Main menu opens with **F6** (chosen to avoid the existing O-key friend-list binding).
- Kit and tier selectors in the arena menu.

### Working kit command
The server-side `/kit` command currently supports:
- `/kit` — gives the SMP preset.
- `/kit smp`
- `/kit diamond_smp`
- `/kit uhc`
- `/kit neth_pot`
- `/kit diamond_pot`
- `/kit sword_axe`
- `/kit list`

The command adds the preset items to the player's inventory and does not silently clear existing items. The F6 menu includes a kit-preset screen that sends these commands to the server. The mod must be installed on the server (or in the integrated single-player server) for the server-side command to exist.

### Simulator core models
The `core` package contains reusable models for:
- Bot profiles, six combat styles, tier-based starting parameters, and adaptive tuning.
- A combat decision engine for approach, strafing, retreat, block, heal, attack, and sprint-reset decisions.
- Version-neutral kit blueprints.
- Five arena templates and spawn-point definitions.
- Elo rating updates, win/loss streaks, and rating divisions.
- Match statistics, event replay recording, tournament brackets, and eight training drill definitions.
- Cosmetic loadout data.
- Public Java username / UUID / skin texture lookup using public profile endpoints only.

These models are not all connected to live Minecraft gameplay. A combat decision is not yet a moving/attacking player-model bot, an arena template does not yet place blocks, and the current preset command is not yet a drag-and-drop personal kit layout editor.

## Remaining work before a playable release
- Custom player-model bot entity, public skin rendering, navigation, and server-side combat execution.
- Connect the combat brain to real entity observations and actions.
- Personal kit editor with movable item slots, save/load/rename/delete, and server-side persistence.
- Complete potion effects and armor/slot-specific kit application.
- Generate, reset, save, and load arena structures in a Minecraft world.
- GUI screens for bot selection/profile lookup, arenas, training, ranked, tournaments, stats, replays, and cosmetics.
- Persist player settings, ratings, match history, replay files, bot presets, and custom arenas.
- Verify a clean Gradle build and perform an in-game smoke test on Minecraft 26.4.1 / Fabric.

## Public profile lookup and privacy
Username lookup is intended for public profile data only (username, UUID, skin texture URL, optional cape URL). The mod must never request Microsoft credentials, session tokens, or impersonate another player's account. NameMC can be used as a manual name-discovery reference; this project does not scrape it.

## Build

Requirements and dependency pins are in `gradle.properties` and `build.gradle`. Open the repository in IntelliJ IDEA with a compatible JDK and allow Gradle to sync. From the project directory, run:

```powershell
.\gradlew.bat clean build --console=plain
```

If successful, the mod JAR appears in `build/libs/`.

**Verification status:** A GitHub Actions build workflow has been added, but no workflow run has been reported yet. The kit command and GUI have not been confirmed by a build or in-game test. Do not treat them as verified until the build and smoke test pass.
