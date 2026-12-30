package dev.got2bekidden.pvparena.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class StatusScreen extends Screen {
    private final Screen parent;
    private final String message;

    public StatusScreen(Screen parent, String message) {
        super(Component.literal("PvP Bot Arena"));
        this.parent = parent;
        this.message = message;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                button -> Minecraft.getInstance().setScreenAndShow(this.parent))
                .bounds(this.width / 2 - 100, this.height / 2 + 25, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, Component.literal(this.message),
                this.width / 2, this.height / 2, 0xFFFFFFFF);
    }
}
