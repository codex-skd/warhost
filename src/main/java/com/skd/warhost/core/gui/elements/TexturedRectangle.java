package com.skd.warhost.core.gui.elements;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TexturedRectangle extends GuiElement {

    ResourceLocation texture;
    private final int tx, ty, u, v, uw, vh;

    public TexturedRectangle(int topLeftX, int topLeftY, int width, int height, ResourceLocation texture, int tx, int ty, int u, int v, int uw, int vh) {
        super(topLeftX, topLeftY, width, height);
        this.tx = tx;
        this.ty = ty;
        this.u = u;
        this.v = v;
        this.uw = uw;
        this.vh = vh;
        this.texture = texture;
    }

    public void setTexture(ResourceLocation texture) {
        this.texture = texture;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible && texture != null) {
            guiGraphics.blit(texture, renderX, renderY, width, height, u, v, uw, vh, tx, ty);
        }
    }

}
