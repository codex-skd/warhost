package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.gui.TextureData;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

public abstract class ImageButton extends GuiElement {

    private final TextureData textureData;
    private final int colorOutOfFocus;
    private final int colorInFocus;
    private boolean pressed = false;

    /*
     * @param colorOutOfFocus, colorInFocus ARGB tint colors
     */
    public ImageButton(int topLeftX, int topLeftY, int width, int height, TextureData textureData, int colorOutOfFocus, int colorInFocus) {
        super(topLeftX, topLeftY, width, height);
        this.textureData = textureData;
        this.colorOutOfFocus = colorOutOfFocus;
        this.colorInFocus = colorInFocus;
        this.addNewListener(new Listener(Listener.MOUSE_UP) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (pressed && enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
                    playClickSound();
                    onPressed(evt.mButton);
                }
                pressed = false;
                return true;
            }
        });
        this.addNewListener(new Listener(Listener.MOUSE_DOWN) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (enabled && visible && isMouseOverElement(evt.mx, evt.my)) {
                    pressed = true;
                }
                return true;
            }
        });
    }

    protected abstract void onPressed(int mButton);

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            int color = isMouseOverElement(mouseX, mouseY) ? colorInFocus : colorOutOfFocus;
            guiGraphics.setColor((color >> 16 & 255) / 255.f, (color >> 8 & 255) / 255.f, (color & 255) / 255.f, (color >>> 24) / 255.f);
            RenderTools.renderQuarteredTexture(guiGraphics, textureData.getTexture(), textureData.getTextureWidth(), textureData.getTextureHeight(), textureData.getTextureU(), textureData.getTextureV(),
                    textureData.getPartWidth(), textureData.getPartHeight(), renderX, renderY, width, height);
            guiGraphics.setColor(1, 1, 1, 1);
        }
    }

}
