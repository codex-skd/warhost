package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.GuiSelectFromList;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.npc.container.ContainerNpcFactionTradeSetup;
import com.skd.warhost.npc.registry.FactionTradeListRegistry;
import com.skd.warhost.npc.registry.FactionTradeListTemplate;
import com.skd.warhost.npc.trade.FactionTrade;
import com.skd.warhost.npc.trade.FactionTradeList;
import com.skd.warhost.npc.trade.Trade;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 1.12 GuiNpcFactionTradeSetup. */
public class GuiNpcFactionTradeSetup extends GuiContainerBase<ContainerNpcFactionTradeSetup> {
    private CompositeScrolled area;
    private FactionTradeList tradeList;

    public GuiNpcFactionTradeSetup(ContainerNpcFactionTradeSetup menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 320;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, imageHeight - 16 - 4 - 4 * 18);
        addGuiElement(area);

        addGuiElement(new Button(170, imageHeight - 85, imageWidth - 174, 12, "guistrings.select_trade_template") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiSelectFromList<>(GuiNpcFactionTradeSetup.this, "",
                        s -> s, () -> getTemplateList(getContainer().entity.getFaction()), s -> {
                    setTradeListFromTemplate(s, getContainer().entity.getFaction());
                    refreshGui();
                }, true));
            }

            private void setTradeListFromTemplate(String templateName, String factionName) {
                GuiNpcFactionTradeSetup.this.getContainer().setTradeList(
                        FactionTradeListRegistry.getDefaults().getOrDefault(templateName,
                                        FactionTradeListRegistry.getFactionDefaults(factionName)
                                                .getOrDefault(templateName, FactionTradeListTemplate.EMPTY))
                                .toTradeList());
            }

            private List<String> getTemplateList(String factionName) {
                Set<String> templates = new HashSet<>(FactionTradeListRegistry.getDefaults().keySet());
                templates.addAll(FactionTradeListRegistry.getFactionDefaults(factionName).keySet());
                return templates.stream().sorted(Comparator.naturalOrder()).collect(Collectors.toList());
            }
        });

        addGuiElement(new Button(170, imageHeight - 69, imageWidth - 174, 12, "guistrings.save_to_trade_template") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiTradeTemplateSave(GuiNpcFactionTradeSetup.this));
            }
        });
    }

    @Override
    public void setupElements() {
        area.clearElements();
        tradeList = getContainer().tradeList;
        if (tradeList == null) {
            return;
        }
        int totalHeight = 8;
        for (int i = 0; i < tradeList.size(); i++) {
            totalHeight = addTrade(tradeList.get(i), totalHeight, i);
        }
        area.addGuiElement(new Button(8, totalHeight, imageWidth - 8 - 16, 12, "guistrings.new_trade") {
            @Override
            protected void onPressed() {
                tradeList.addNewTrade();
                getContainer().tradesChanged = true;
                refreshGui();
            }
        });
        area.setAreaSize(totalHeight + 12);
    }

    private int addTrade(Trade trade, int startHeight, int tradeNum) {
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
        addTradeControls((FactionTrade) trade, startHeight, tradeNum);
        startHeight += 18 * gridY;
        area.addGuiElement(new Line(0, startHeight + 1, imageWidth, startHeight + 1, 1, 0x000000ff));
        return startHeight + 5;
    }

    private void addTradeControls(FactionTrade trade, int startHeight, int tradeNum) {
        int controlY = startHeight - 1;
        int startWidth = 8 + 3 * 18;
        if (trade.size() < 3) {
            startWidth += (trade.size() - 3) * 18;
        }
        int infoX = startWidth * 2 + 5;
        area.addGuiElement(new Button(infoX, controlY, 55, 12, "guistrings.up") {
            @Override
            protected void onPressed() {
                tradeList.increment(tradeNum);
                getContainer().tradesChanged = true;
                refreshGui();
            }
        });
        area.addGuiElement(new Button(infoX, controlY + 3 * 18 - 12, 55, 12, "guistrings.down") {
            @Override
            protected void onPressed() {
                tradeList.decrement(tradeNum);
                getContainer().tradesChanged = true;
                refreshGui();
            }
        });
        area.addGuiElement(new Button(infoX, controlY + 21, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                tradeList.remove(tradeNum);
                getContainer().tradesChanged = true;
                refreshGui();
            }
        });
        area.addGuiElement(new Label(startWidth + 1, controlY + 20, ">"));
        area.addGuiElement(new Label(infoX + 55 + 4, controlY + 1, "guistrings.max_trades"));
        area.addGuiElement(new Label(infoX + 55 + 4, controlY + 18 + 1, "guistrings.refill_frequency"));
        NumberInput tradeInput = new NumberInput(infoX + 55 + 4 + 60, controlY, 40, trade.getMaxAvailable(), this) {
            @Override
            public void onValueUpdated(float value) {
                trade.setMaxAvailable((int) value);
                getContainer().tradesChanged = true;
            }
        };
        tradeInput.setIntegerValue();
        area.addGuiElement(tradeInput);
        NumberInput refillInput = new NumberInput(infoX + 55 + 4 + 60, controlY + 18, 40, trade.getRefillFrequency(), this) {
            @Override
            public void onValueUpdated(float value) {
                trade.setRefillFrequency((int) value);
                getContainer().tradesChanged = true;
            }
        };
        refillInput.setIntegerValue();
        refillInput.setAllowNegative();
        area.addGuiElement(refillInput);
    }

    private void addTradeInputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getInputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                setItem(copy);
                trade.setInputStack(slotNum, copy);
                getContainer().tradesChanged = true;
            }
        };
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_input_slot");
        }
        area.addGuiElement(slot);
    }

    private void addTradeOutputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getOutputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                setItem(copy);
                trade.setOutputStack(slotNum, copy);
                getContainer().tradesChanged = true;
            }
        };
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_output_slot");
        }
        area.addGuiElement(slot);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().onGuiClosed();
        return super.onGuiCloseRequested();
    }
}
