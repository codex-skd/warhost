package com.skd.warhost.core.gui.manual.elements;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.manual.IContentElement;
import net.minecraft.client.gui.GuiGraphics;

public abstract class BaseElementWrapper<T extends IContentElement> extends com.skd.warhost.core.gui.elements.GuiElement {
    private final GuiManual gui;
    private final T element;

    public BaseElementWrapper(GuiManual gui, int topLeftX, int topLeftY, int width, int height, T element) {
        super(topLeftX, topLeftY, width, height);
        this.gui = gui;
        this.element = element;
    }

    protected T getElement() {
        return element;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // subclasses draw their content
    }

    public int getTopLeftY() {
        return topLeftY;
    }

    public int getHeight() {
        return height;
    }

    public boolean shouldKeepWithNext() {
        return false;
    }

    protected GuiManual getGui() {
        return gui;
    }
}
