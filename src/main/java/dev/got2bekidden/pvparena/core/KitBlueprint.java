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
            case SWORD -> create(kit, 20, true, "minecraft:diamond_sword",
                    "minecraft:shield", "minecraft:golden_apple");
            case AXE -> create(kit, 20, true, "minecraft:diamond_axe",
                    "minecraft:shield", "minecraft:golden_apple");
            case MACE -> create(kit, 20, false, "minecraft:mace",
                    "minecraft:wind_charge", "minecraft:wind_charge");
            case SPEAR -> create(kit, 20, false, "minecraft:trident",
                    "minecraft:shield", "minecraft:ender_pearl");
            case SPEAR_MACE -> create(kit, 20, false, "minecraft:trident",
                    "minecraft:mace", "minecraft:wind_charge");
            case UHC -> create(kit, 20, false, "minecraft:diamond_sword",
                    "minecraft:bow", "minecraft:water_bucket", "minecraft:golden_apple");
            case NETH_POT -> create(kit, 20, false, "minecraft:netherite_sword",
                    "minecraft:ender_pearl", "minecraft:splash_potion");
            case POT -> create(kit, 20, false, "minecraft:diamond_sword",
                    "minecraft:ender_pearl", "minecraft:splash_potion");
            case SMP -> create(kit, 20, true, "minecraft:diamond_sword",
                    "minecraft:bow", "minecraft:shield", "minecraft:golden_apple");
            case DIASMP -> create(kit, 20, true, "minecraft:diamond_sword",
                    "minecraft:diamond_pickaxe", "minecraft:golden_apple");
            case MONEY_SMP -> create(kit, 20, true, "minecraft:netherite_sword",
                    "minecraft:bow", "minecraft:golden_apple", "minecraft:ender_pearl");
            case VANILLA -> create(kit, 20, true, "minecraft:iron_sword",
                    "minecraft:bow", "minecraft:shield", "minecraft:golden_apple");
            case CART -> create(kit, 20, false, "minecraft:minecart",
                    "minecraft:tnt_minecart", "minecraft:rail");
        };
    }

    private static KitBlueprint create(PvPKit kit, int health, boolean regen, String... ids) {
        var items = new java.util.ArrayList<ItemSpec>();
        for (int i = 0; i < ids.length; i++) {
            items.add(new ItemSpec(ids[i], 1, "hotbar:" + i));
        }
        return new KitBlueprint(kit, items, health, 20, regen);
    }
}
