# PvP Bot Arena — Development Roadmap

This project is intended to become a single-player Minecraft PvP training simulator. The roadmap is deliberately staged so each milestone can be built and tested before the next is layered on.

## Milestone 1 — Project foundation
- [x] Fabric project and initial menu
- [x] Six kit names and twelve tier names
- [ ] Reconcile the Gradle/Loom setup with the current official Fabric toolchain
- [ ] Add a repeatable build check and a clean install guide

## Milestone 2 — Playable core
- [ ] Match lifecycle: lobby, countdown, fight, win/loss, rematch
- [ ] Working item loadouts for SMP, Diamond SMP, UHC, Neth Pot, Diamond Pot, Sword & Axe
- [ ] Arena selection and safe arena reset
- [ ] First controllable training dummy / bot prototype
- [ ] Damage, healing, death, and round reset handling

## Milestone 3 — Bot combat
- [ ] Player-shaped bot entity with normal Minecraft player rendering
- [ ] Configurable movement, target selection, spacing, strafing, sprint resets, and attacks
- [ ] Twelve tier profiles with measurable differences
- [ ] Bot archetypes: aggressive, defensive, combo, evasive, crystal specialist
- [ ] Difficulty sliders for reaction delay, aim error, aggression, and decision quality
- [ ] No account login or session-token impersonation

## Milestone 4 — Profiles and skins
- [ ] Username lookup through official public Minecraft profile services
- [ ] Resolve public UUID and skin textures safely
- [ ] Cache profile results locally and handle rate limits/offline mode
- [ ] NameMC may be used as a discovery reference; do not scrape it or imply affiliation
- [ ] Custom bot names, saved presets, and favorites

## Milestone 5 — Arenas and creation
- [ ] Coliseum, Castle, Nether, Sky Islands, and UHC Forest templates
- [ ] Arena bounds, spawn points, spectator area, and reset logic
- [ ] In-game arena builder with save/load
- [ ] Randomized arena variants and configurable hazards

## Milestone 6 — Training center
- [ ] Aim and tracking drills
- [ ] Combo and movement practice
- [ ] Block clutch and MLG water bucket drills
- [ ] Crystal PvP practice
- [ ] Bridging and reaction-time challenges
- [ ] Per-drill scoring and personal bests

## Milestone 7 — Progression and competition
- [ ] Ranked queue against bots and Elo rating
- [ ] Placement matches, divisions, win streaks, and seasonal resets
- [ ] Tournament brackets and boss challenges
- [ ] Daily/weekly challenges and unlockable cosmetics

## Milestone 8 — Stats and replay
- [ ] Match history, K/D, accuracy, damage, and fight duration
- [ ] Replay capture and playback controls
- [ ] Slow motion, camera controls, and highlight markers
- [ ] Export/share match summaries

## Milestone 9 — Polish
- [ ] Full GUI: Play, Bots, Kits, Tiers, Arenas, Training, Ranked, Stats, Settings
- [ ] Accessibility, keybinds, audio/visual feedback, and localization
- [ ] Config migration, crash-safe saves, and performance profiling

## Acceptance rule
A feature is not marked complete until it is implemented, builds successfully, and has been exercised in Minecraft. A menu label or placeholder is not a completed feature.
