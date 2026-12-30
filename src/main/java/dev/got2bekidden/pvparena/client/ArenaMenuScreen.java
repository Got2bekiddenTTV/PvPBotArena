package dev.got2bekidden.pvparena.client;

import dev.got2bekidden.pvparena.data.PvPKit;
import dev.got2bekidden.pvparena.data.PvPTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ArenaMenuScreen extends Screen {
    private int selectedKit;
    private int selectedTier;

    public ArenaMenuScreen() {
        super(Component.literal("PvP Bot Arena"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = Math.max(35, this.height / 5);

        this.addRenderableWidget(Button.builder(
                Component.literal("Kit: " + PvPKit.all().get(selectedKit).displayName()),
                button -> {
                    selectedKit = (selectedKit + 1) % PvPKit.all().size();
                    button.setMessage(Component.literal("Kit: " + PvPKit.all().get(selectedKit).displayName()));
                }).bounds(center - 110, top, 220, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Tier: " + PvPTier.all().get(selectedTier).displayName()),
                button -> {
                    selectedTier = (selectedTier + 1) % PvPTier.all().size();
                    button.setMessage(Component.literal("Tier: " + PvPTier.all().get(selectedTier).displayName()));
                }).bounds(center - 110, top + 30, 220, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Player Import — coming next"),
                button -> Minecraft.getInstance().setScreenAndShow(new StatusScreen(this,
                        "Username and skin import is not implemented yet."))
        ).bounds(center - 110, top + 60, 220, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Arena Selector — coming next"),
                button -> Minecraft.getInstance().setScreenAndShow(new StatusScreen(this,
                        "Arena generation is not implemented yet."))
        ).bounds(center - 110, top + 90, 220, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Spawn Bot — coming next"),
                button -> Minecraft.getInstance().setScreenAndShow(new StatusScreen(this,
                        "Combat bot entities and AI are not implemented yet."))
        ).bounds(center - 110, top + 120, 220, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"),
                button -> this.onClose())
                .bounds(center - 110, top + 155, 220, 22).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("Choose a kit and tier to configure practice."),
                this.width / 2, 31, 0xFFB8B8B8);
    }
}
