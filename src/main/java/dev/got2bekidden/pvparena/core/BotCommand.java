package dev.got2bekidden.pvparena.core;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side practice opponents. FakePlayer supplies a real player entity and
 * equipment/inventory model; this manager supplies the first live combat loop.
 */
public final class BotCommand {
    private static final Map<UUID, BotState> BOTS = new ConcurrentHashMap<>();
    private static boolean tickHookRegistered;

    private static final class BotState {
        private final FakePlayer player;
        private final UUID owner;
        private long nextAttackTick;
        private int difficulty = 6;
        private BotStyle style = randomStyle();

        private BotState(FakePlayer player, UUID owner) {
            this.player = player;
            this.owner = owner;
        }
    }

    private enum BotStyle {
        BALANCED, AGGRESSIVE, DEFENSIVE, COMBO, EVASIVE
    }

    private BotCommand() {}

    public static void register() {
        if (!tickHookRegistered) {
            ServerTickEvents.END_SERVER_TICK.register(BotCommand::tickBots);
            tickHookRegistered = true;
        }

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) ->
                dispatcher.register(Commands.literal("pvpbot")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "PvP Bot Arena: /pvpbot spawn [name], /pvpbot difficulty <1-12>, /pvpbot style <random|balanced|aggressive|defensive|combo|evasive>, /pvpbot list, /pvpbot remove"), false);
                            return 1;
                        })
                        .then(Commands.literal("spawn")
                                .executes(context -> spawn(context.getSource().getPlayerOrException(), "ArenaBot"))
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(context -> spawn(
                                                context.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(context, "name")))))
                        .then(Commands.literal("list")
                                .executes(context -> list(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("difficulty")
                                .then(Commands.argument("tier", IntegerArgumentType.integer(1, 12))
                                        .executes(context -> setDifficulty(
                                                context.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(context, "tier")))))
                        .then(Commands.literal("style")
                                .then(Commands.argument("style", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            for (BotStyle style : BotStyle.values()) builder.suggest(style.name().toLowerCase());
                                            builder.suggest("random");
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> setStyle(
                                                context.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(context, "style")))))
                        .then(Commands.literal("remove")
                                .executes(context -> remove(context.getSource().getPlayerOrException()))
                                .then(Commands.literal("all")
                                        .executes(context -> remove(context.getSource().getPlayerOrException()))))
                ));
    }

    private static int spawn(ServerPlayer owner, String requestedName) {
        if (!requestedName.matches("[A-Za-z0-9_]{1,16}")) {
            owner.sendSystemMessage(Component.literal("Bot names must be 1-16 letters, numbers, or underscores."));
            return 0;
        }

        ServerLevel level = owner.serverLevel();
        UUID uuid = UUID.randomUUID();
        FakePlayer bot = FakePlayer.get(level, new GameProfile(uuid, requestedName));
        Vec3 look = owner.getLookAngle();
        bot.setPos(owner.getX() + look.x * 2.0, owner.getY(), owner.getZ() + look.z * 2.0);
        bot.setYRot(owner.getYRot() + 180.0F);
        bot.setXRot(0.0F);
        bot.setGameMode(GameType.SURVIVAL);
        bot.setCustomName(Component.literal(requestedName));
        bot.setCustomNameVisible(true);
        bot.setHealth(bot.getMaxHealth());
        equipStarterLoadout(bot);

        if (!level.addFreshEntity(bot)) {
            owner.sendSystemMessage(Component.literal("Could not add the bot to this world."));
            return 0;
        }

        BOTS.put(uuid, new BotState(bot, owner.getUUID()));
        owner.sendSystemMessage(Component.literal("Spawned " + requestedName + ". It will now pursue and attack you."));
        return 1;
    }

    private static void equipStarterLoadout(FakePlayer bot) {
        bot.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        bot.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        bot.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        bot.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        bot.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
    }

    private static void tickBots(MinecraftServer server) {
        long tick = server.overworld().getGameTime();
        BOTS.entrySet().removeIf(entry -> {
            BotState state = entry.getValue();
            FakePlayer bot = state.player;
            ServerPlayer target = server.getPlayerList().getPlayer(state.owner);
            if (!bot.isAlive() || bot.isRemoved() || target == null || !target.isAlive()
                    || target.level() != bot.level()) {
                if (!bot.isRemoved()) bot.discard();
                return true;
            }

            Vec3 offset = target.position().subtract(bot.position());
            double distance = offset.length();
            if (distance > 0.001) {
                float yaw = (float) (Math.toDegrees(Math.atan2(offset.z, offset.x)) - 90.0);
                bot.setYRot(yaw);
                bot.setYHeadRot(yaw);
            }

            Vec3 horizontal = new Vec3(offset.x, 0.0, offset.z);
            if (horizontal.lengthSqr() > 0.001) {
                Vec3 toward = horizontal.normalize();
                Vec3 movement = Vec3.ZERO;
                double tierSpeed = 0.045 + state.difficulty * 0.008;

                switch (state.style) {
                    case AGGRESSIVE -> {
                        if (distance > 2.2) movement = toward.scale(tierSpeed * 1.25);
                    }
                    case DEFENSIVE -> {
                        if (distance < 3.1) movement = toward.scale(-tierSpeed * 0.8);
                        else if (distance > 3.8) movement = toward.scale(tierSpeed * 0.85);
                    }
                    case EVASIVE -> {
                        Vec3 strafe = new Vec3(-toward.z, 0.0, toward.x);
                        double direction = ((tick / 12) % 2 == 0) ? 1.0 : -1.0;
                        movement = toward.scale(distance > 3.0 ? tierSpeed * 0.75 : 0.0)
                                .add(strafe.scale(tierSpeed * direction * 0.9));
                    }
                    case COMBO, BALANCED -> {
                        if (distance > 2.7) movement = toward.scale(distance > 5.0 ? tierSpeed : tierSpeed * 0.72);
                    }
                }

                bot.setDeltaMovement(movement.x, bot.getDeltaMovement().y, movement.z);
                if (movement.lengthSqr() > 0.0001) bot.move(MoverType.SELF, bot.getDeltaMovement());
            }

            double attackRange = state.style == BotStyle.AGGRESSIVE ? 2.9 : 3.2;
            if (distance <= attackRange && tick >= state.nextAttackTick) {
                bot.attack(target);
                bot.swing(InteractionHand.MAIN_HAND);
                int cooldown = Math.max(5, 19 - state.difficulty);
                if (state.style == BotStyle.COMBO) cooldown = Math.max(4, cooldown - 3);
                if (state.style == BotStyle.DEFENSIVE) cooldown += 4;
                state.nextAttackTick = tick + cooldown;
            }
            return false;
        });
    }

    private static int setDifficulty(ServerPlayer owner, int tier) {
        int changed = 0;
        for (BotState state : BOTS.values()) {
            if (state.owner.equals(owner.getUUID()) && state.player.isAlive()) {
                state.difficulty = tier;
                changed++;
            }
        }
        int count = changed;
        owner.sendSystemMessage(Component.literal(
                "Set " + count + " practice bot(s) to difficulty tier " + tier + " (1=beginner, 12=hardest)."));
        return 1;
    }

    private static int setStyle(ServerPlayer owner, String requestedStyle) {
        boolean randomize = requestedStyle.equalsIgnoreCase("random");
        BotStyle style = null;
        if (!randomize) {
            try {
                style = BotStyle.valueOf(requestedStyle.toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                owner.sendSystemMessage(Component.literal(
                        "Unknown style. Choose: random, balanced, aggressive, defensive, combo, evasive."));
                return 0;
            }
        }

        int changed = 0;
        for (BotState state : BOTS.values()) {
            if (state.owner.equals(owner.getUUID()) && state.player.isAlive()) {
                state.style = randomize ? randomStyle() : style;
                changed++;
            }
        }
        int count = changed;
        String description = randomize
                ? "randomized independently across all five styles"
                : style.name().toLowerCase(java.util.Locale.ROOT);
        owner.sendSystemMessage(Component.literal(
                "Updated " + count + " practice bot(s): " + description + "."));
        return 1;
    }

    private static BotStyle randomStyle() {
        BotStyle[] styles = BotStyle.values();
        return styles[ThreadLocalRandom.current().nextInt(styles.length)];
    }

    private static int list(ServerPlayer owner) {
        long count = BOTS.values().stream()
                .filter(state -> state.owner.equals(owner.getUUID()) && state.player.isAlive())
                .count();
        owner.sendSystemMessage(Component.literal("You have " + count + " active practice bot(s)."));
        return 1;
    }

    private static int remove(ServerPlayer owner) {
        int removed = 0;
        for (var entry : BOTS.entrySet()) {
            BotState state = entry.getValue();
            if (state.owner.equals(owner.getUUID())) {
                state.player.discard();
                BOTS.remove(entry.getKey());
                removed++;
            }
        }
        int count = removed;
        owner.sendSystemMessage(Component.literal("Removed " + count + " of your practice bot(s)."));
        return count;
    }
}
