package com.skd.warhost.core.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class Tooltip {

    private final List<GuiElement> children = new ArrayList<>();
    int width, height;

    /*
     * actual size of the tooltip is width+8, height+8 (it draws some borders around the internals)
     */
    public Tooltip(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        if (mouseX + this.width > screenWidth) {
            mouseX -= 28 + this.width;
        }
        if (mouseY + this.height + 6 > screenHeight) {
            mouseY = screenHeight - this.height - 6;
        }

        // tooltip needs a right-offset from cursor
        mouseX += 12;

        for (GuiElement element : this.children) {
            element.updateGuiPosition(mouseX, mouseY);
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 400);// above items and other gui elements
        guiGraphics.enableScissor(mouseX - 4, mouseY - 4, mouseX + this.width + 4, mouseY + this.height + 4);
        drawBackground(guiGraphics, mouseX, mouseY);
        for (GuiElement element : this.children) {
            element.render(guiGraphics, -1000, -1000, partialTick);
        }
        guiGraphics.disableScissor();
        guiGraphics.pose().popPose();
    }

    public final void addTooltipElement(GuiElement element) {
        if (this.width < element.width) {
            this.width = element.width + 2;
        }
        if (this.height < element.height) {
            this.height = element.height + 2;
        }
        this.children.add(element);
    }

    private void drawBackground(GuiGraphics g, int mouseX, int mouseY) {
        int color1 = -267386864;
        g.fillGradient(mouseX - 3, mouseY - 4, mouseX + this.width + 3, mouseY - 3, color1, color1);
        g.fillGradient(mouseX - 3, mouseY + this.height + 3, mouseX + this.width + 3, mouseY + this.height + 4, color1, color1);
        g.fillGradient(mouseX - 3, mouseY - 3, mouseX + this.width + 3, mouseY + this.height + 3, color1, color1);
        g.fillGradient(mouseX - 4, mouseY - 3, mouseX - 3, mouseY + this.height + 3, color1, color1);
        g.fillGradient(mouseX + this.width + 3, mouseY - 3, mouseX + this.width + 4, mouseY + this.height + 3, color1, color1);
        int color2 = 1347420415;
        int color3 = (color2 & 16711422) >> 1 | color2 & -16777216;
        g.fillGradient(mouseX - 3, mouseY - 3 + 1, mouseX - 3 + 1, mouseY + this.height + 3 - 1, color2, color3);
        g.fillGradient(mouseX + this.width + 2, mouseY - 3 + 1, mouseX + this.width + 3, mouseY + this.height + 3 - 1, color2, color3);
        g.fillGradient(mouseX - 3, mouseY - 3, mouseX + this.width + 3, mouseY - 3 + 1, color2, color2);
        g.fillGradient(mouseX - 3, mouseY + this.height + 2, mouseX + this.width + 3, mouseY + this.height + 3, color3, color3);
    }

}
