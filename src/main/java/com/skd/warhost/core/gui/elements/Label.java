package com.skd.warhost.core.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.FormattedText;

// Pulled into B1 because GuiElement.addTooltip builds its tooltip lines from Labels.
public class Label extends GuiElement {

    private String text;
    private boolean renderCentered = false;
    private int color = 0xffffffff;
    private boolean renderShadow;

    public Label(int topLeftX, int topLeftY, String text) {
        super(topLeftX, topLeftY);
        setText(text);
    }

    public Label setRenderCentered() {
        this.renderCentered = true;
        return this;
    }

    public Label setColor(int color) {
        this.color = color;
        return this;
    }

    public Label setShadow(boolean renderShadow) {
        this.renderShadow = renderShadow;
        return this;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            if (renderCentered) {
                drawText(guiGraphics, width / 2);
            } else {
                drawText(guiGraphics, 0);
            }
        }
    }

    private void drawText(GuiGraphics guiGraphics, int offset) {
        Font font = Minecraft.getInstance().font;
        if (width < font.width(text)) {
            guiGraphics.drawWordWrap(font, FormattedText.of(text), renderX - offset, renderY, width, 0xFFDDDDDD);
        } else {
            guiGraphics.drawString(font, text, renderX - offset, renderY, color, renderShadow);
        }
    }

    public void setText(String text) {
        if (text == null)
            text = "";
        this.text = I18n.get(text);
        this.setTooltipIfFound(text);
        this.width = Minecraft.getInstance().font.width(this.text);
        this.height = 8;
    }

    public String getText() {
        return text;
    }

}
