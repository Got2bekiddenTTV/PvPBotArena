package dev.got2bekidden.pvparena.core;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Server-authoritative PVPHQ-inspired practice loadouts.
 * These are original approximation presets, not copied server inventory data.
 */
public final class KitCommand {
    private KitCommand() {}

    private record Entry(Item item, int count) {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> {
            var root = Commands.literal("kit")
                    .executes(context -> give(context.getSource(), "smp"))
                    .then(Commands.literal("list").executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal(
                                "Kits: sword, axe, mace, spear, spear_mace, uhc, neth_pot, pot, smp, diasmp, money_smp, vanilla, cart"), false);
                        return 1;
                    }));

            for (String id : new String[]{"sword", "axe", "mace", "spear", "spear_mace",
                    "uhc", "neth_pot", "pot", "smp", "diasmp", "money_smp", "vanilla", "cart",
                    "diamond_smp", "diamond_pot", "sword_axe"}) {
                root.then(Commands.literal(id).executes(context -> give(context.getSource(), id)));
            }
            dispatcher.register(root);
        });
    }

    private static int give(CommandSourceStack source, String id)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean diamond = true;
        switch (id) {
            case "sword" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "axe" -> {
                armor(player, true);
                add(player, Items.DIAMOND_AXE, 1);
                add(player, Items.SHIELD, 1);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "mace" -> {
                armor(player, true);
                add(player, Items.MACE, 1);
                add(player, Items.WIND_CHARGE, 16);
                add(player, Items.ENDER_PEARL, 8);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "spear" -> {
                armor(player, true);
                add(player, Items.TRIDENT, 1);
                add(player, Items.SHIELD, 1);
                add(player, Items.ENDER_PEARL, 8);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "spear_mace" -> {
                armor(player, true);
                add(player, Items.TRIDENT, 1);
                add(player, Items.MACE, 1);
                add(player, Items.WIND_CHARGE, 16);
                add(player, Items.ENDER_PEARL, 8);
            }
            case "uhc" -> {
                add(player, Items.IRON_HELMET, 1);
                add(player, Items.IRON_CHESTPLATE, 1);
                add(player, Items.IRON_LEGGINGS, 1);
                add(player, Items.IRON_BOOTS, 1);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.BOW, 1);
                add(player, Items.ARROW, 32);
                add(player, Items.WATER_BUCKET, 1);
                add(player, Items.LAVA_BUCKET, 1);
                add(player, Items.GOLDEN_APPLE, 6);
            }
            case "neth_pot" -> {
                armor(player, false);
                add(player, Items.NETHERITE_SWORD, 1);
                add(player, Items.ENDER_PEARL, 16);
                add(player, Items.OBSIDIAN, 32);
                add(player, Items.END_CRYSTAL, 16);
                add(player, Items.TOTEM_OF_UNDYING, 1);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "pot", "diamond_pot" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.ENDER_PEARL, 16);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.SHIELD, 1);
            }
            case "smp", "money_smp" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.DIAMOND_AXE, 1);
                add(player, Items.BOW, 1);
                add(player, Items.ARROW, 32);
                add(player, Items.SHIELD, 1);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "diasmp", "diamond_smp" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.DIAMOND_PICKAXE, 1);
                add(player, Items.DIAMOND_AXE, 1);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "vanilla" -> {
                armor(player, false);
                add(player, Items.IRON_SWORD, 1);
                add(player, Items.BOW, 1);
                add(player, Items.ARROW, 32);
                add(player, Items.GOLDEN_APPLE, 4);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "cart" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.TNT_MINECART, 16);
                add(player, Items.RAIL, 64);
                add(player, Items.FLINT_AND_STEEL, 1);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "sword_axe" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.DIAMOND_AXE, 1);
                add(player, Items.SHIELD, 1);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            default -> {
                source.sendFailure(Component.literal("Unknown kit. Use /kit list."));
                return 0;
            }
        }
        source.sendSuccess(() -> Component.literal(
                "PvP Bot Arena: gave you the " + id + " practice kit. Existing inventory was preserved."), false);
        return 1;
    }

    private static void armor(ServerPlayer player, boolean diamond) {
        if (diamond) {
            add(player, Items.DIAMOND_HELMET, 1);
            add(player, Items.DIAMOND_CHESTPLATE, 1);
            add(player, Items.DIAMOND_LEGGINGS, 1);
            add(player, Items.DIAMOND_BOOTS, 1);
        } else {
            add(player, Items.NETHERITE_HELMET, 1);
            add(player, Items.NETHERITE_CHESTPLATE, 1);
            add(player, Items.NETHERITE_LEGGINGS, 1);
            add(player, Items.NETHERITE_BOOTS, 1);
        }
    }

    private static void add(ServerPlayer player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            player.level().addFreshEntity(new ItemEntity(
                    player.level(), player.getX(), player.getY(), player.getZ(), stack));
        }
    }
}
