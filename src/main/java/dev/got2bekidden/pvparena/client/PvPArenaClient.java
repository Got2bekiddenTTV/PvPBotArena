package dev.got2bekidden.pvparena.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.got2bekidden.pvparena.PvPArenaMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class PvPArenaClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        // F6 avoids the user's existing O-key friend-list binding.
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pvparena.open_menu",
                InputConstants.KEY_F6,
                KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                Minecraft.getInstance().setScreenAndShow(new ArenaMenuScreen());
            }
        });
        PvPArenaMod.LOGGER.info("PvP Bot Arena client ready. Press F6 to open the menu.");
    }
}
