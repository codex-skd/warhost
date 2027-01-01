package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/*
 * base class for gui elements that contain other elements
 * E.G. Scrollable area, Tabbed area, Multi-button controls
 *
 * @author John
 */
public class Composite extends GuiElement {

    protected List<GuiElement> elements = new ArrayList<>();

    private final GuiContainerBase<?> gui;

    public GuiContainerBase<?> getGui() {
        return gui;
    }

    public Composite(GuiContainerBase<?> gui, int topLeftX, int topLeftY, int width, int height) {
        super(topLeftX, topLeftY, width, height);
        this.gui = gui;
        addDefaultListeners();
        this.keyboardInterface = true;
        this.mouseInterface = true;
    }

    /*
     * sub-classes should override this method to add their custom default listeners. *
     */
    protected void addDefaultListeners() {
        this.addNewListener(new Listener(Listener.ALL_EVENTS) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if ((evt.type & Listener.KEY_TYPES) != 0) {
                    for (GuiElement element : elements) {
                        element.handleKeyboardInput(evt);
                    }
                } else if ((evt.type & Listener.MOUSE_TYPES) != 0) {
                    if (isMouseOverElement(evt.mx, evt.my)) {
                        /*
                         * adjust mouse event position for relative to composite
                         */
                        int x = evt.mx;
                        int y = evt.my;
                        for (GuiElement element : elements) {
                            element.handleMouseInput(evt);
                        }
                        evt.mx = x;
                        evt.my = y;
                    } else if (evt.type == Listener.MOUSE_UP) {
                        for (GuiElement element : elements) {
                            element.setSelected(false);
                        }
                    }
                }
                return true;
            }
        });
    }

    public void clearElements() {
        this.gui.onCompositeCleared(elements);
        this.elements.clear();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!isMouseOverElement(mouseX, mouseY)) {
            mouseX = Integer.MIN_VALUE;
            mouseY = Integer.MIN_VALUE;
        }
        setViewport(guiGraphics);
        if (drawBackground()) {
            RenderTools.renderQuarteredTexture(guiGraphics, backgroundTextureLocation, 256, 256, 0, 0, 256, 240, renderX, renderY, width, height);
        }
        for (GuiElement element : this.elements) {
            element.render(guiGraphics, mouseX, mouseY, partialTick);
        }
        popViewport(guiGraphics);
    }

    protected boolean drawBackground() {
        return true;
    }

    public void addGuiElement(GuiElement element) {
        if (!this.elements.contains(element)) {
            this.elements.add(element);
        }
    }

    protected void setViewport(GuiGraphics guiGraphics) {
        int x = renderX + getPaddingX();
        int y = renderY + getPaddingY();
        int w = width - 2 * getPaddingX();
        int h = height - 2 * getPaddingY();
        GuiContainerBase.pushViewport(guiGraphics, x, y, w, h);
    }

    protected int getPaddingY() {
        return 3;
    }

    protected int getPaddingX() {
        return 3;
    }

    protected void popViewport(GuiGraphics guiGraphics) {
        GuiContainerBase.popViewport(guiGraphics);
    }

    /*
     * sub-classes of Composite should override this method
     * to feed their current scrolled position into their elements
     * (e.g. scrollbar composite will use scrollbar pos)
     */
    @Override
    public void updateGuiPosition(int guiLeft, int guiTop) {
        super.updateGuiPosition(guiLeft, guiTop);
        updateElementPositions();
    }

    protected void updateElementPositions() {
        for (GuiElement element : this.elements) {
            element.updateGuiPosition(renderX, renderY);
        }
    }

    public boolean isMouseOverSubElement(int mx, int my) {
        for (GuiElement el : this.elements) {
            if (el.isMouseOverElement(mx, my)) {
                return true;
            }
        }
        return false;
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

}
