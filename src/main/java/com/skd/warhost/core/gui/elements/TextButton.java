package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class TextButton extends GuiElement {

    private final String text;
    private final int colorOutOfFocus;
    private final int colorInFocus;
    private boolean pressed = false;

    /*
     * @param colorOutOfFocus, colorInFocus ARGB colors
     */
    protected TextButton(int topLeftX, int topLeftY, int width, int height, String text, int colorOutOfFocus, int colorInFocus) {
        super(topLeftX, topLeftY, width, height);
        this.text = text;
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
            guiGraphics.drawString(Minecraft.getInstance().font, text, renderX, renderY, color, false);
        }
    }

}
