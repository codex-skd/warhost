package com.skd.warhost.core.gui.elements;

import com.mojang.math.Axis;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

public class Line extends GuiElement {

    int lineWidth;
    int color;
    int x2, y2;

    /*
     * @param color RGBA color
     */
    public Line(int topLeftX, int topLeftY, int x2, int y2, int lineWidth, int color) {
        super(topLeftX, topLeftY, x2 - topLeftX, y2 - topLeftY);
        this.color = color;
        this.x2 = x2 - topLeftX;
        this.y2 = y2 - topLeftY;
        this.lineWidth = lineWidth;
    }

    // GuiGraphics has no line primitive: draw a rotated filled bar of lineWidth thickness
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int length = Math.round((float) Math.sqrt((double) x2 * x2 + (double) y2 * y2));
        int top = -(lineWidth / 2);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(renderX, renderY, 0);
        guiGraphics.pose().mulPose(Axis.ZP.rotation((float) Math.atan2(y2, x2)));
        guiGraphics.fill(0, top, length, top + lineWidth, RenderTools.rgbaToArgb(color));
        guiGraphics.pose().popPose();
    }

}
