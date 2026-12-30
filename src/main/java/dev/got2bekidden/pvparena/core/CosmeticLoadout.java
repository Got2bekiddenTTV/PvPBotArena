package dev.got2bekidden.pvparena.core;

import java.util.Set;

public record CosmeticLoadout(String title, String victoryEffect, String killEffect,
                              String arenaTheme, Set<String> unlocked) {
    public CosmeticLoadout { unlocked = Set.copyOf(unlocked); }
    public static CosmeticLoadout defaults() {
        return new CosmeticLoadout("Rookie", "none", "none", "default", Set.of());
    }
    public boolean owns(String cosmeticId) { return unlocked.contains(cosmeticId); }
}
