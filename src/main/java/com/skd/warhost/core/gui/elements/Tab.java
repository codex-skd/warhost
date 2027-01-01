package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.interfaces.ITabCallback;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/*
 * tab element for use by CompositeTabbed.  Only has minimal self function
 *
 * @author Shadowmage
 */
public class Tab extends GuiElement {

    ITabCallback parent;
    String label;
    boolean top;

    public Tab(int topLeftX, int topLeftY, boolean top, String label, ITabCallback parentCaller) {
        super(topLeftX, topLeftY);
        this.width = Minecraft.getInstance().font.width(label) + 6;
        this.label = label;
        this.setTooltipIfFound(label);
        this.height = 14;
        this.parent = parentCaller;
        this.top = top;
        this.addNewListener(new Listener(Listener.MOUSE_UP) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (visible && enabled && !selected() && isMouseOverElement(evt.mx, evt.my)) {
                    setSelected(true);
                    playClickSound();
                    if (parent != null) {
                        parent.onTabSelected(Tab.this);
                    }
                }
                return true;
            }
        });
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            int y = 162;
            if (selected) {
                y = 138;
            }
            if (!top) {
                y += 48;
            }
            RenderTools.renderQuarteredTexture(guiGraphics, widgetTexture1, 256, 256, 152, y, 104, 24, renderX, renderY, width, 16);
            guiGraphics.drawString(Minecraft.getInstance().font, label, renderX + 3, renderY + 4, 0xffffffff, true);
        }
    }

}
