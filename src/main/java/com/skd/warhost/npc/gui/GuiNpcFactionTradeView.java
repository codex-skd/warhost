package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.npc.container.ContainerNpcFactionTradeView;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.trade.FactionTrade;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** 1.12 GuiNpcFactionTradeView. */
public class GuiNpcFactionTradeView extends GuiContainerBase<ContainerNpcFactionTradeView> {
    private Button inventoryButton;
    private Button setupButton;
    private CompositeScrolled area;

    public GuiNpcFactionTradeView(ContainerNpcFactionTradeView menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        boolean creative = minecraft.player != null && minecraft.player.isCreative();
        int areaYSize = creative ? imageHeight - 24 - 16 - 4 - 4 * 18 : imageHeight - 16 - 4 - 4 * 18;
        area = new CompositeScrolled(this, 0, creative ? 24 : 0, imageWidth, areaYSize);
        inventoryButton = new Button(8, 8, 120, 12, "guistrings.inventory") {
            @Override
            protected void onPressed() {
                AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_INVENTORY);
            }
        };
        setupButton = new Button(128, 8, 120, 12, "guistrings.trade_setup") {
            @Override
            protected void onPressed() {
                AWNPCMenus.requestNpcGui(minecraft.player, getContainer().entity, AWNPCMenus.GUI_NPC_FACTION_TRADE_SETUP);
            }
        };
    }

    @Override
    public void setupElements() {
        clearElements();
        addGuiElement(area);
        if (minecraft.player != null && minecraft.player.isCreative()) {
            addGuiElement(inventoryButton);
            addGuiElement(setupButton);
        }
        addTrades();
    }

    private void addTrades() {
        area.clearElements();
        int totalHeight = 8;
        if (getContainer().tradeList.isEmpty()) {
            area.addGuiElement(new Label(8, 8, "guistrings.trader.no_trade"));
        } else {
            for (int i = 0; i < getContainer().tradeList.size(); i++) {
                totalHeight = addTrade(getContainer().tradeList.get(i), i, totalHeight);
            }
        }
        area.setAreaSize(totalHeight);
    }

    private int addTrade(FactionTrade trade, int tradeNum, int startHeight) {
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
        startWidth = startWidth * 2 + 9;

        if (trade.getCurrentAvailable() <= 0) {
            area.addGuiElement(new Label(startWidth, startHeight,
                    Component.translatable("guistrings.trade_unavailable").getString()));
            long refillsIn = trade.getRefillTime() - getContainer().getWorld().getGameTime();
            if (refillsIn < 0) {
                refillsIn = 0;
            }
            long seconds = (refillsIn / 20) % 60;
            long minutes = (refillsIn / (60 * 20)) % 60;
            long hours = (refillsIn / (60 * 60 * 20)) % 24;
            long days = refillsIn / (24 * 60 * 60 * 20);
            area.addGuiElement(new Label(startWidth, startHeight + 12,
                    Component.translatable("guistrings.trade_refills_in").getString()));
            area.addGuiElement(new Label(startWidth, startHeight + 24,
                    Component.translatable("guistrings.trade_refill_time", days, hours, minutes, seconds).getString()));
        } else {
            area.addGuiElement(new Button(startWidth, startHeight + 17, 70, 20, "guistrings.trade") {
                @Override
                protected void onPressed() {
                    getContainer().doTrade(tradeNum);
                    refreshGui();
                }
            });
            area.addGuiElement(new Label(startWidth, startHeight,
                    Component.translatable("guistrings.trades_available", trade.getCurrentAvailable()).getString()));
        }
        startHeight += 18 * gridY;
        area.addGuiElement(new Line(0, startHeight + 1, imageWidth, startHeight + 1, 1, 0x000000ff));
        return startHeight + 5;
    }

    private void addTradeInputSlot(FactionTrade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getInputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this);
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_input_slot");
        }
        area.addGuiElement(slot);
    }

    private void addTradeOutputSlot(FactionTrade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getOutputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this);
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_output_slot");
        }
        area.addGuiElement(slot);
    }
}
