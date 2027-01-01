package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.validation.StructureValidationType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Validation type/properties of the held scanner (1.12 GuiStructureValidationSettings). */
public class GuiStructureValidationSettings extends Screen {
    private final GuiStructureScanner parent;
    private StructureValidationType type;

    public GuiStructureValidationSettings(GuiStructureScanner parent) {
        super(Component.translatable("guistrings.setup_validation"));
        this.parent = parent;
        this.type = StructureValidationType.getTypeFromName(parent.getScannerContainer().getValidationTypeName())
                .orElse(StructureValidationType.GROUND);
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(Button.builder(Component.literal("Validation: " + type.getName()), b -> {
            StructureValidationType[] values = StructureValidationType.values();
            type = values[(type.ordinal() + 1) % values.length];
            parent.getScannerContainer().setValidator(type.getValidator());
            init();
        }).bounds(this.width / 2 - 80, 30, 160, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("guistrings.done"), b -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 35, this.height - 30, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xffffff);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
