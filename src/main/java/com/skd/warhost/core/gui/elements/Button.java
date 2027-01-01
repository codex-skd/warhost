package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;

public class Button extends GuiElement {

    private boolean pressed = false;
    protected String text;
    protected int textX;
    protected int textY;

    public Button(int topLeftX, int topLeftY, int width, int height, String text) {
        super(topLeftX, topLeftY, width, height);
        this.setText(text);
        this.setTooltipIfFound(text);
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

    public final void setText(String text) {
        this.text = I18n.get(text);
        int tw = Minecraft.getInstance().font.width(this.text);
        if (tw > width) {
            width = tw;
        }
        textX = (width - tw) / 2;
        textY = (height - 8) / 2;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            int textureSize = 256;
            int startX = 0;
            int startY = enabled ? isMouseOverElement(mouseX, mouseY) ? 80 : 40 : 0;
            int textColor = startY == 80 ? 0xffffffa0 : 0xffffffff;//pale yellow or white
            int usedWidth = 256;
            int usedHeight = 40;
            RenderTools.renderQuarteredTexture(guiGraphics, widgetTexture1, textureSize, textureSize, startX, startY, usedWidth, usedHeight, renderX, renderY, width, height);
            guiGraphics.drawString(Minecraft.getInstance().font, text, renderX + textX, renderY + textY, textColor, true);
        }
    }

    /*
     * sub-classes may override this as an on-pressed callback
     * method is called whenever the 'pressed' sound is played.
     * uses built-in click listener for sound to trigger method
     */
    protected void onPressed() {
    }

    /*
     * Button-sensitive version of onPressed. 0 = LMB, 1 = RMB
     * @param mButton
     */
    protected void onPressed(int mButton) {
        onPressed(); // backwards compatibility
    }

}
