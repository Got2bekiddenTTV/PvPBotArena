package dev.got2bekidden.pvparena.core;

import java.util.List;

/** Declarative arena layout. World placement/reset is handled by the game adapter. */
public record ArenaTemplate(String id, String displayName, Theme theme, int radius,
                            List<BlockFeature> features, SpawnPoint playerSpawn,
                            SpawnPoint botSpawn, SpawnPoint spectatorSpawn) {
    public enum Theme { CLASSIC, MEDIEVAL, NETHER, FLOATING, FOREST }
    public record BlockFeature(String blockId, int x, int y, int z, int width, int height, int depth) {}
    public record SpawnPoint(double x, double y, double z, float yaw) {}
    public ArenaTemplate { features = List.copyOf(features); }

    public static List<ArenaTemplate> builtIns() {
        return List.of(
            arena("coliseum", "PvP Coliseum", Theme.CLASSIC, 24),
            arena("castle", "Castle", Theme.MEDIEVAL, 28),
            arena("nether", "Nether Arena", Theme.NETHER, 22),
            arena("sky", "Sky Islands", Theme.FLOATING, 20),
            arena("uhc_forest", "UHC Forest", Theme.FOREST, 30)
        );
    }

    private static ArenaTemplate arena(String id, String name, Theme theme, int radius) {
        return new ArenaTemplate(id, name, theme, radius, List.of(),
                new SpawnPoint(-5, 64, 0, -90), new SpawnPoint(5, 64, 0, 90),
                new SpawnPoint(0, 70, -radius - 4, 0));
    }
}
