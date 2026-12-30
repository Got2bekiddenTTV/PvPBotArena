package dev.got2bekidden.pvparena.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Quick-access screen for the six server-authoritative preset kits.
 * The server performs the inventory changes through /kit, never the client.
 */
public final class KitEditorScreen extends Screen {
    private final Screen parent;

    public KitEditorScreen(Screen parent) {
        super(Component.literal("PvP Kit Presets"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int startY = Math.max(48, this.height / 2 - 82);
        addKitButton(center, startY, "SMP", "smp");
        addKitButton(center, startY + 27, "Diamond SMP", "diamond_smp");
        addKitButton(center, startY + 54, "UHC", "uhc");
        addKitButton(center, startY + 81, "Netherite Pot", "neth_pot");
        addKitButton(center, startY + 108, "Diamond Pot", "diamond_pot");
        addKitButton(center, startY + 135, "Sword and Axe", "sword_axe");

        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                button -> this.minecraft.setScreenAndShow(parent))
                .bounds(center - 100, startY + 166, 200, 20).build());
    }

    private void addKitButton(int center, int y, String label, String command) {
        this.addRenderableWidget(Button.builder(Component.literal("Get " + label),
                button -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player != null && client.getConnection() != null) {
                        client.getConnection().sendCommand("kit " + command);
                        client.setScreenAndShow(parent);
                    }
                }).bounds(center - 100, y, 200, 22).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
        graphics.centeredText(this.font,
                Component.literal("Choose a preset. The server adds items without clearing your inventory."),
                this.width / 2, 32, 0xFFB8B8B8);
    }
}
