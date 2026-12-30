package dev.got2bekidden.pvparena;

import dev.got2bekidden.pvparena.core.KitCommand;
import dev.got2bekidden.pvparena.core.BotCommand;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PvPArenaMod implements ModInitializer {
    public static final String MOD_ID = "pvparena";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        KitCommand.register();
        BotCommand.register();
        LOGGER.info("PvP Bot Arena initialized. Registered /kit and /pvpbot.");
    }
}
