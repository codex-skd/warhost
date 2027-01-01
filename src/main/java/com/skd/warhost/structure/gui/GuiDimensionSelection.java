package com.skd.warhost.structure.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Dimension list of the scanner validation settings (1.12 GuiDimensionSelection). */
public class GuiDimensionSelection extends Screen {
    private final GuiStructureScanner parent;

    public GuiDimensionSelection(GuiStructureScanner parent) {
        super(Component.translatable("guistrings.select_dimensions"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height - 30, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xffffff);
        int y = 32;
        graphics.drawString(this.font, "Whitelist: " + parent.getScannerContainer().getValidator().isDimensionWhiteList(), 20, y, 0xffffff);
        y += 12;
        for (ResourceKey<Level> dimension : parent.getScannerContainer().getValidator().getAcceptedDimensions()) {
            graphics.drawString(this.font, dimension.location().toString(), 20, y, 0xdddddd);
            y += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
