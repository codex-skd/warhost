package com.skd.warhost.structure.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashSet;
import java.util.Set;

/** Mod dependency list of the scanner (1.12 GuiModSelection). */
public class GuiModSelection extends Screen {
    private final GuiStructureScanner parent;
    private final Set<String> mods;
    private EditBox input;

    public GuiModSelection(GuiStructureScanner parent) {
        super(Component.translatable("guistrings.select_mods"));
        this.parent = parent;
        this.mods = new LinkedHashSet<>(parent.getScannerContainer().getModDependencies());
    }

    @Override
    protected void init() {
        clearWidgets();
        input = new EditBox(this.font, this.width / 2 - 80, 30, 160, 18, Component.literal("modid"));
        addRenderableWidget(input);
        addRenderableWidget(Button.builder(Component.translatable("guistrings.add"), b -> {
            if (!input.getValue().isEmpty()) {
                mods.add(input.getValue());
                parent.getScannerContainer().updateModDependencies(mods);
                input.setValue("");
            }
        }).bounds(this.width / 2 - 80, 52, 75, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.remove"), b -> {
            if (!input.getValue().isEmpty() && mods.remove(input.getValue())) {
                parent.getScannerContainer().updateModDependencies(mods);
                input.setValue("");
            }
        }).bounds(this.width / 2 + 5, 52, 75, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height - 30, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xffffff);
        int y = 82;
        for (String mod : mods) {
            graphics.drawString(this.font, mod, this.width / 2 - 80, y, 0xdddddd);
            y += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
