package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.npc.container.ContainerNpcPlayerOwnedTrade;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.trade.POTrade;
import com.skd.warhost.npc.trade.Trade;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** 1.12 GuiNpcPlayerOwnedTrade. */
public class GuiNpcPlayerOwnedTrade extends GuiContainerBase<ContainerNpcPlayerOwnedTrade> {
    private CompositeScrolled area;
    private boolean owner;

    public GuiNpcPlayerOwnedTrade(ContainerNpcPlayerOwnedTrade menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        int areaSize = imageHeight - 8 - 4 - 8 - 4 * 18;
        int areaY = 0;
        if (getContainer().entity.isOwner(minecraft.player)) {
            areaSize -= 12 + 8 + 4;
            areaY = 12 + 8 + 4;
            owner = true;
        }
        area = new CompositeScrolled(this, 0, areaY, imageWidth, areaSize);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        clearElements();
        if (owner) {
            addGuiElement(new Button(8, 8, 240, 12, "guistrings.inventory") {
                @Override
                protected void onPressed() {
                    AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_INVENTORY);
                }
            });
        }
        addGuiElement(area);
        if (getContainer().storage != null) {
            addTrades();
        } else {
            area.addGuiElement(new Label(8, 8, "guistrings.trader.missing_backpack"));
        }
    }

    private void addTrades() {
        int totalHeight = 8;
        if (getContainer().tradeList.isEmpty()) {
            area.addGuiElement(new Label(8, 8, "guistrings.trader.no_trade"));
        } else {
            for (int i = 0; i < getContainer().tradeList.size(); i++) {
                POTrade trade = (POTrade) getContainer().tradeList.get(i);
                if (trade.isAvailable(getContainer().storage)) {
                    totalHeight = addTrade(trade, i, totalHeight);
                }
            }
            if (totalHeight == 8) {
                area.addGuiElement(new Label(8, 8, "guistrings.trader.cant_trade"));
            }
        }
        area.setAreaSize(totalHeight);
    }

    private int addTrade(Trade trade, int tradeIndex, int startHeight) {
        int gridX = 0;
        int gridY = 0;
        for (int i = 0; i < trade.size(); i++) {
            int slotX = gridX * 18 + 8;
            int slotY = gridY * 18 + startHeight;
            addTradeInputSlot(trade, slotX, slotY, i);
            addTradeOutputSlot(trade, slotX + 3 * 18 + 9, slotY, i);
            gridX++;
            if (gridX >= 3) {
                gridX = 0;
                gridY++;
            }
        }
        int startWidth = 8 + 3 * 18;
        if (trade.size() < 3) {
            startWidth += (trade.size() - 3) * 18;
        }
        area.addGuiElement(new Label(startWidth + 1, startHeight + (gridY + 1) * 5, ">"));
        area.addGuiElement(new Button(2 * startWidth + 9, startHeight + 17, 70, 20, "guistrings.trade") {
            @Override
            protected void onPressed() {
                getContainer().doTrade(tradeIndex);
            }
        });
        startHeight += 18 * gridY;
        area.addGuiElement(new Line(0, startHeight + 1, imageWidth, startHeight + 1, 1, 0x000000ff));
        return startHeight + 5;
    }

    private void addTradeInputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getInputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this);
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_input_slot");
        }
        area.addGuiElement(slot);
    }

    private void addTradeOutputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getOutputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this);
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_output_slot");
        }
        area.addGuiElement(slot);
    }
}
