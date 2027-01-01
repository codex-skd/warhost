package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.container.ContainerCombatOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiCombatOrder. */
public class GuiCombatOrder extends GuiContainerBase<ContainerCombatOrder> {
    private CompositeScrolled area;
    private boolean hasChanged;

    public GuiCombatOrder(ContainerCombatOrder menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 220;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, imageHeight);
        addGuiElement(area);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        int totalHeight = 8;
        for (int i = 0; i < getContainer().combatOrder.size(); i++) {
            BlockPos pos = getContainer().combatOrder.get(i);
            area.addGuiElement(new Label(8, totalHeight + 1, StringTools.formatPos(pos)));

            area.addGuiElement(new IndexedButton(120, totalHeight, 12, 12, "+", i) {
                @Override
                protected void onPressed() {
                    getContainer().combatOrder.increment(index);
                    hasChanged = true;
                    refreshGui();
                }
            });
            area.addGuiElement(new IndexedButton(132, totalHeight, 12, 12, "-", i) {
                @Override
                protected void onPressed() {
                    getContainer().combatOrder.decrement(index);
                    hasChanged = true;
                    refreshGui();
                }
            });
            area.addGuiElement(new IndexedButton(144, totalHeight, 60, 12, "guistrings.npc.remove_point", i) {
                @Override
                protected void onPressed() {
                    hasChanged = true;
                    getContainer().combatOrder.remove(index);
                    refreshGui();
                }
            });

            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (hasChanged) {
            getContainer().close();
        }
        return super.onGuiCloseRequested();
    }

    private static class IndexedButton extends Button {
        final int index;

        IndexedButton(int topLeftX, int topLeftY, int width, int height, String text, int index) {
            super(topLeftX, topLeftY, width, height, text);
            this.index = index;
        }
    }
}
