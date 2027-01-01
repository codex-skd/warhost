package com.skd.warhost.core.gui.elements;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TexturedRectangleLive extends GuiElement {

    ResourceLocation tex;
    int tx, ty, u, v, uw, vh;

    public TexturedRectangleLive(int topLeftX, int topLeftY, int width, int height, int tx, int ty, int u, int v, int uw, int vh, ResourceLocation tex) {
        super(topLeftX, topLeftY, width, height);
        this.tx = tx;//texture X size
        this.ty = ty;//texture Y size
        this.u = u;//start position in texture X axis
        this.v = v;//start position in texture Y axis
        this.uw = uw;//width of used texture
        this.vh = vh;//height of used texture
        this.tex = tex;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            guiGraphics.blit(tex, renderX, renderY, width, height, u, v, uw, vh, tx, ty);
        }
    }

}
