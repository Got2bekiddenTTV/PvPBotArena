package dev.got2bekidden.pvparena.core;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * First live bot adapter: creates real server-side FakePlayer instances.
 * Combat behaviour and public skin application are layered onto this adapter next.
 */
public final class BotCommand {
    private static final Map<UUID, FakePlayer> BOTS = new ConcurrentHashMap<>();

    private BotCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) ->
                dispatcher.register(Commands.literal("pvpbot")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "PvP Bot Arena: use /pvpbot spawn [name] or /pvpbot remove"), false);
                            return 1;
                        })
                        .then(Commands.literal("spawn")
                                .executes(context -> spawn(context.getSource().getPlayerOrException(), "ArenaBot"))
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(context -> spawn(
                                                context.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(context, "name")))))
                        .then(Commands.literal("remove")
                                .executes(context -> remove(context.getSource().getPlayerOrException())))
                ));
    }

    private static int spawn(ServerPlayer owner, String requestedName) {
        if (!requestedName.matches("[A-Za-z0-9_]{1,16}")) {
            owner.sendSystemMessage(Component.literal("Bot names must be 1-16 letters, numbers, or underscores."));
            return 0;
        }

        ServerLevel level = owner.serverLevel();
        UUID uuid = UUID.randomUUID();
        GameProfile profile = new GameProfile(uuid, requestedName);
        FakePlayer bot = FakePlayer.get(level, profile);
        var look = owner.getLookAngle();
        bot.setPos(owner.getX() + look.x * 2.0, owner.getY(), owner.getZ() + look.z * 2.0);
        bot.setYRot(owner.getYRot() + 180.0F);
        bot.setXRot(0.0F);
        bot.setGameMode(GameType.SURVIVAL);
        bot.setCustomName(Component.literal(requestedName));
        bot.setCustomNameVisible(true);
        bot.setHealth(bot.getMaxHealth());

        if (!level.addFreshEntity(bot)) {
            owner.sendSystemMessage(Component.literal("Could not add the bot to this world."));
            return 0;
        }

        BOTS.put(uuid, bot);
        owner.sendSystemMessage(Component.literal("Spawned practice bot " + requestedName + "."));
        return 1;
    }

    private static int remove(ServerPlayer owner) {
        int removed = 0;
        for (var entry : BOTS.entrySet()) {
            FakePlayer bot = entry.getValue();
            if (bot.level() == owner.level() && bot.distanceToSqr(owner) < 96.0 * 96.0) {
                bot.discard();
                BOTS.remove(entry.getKey());
                removed++;
            }
        }
        int count = removed;
        owner.sendSystemMessage(Component.literal("Removed " + count + " nearby PvP practice bot(s)."));
        return count;
    }
}
