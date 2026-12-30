package dev.got2bekidden.pvparena.core;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;

/**
 * Server-authoritative /kit command. Items are added to the player's inventory;
 * existing inventory contents are never silently deleted.
 */
public final class KitCommand {
    private KitCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> {
            var root = Commands.literal("kit")
                    .executes(context -> give(context.getSource(), "smp"))
                    .then(Commands.literal("list").executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal(
                                "Kits: smp, diamond_smp, uhc, neth_pot, diamond_pot, sword_axe"), false);
                        return 1;
                    }));

            root.then(kit("smp"));
            root.then(kit("diamond_smp"));
            root.then(kit("uhc"));
            root.then(kit("neth_pot"));
            root.then(kit("diamond_pot"));
            root.then(kit("sword_axe"));
            dispatcher.register(root);
        });
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> kit(String id) {
        return Commands.literal(id).executes(context -> give(context.getSource(), id));
    }

    private static int give(CommandSourceStack source, String kitId) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        switch (kitId) {
            case "smp" -> {
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.BOW, 1);
                add(player, Items.ARROW, 32);
                add(player, Items.SHIELD, 1);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "diamond_smp" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.DIAMOND_PICKAXE, 1);
                add(player, Items.GOLDEN_APPLE, 8);
                add(player, Items.WATER_BUCKET, 1);
            }
            case "uhc" -> {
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
                add(player, Items.SPLASH_POTION, 8);
                add(player, Items.GOLDEN_APPLE, 8);
            }
            case "diamond_pot" -> {
                armor(player, true);
                add(player, Items.DIAMOND_SWORD, 1);
                add(player, Items.ENDER_PEARL, 16);
                add(player, Items.SPLASH_POTION, 8);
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
        source.sendSuccess(() -> Component.literal("PvP Bot Arena: gave you the " + kitId + " kit."), false);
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
