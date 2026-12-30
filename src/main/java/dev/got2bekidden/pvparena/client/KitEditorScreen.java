package dev.got2bekidden.pvparena.client;

import dev.got2bekidden.pvparena.data.PvPKit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Preset selector for the full competitive practice kit catalogue. */
public final class KitEditorScreen extends Screen {
    private final Screen parent;

    public KitEditorScreen(Screen parent) {
        super(Component.literal("PvP Kit Library"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int startY = Math.max(42, this.height / 2 - 82);
        int buttonWidth = 136;
        int gap = 8;
        int left = center - buttonWidth - gap / 2;
        int right = center + gap / 2;

        var kits = PvPKit.all();
        for (int i = 0; i < kits.size(); i++) {
            PvPKit kit = kits.get(i);
            int column = i % 2;
            int row = i / 2;
            int x = column == 0 ? left : right;
            int y = startY + row * 25;
            this.addRenderableWidget(Button.builder(
                    Component.literal("Get " + kit.displayName()),
                    button -> applyKit(kit))
                    .bounds(x, y, buttonWidth, 22).build());
        }

        int rows = (kits.size() + 1) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                button -> this.minecraft.setScreenAndShow(parent))
                .bounds(center - 100, startY + rows * 25 + 4, 200, 20).build());
    }

    private void applyKit(PvPKit kit) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.getConnection() != null) {
            client.getConnection().sendCommand("kit " + kit.commandId());
            client.setScreenAndShow(parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
        graphics.centeredText(this.font,
                Component.literal("PVPHQ-inspired practice presets. Existing items are not cleared."),
                this.width / 2, 31, 0xFFB8B8B8);
    }
}
