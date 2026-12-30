package dev.got2bekidden.pvparena.client;

import net.minecraft.client.gui.GuiGraphics;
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
                button -> this.minecraft.setScreen(this.parent))
                .bounds(this.width / 2 - 100, this.height / 2 + 25, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.message,
                this.width / 2, this.height / 2, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }
}
