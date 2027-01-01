package com.skd.warhost.structure.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Biome list of the scanner validation settings (1.12 GuiStructureBiomeSelection). */
public class GuiStructureBiomeSelection extends Screen {
    private final GuiStructureScanner parent;

    public GuiStructureBiomeSelection(GuiStructureScanner parent) {
        super(Component.translatable("guistrings.select_biomes"));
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
        boolean whiteList = parent.getScannerContainer().getValidator().isBiomeWhiteList();
        graphics.drawString(this.font, "Whitelist: " + whiteList, 20, y, 0xffffff);
        y += 12;
        for (String biome : parent.getScannerContainer().getValidator().getBiomeList()) {
            graphics.drawString(this.font, biome, 20, y, 0xdddddd);
            y += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
