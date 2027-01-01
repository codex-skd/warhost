package com.skd.warhost.structure.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Invalid structure name warning (1.12 GuiStructureIncorrectName). */
public class GuiStructureIncorrectName extends Screen {
    private final GuiStructureScanner parent;

    public GuiStructureIncorrectName(GuiStructureScanner parent) {
        super(Component.translatable("guistrings.structure.incorrect_name"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height / 2 + 20, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 10, 0xff5555);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
