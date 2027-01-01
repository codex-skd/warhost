package com.skd.warhost.core.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class RenderTools {
    /** Draws the used texture region from its four corners at real size; it only stretches when the render area is larger. */
    public static void renderQuarteredTexture(GuiGraphics g, ResourceLocation texture, int textureWidth, int textureHeight, int texStartX, int texStartY, int texUsedWidth, int texUsedHeight, int renderStartX, int renderStartY, int renderWidth, int renderHeight) {
        int halfW = renderWidth / 2;
        int halfH = renderHeight / 2;
        int halfU = Math.min(texUsedWidth / 2, halfW);
        int halfV = Math.min(texUsedHeight / 2, halfH);
        int restW = renderWidth - halfW;
        int restH = renderHeight - halfH;
        int uRight = texStartX + texUsedWidth - halfU;
        int vBottom = texStartY + texUsedHeight - halfV;

        g.blit(texture, renderStartX, renderStartY, halfW, halfH, texStartX, texStartY, halfU, halfV, textureWidth, textureHeight);
        g.blit(texture, renderStartX + halfW, renderStartY, restW, halfH, uRight, texStartY, halfU, halfV, textureWidth, textureHeight);
        g.blit(texture, renderStartX, renderStartY + halfH, halfW, restH, texStartX, vBottom, halfU, halfV, textureWidth, textureHeight);
        g.blit(texture, renderStartX + halfW, renderStartY + halfH, restW, restH, uRight, vBottom, halfU, halfV, textureWidth, textureHeight);
    }

    /** The 1.12 elements take 0xRRGGBBAA colors; GuiGraphics wants 0xAARRGGBB. */
    public static int rgbaToArgb(int rgba) {
        return (rgba << 24) | (rgba >>> 8);
    }

    private RenderTools() {
    }
}
