package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

public class Rectangle extends GuiElement {

    private final int color, hoverColor;

    /*
     * @param color, hoverColor RGBA colors
     */
    public Rectangle(int topLeftX, int topLeftY, int width, int height, int color, int hoverColor) {
        super(topLeftX, topLeftY, width, height);
        this.color = color;
        this.hoverColor = hoverColor;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(renderX, renderY, renderX + width, renderY + height, RenderTools.rgbaToArgb(getColor(mouseX, mouseY)));
    }

    protected int getColor(int mouseX, int mouseY) {
        return isMouseOverElement(mouseX, mouseY) ? hoverColor : color;
    }

}
