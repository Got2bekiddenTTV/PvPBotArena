package dev.got2bekidden.pvparena.core;

import dev.got2bekidden.pvparena.data.PvPKit;
import java.util.List;

/** Version-neutral kit specification; a Minecraft adapter turns entries into ItemStacks. */
public record KitBlueprint(PvPKit kit, List<ItemSpec> items, int startingHealth,
                           int foodLevel, boolean naturalRegeneration) {
    public record ItemSpec(String itemId, int count, String slot) {}

    public KitBlueprint { items = List.copyOf(items); }

    public static KitBlueprint forKit(PvPKit kit) {
        return switch (kit) {
            case SMP -> create(kit, 20, true, "minecraft:diamond_sword", "minecraft:bow",
                    "minecraft:shield", "minecraft:golden_apple");
            case DIAMOND_SMP -> create(kit, 20, true, "minecraft:diamond_sword",
                    "minecraft:diamond_pickaxe", "minecraft:golden_apple");
            case UHC -> create(kit, 20, false, "minecraft:diamond_sword",
                    "minecraft:bow", "minecraft:water_bucket", "minecraft:golden_head");
            case NETH_POT -> create(kit, 20, false, "minecraft:netherite_sword",
                    "minecraft:ender_pearl", "minecraft:splash_potion");
            case DIAMOND_POT -> create(kit, 20, false, "minecraft:diamond_sword",
                    "minecraft:ender_pearl", "minecraft:splash_potion");
            case SWORD_AXE -> create(kit, 20, true, "minecraft:diamond_sword",
                    "minecraft:diamond_axe", "minecraft:shield");
        };
    }

    private static KitBlueprint create(PvPKit kit, int health, boolean regen, String... ids) {
        var items = new java.util.ArrayList<ItemSpec>();
        for (int i = 0; i < ids.length; i++) items.add(new ItemSpec(ids[i], 1, "hotbar:" + i));
        return new KitBlueprint(kit, items, health, 20, regen);
    }
}
