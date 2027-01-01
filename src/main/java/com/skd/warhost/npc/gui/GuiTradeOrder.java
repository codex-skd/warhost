package com.skd.warhost.npc.gui;

import com.skd.warhost.core.block.Direction;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Line;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.container.ContainerTradeOrder;
import com.skd.warhost.npc.trade.POTradeDepositEntry;
import com.skd.warhost.npc.trade.POTradeList;
import com.skd.warhost.npc.trade.POTradePoint;
import com.skd.warhost.npc.trade.POTradeRestockData;
import com.skd.warhost.npc.trade.POTradeRoute;
import com.skd.warhost.npc.trade.POTradeWithdrawEntry;
import com.skd.warhost.npc.trade.Trade;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 1.12 GuiTradeOrder: trades, route and restock tabs. */
public class GuiTradeOrder extends GuiContainerBase<ContainerTradeOrder> {
    private CompositeScrolled tradesArea;
    private CompositeScrolled routeArea;
    private CompositeScrolled restockArea;
    private Button tradeButton;
    private Button routeButton;
    private Button restockButton;
    private Button currentMode;

    public GuiTradeOrder(ContainerTradeOrder menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().onClose();
        return super.onGuiCloseRequested();
    }

    @Override
    public void initElements() {
        int areaHeight = imageHeight - 24 - 4 - 4 - 8 - 4 * 18;
        tradesArea = new CompositeScrolled(this, 0, 24, imageWidth, areaHeight);
        routeArea = new CompositeScrolled(this, 0, 24, imageWidth, areaHeight);
        restockArea = new CompositeScrolled(this, 0, 24, imageWidth, areaHeight);
        tradeButton = new Button(8, 8, 75, 12, "guistrings.npc.trades") {
            @Override
            protected void onPressed() {
                currentMode = tradeButton;
                refreshGui();
            }
        };
        routeButton = new Button(83, 8, 75, 12, "guistrings.npc.route") {
            @Override
            protected void onPressed() {
                currentMode = routeButton;
                refreshGui();
            }
        };
        restockButton = new Button(158, 8, 75, 12, "guistrings.npc.restock") {
            @Override
            protected void onPressed() {
                currentMode = restockButton;
                refreshGui();
            }
        };
        currentMode = tradeButton;
    }

    @Override
    public void setupElements() {
        clearElements();
        addGuiElement(tradeButton);
        addGuiElement(routeButton);
        addGuiElement(restockButton);
        if (currentMode == routeButton) {
            addGuiElement(routeArea);
            tradeButton.setEnabled(true);
            routeButton.setEnabled(false);
            restockButton.setEnabled(true);
            setupRouteMode();
        } else if (currentMode == restockButton) {
            addGuiElement(restockArea);
            tradeButton.setEnabled(true);
            routeButton.setEnabled(true);
            restockButton.setEnabled(false);
            setupRestockMode();
        } else {
            addGuiElement(tradesArea);
            tradeButton.setEnabled(false);
            routeButton.setEnabled(true);
            restockButton.setEnabled(true);
            setupTradeMode();
        }
    }

    private void setupTradeMode() {
        tradesArea.clearElements();
        POTradeList tradeList = getContainer().orders.getTradeList();
        int totalHeight = 8;
        for (int i = 0; i < tradeList.size(); i++) {
            totalHeight = addTrade(tradeList.get(i), i, totalHeight);
        }
        tradesArea.addGuiElement(new Button(8, totalHeight, imageWidth - 20, 12, "guistrings.new_trade") {
            @Override
            protected void onPressed() {
                tradeList.addNewTrade();
                refreshGui();
            }
        });
        tradesArea.setAreaSize(totalHeight + 12);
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
        tradesArea.addGuiElement(new Label(startWidth + 1, startHeight + (gridY + 1) * 5, ">"));
        addTradeControls(startWidth, startHeight, tradeIndex);
        startHeight += 18 * gridY;
        tradesArea.addGuiElement(new Line(0, startHeight + 1, imageWidth, startHeight + 1, 1, 0x000000ff));
        return startHeight + 5;
    }

    private void addTradeControls(int startWidth, int startHeight, int tradeNum) {
        POTradeList tradeList = getContainer().orders.getTradeList();
        int infoX = 2 * startWidth + 5;
        tradesArea.addGuiElement(new Button(infoX, startHeight - 1, 55, 12, "guistrings.up") {
            @Override
            protected void onPressed() {
                tradeList.increment(tradeNum);
                refreshGui();
            }
        });
        tradesArea.addGuiElement(new Button(infoX, startHeight + 3 * 18 - 13, 55, 12, "guistrings.down") {
            @Override
            protected void onPressed() {
                tradeList.decrement(tradeNum);
                refreshGui();
            }
        });
        tradesArea.addGuiElement(new Button(infoX, startHeight + 20, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                tradeList.remove(tradeNum);
                refreshGui();
            }
        });
    }

    private void addTradeInputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getInputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                setItem(copy);
                trade.setInputStack(slotNum, copy);
            }
        };
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_input_slot");
        }
        tradesArea.addGuiElement(slot);
    }

    private void addTradeOutputSlot(Trade trade, int x, int y, int slotNum) {
        ItemStack stack = trade.getOutputStack(slotNum);
        ItemSlot slot = new ItemSlot(x, y, stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                setItem(copy);
                trade.setOutputStack(slotNum, copy);
            }
        };
        if (stack.isEmpty()) {
            slot.addTooltip("guistrings.npc.trade_output_slot");
        }
        tradesArea.addGuiElement(slot);
    }

    private void setupRouteMode() {
        routeArea.clearElements();
        POTradeRoute route = getContainer().orders.getRoute();
        int totalHeight = 8;
        for (int i = 0; i < route.size(); i++) {
            totalHeight = addRoutePoint(route.get(i), i, totalHeight);
        }
        routeArea.setAreaSize(totalHeight);
    }

    private int addRoutePoint(POTradePoint point, int index, int startHeight) {
        net.minecraft.core.BlockPos pos = point.getPosition();
        String blockName = "Unknown Block";
        if (minecraft.level.isLoaded(pos)) {
            blockName = minecraft.level.getBlockState(pos).getBlock().getName().getString();
        }
        routeArea.addGuiElement(new Label(8, startHeight, blockName));
        routeArea.addGuiElement(new Label(8, startHeight + 12, StringTools.formatPos(pos)));

        routeArea.addGuiElement(new Button(120, startHeight, 55, 12, "guistrings.up") {
            @Override
            protected void onPressed() {
                getContainer().orders.getRoute().decrementRoutePoint(index);
                refreshGui();
            }
        });
        routeArea.addGuiElement(new Button(120, startHeight + 24, 55, 12, "guistrings.down") {
            @Override
            protected void onPressed() {
                getContainer().orders.getRoute().incrementRoutePoint(index);
                refreshGui();
            }
        });
        routeArea.addGuiElement(new Button(120, startHeight + 12, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                getContainer().orders.getRoute().deleteRoutePoint(index);
                refreshGui();
            }
        });

        Checkbox upkeep = new Checkbox(179, startHeight, 12, 12, "guistrings.upkeep") {
            @Override
            public void onToggled() {
                getContainer().orders.getRoute().setUpkeep(index, checked());
            }
        };
        upkeep.setChecked(point.shouldUpkeep());
        routeArea.addGuiElement(upkeep);

        routeArea.addGuiElement(new Label(179, startHeight + 13, "guistrings.delay"));
        NumberInput delayInput = new NumberInput(179, startHeight + 24, 55, point.getDelay(), this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().orders.getRoute().setPointDelay(index, (int) value);
            }
        };
        delayInput.setIntegerValue();
        routeArea.addGuiElement(delayInput);

        startHeight += 36;
        routeArea.addGuiElement(new Line(0, startHeight + 2, imageWidth, startHeight + 2, 1, 0x000000ff));
        return startHeight + 7;
    }

    private void setupRestockMode() {
        POTradeRestockData restock = getContainer().orders.getRestockData();
        restockArea.clearElements();
        int totalHeight = 8;

        restockArea.addGuiElement(new Label(120, totalHeight, "guistrings.deposit").setRenderCentered());
        totalHeight += 12;
        restockArea.addGuiElement(new Label(70, totalHeight, restock.getDepositPoint() == null
                ? "guistrings.none" : StringTools.formatPos(restock.getDepositPoint())));
        restockArea.addGuiElement(new Label(8, totalHeight, "guistrings.position"));
        totalHeight += 12;
        restockArea.addGuiElement(new Label(8, totalHeight, "guistrings.side"));
        restockArea.addGuiElement(new Button(70, totalHeight, 55, 12,
                Direction.getDirectionFor(restock.getDepositSide()).getTranslationKey()) {
            @Override
            protected void onPressed() {
                net.minecraft.core.Direction dir = net.minecraft.core.Direction.values()[
                        (restock.getDepositSide().ordinal() + 1) % net.minecraft.core.Direction.values().length];
                setText(Direction.getDirectionFor(restock.getDepositSide()).getTranslationKey());
                restock.setDepositPoint(restock.getDepositPoint(), dir);
            }
        });
        totalHeight += 16;

        List<POTradeDepositEntry> depositList = restock.getDepositList();
        for (int i = 0; i < depositList.size(); i++) {
            totalHeight = addDepositEntry(depositList.get(i), i, totalHeight);
        }
        restockArea.addGuiElement(new Button(8, totalHeight, 120, 12, "guistrings.new_deposit") {
            @Override
            protected void onPressed() {
                restock.addDepositEntry();
                refreshGui();
            }
        });
        totalHeight += 14;
        restockArea.addGuiElement(new Line(0, totalHeight, imageWidth, totalHeight, 2, 0x000000ff));
        totalHeight += 4;

        restockArea.addGuiElement(new Label(120, totalHeight, "guistrings.withdraw").setRenderCentered());
        totalHeight += 12;
        restockArea.addGuiElement(new Label(70, totalHeight, restock.getWithdrawPoint() == null
                ? "guistrings.none" : StringTools.formatPos(restock.getWithdrawPoint())));
        restockArea.addGuiElement(new Label(8, totalHeight, "guistrings.position"));
        totalHeight += 12;
        restockArea.addGuiElement(new Label(8, totalHeight, "guistrings.side"));
        restockArea.addGuiElement(new Button(70, totalHeight, 55, 12,
                Direction.getDirectionFor(restock.getWithdrawSide()).getTranslationKey()) {
            @Override
            protected void onPressed() {
                net.minecraft.core.Direction dir = net.minecraft.core.Direction.values()[
                        (restock.getWithdrawSide().ordinal() + 1) % net.minecraft.core.Direction.values().length];
                setText(Direction.getDirectionFor(restock.getWithdrawSide()).getTranslationKey());
                restock.setWithdrawPoint(restock.getWithdrawPoint(), dir);
            }
        });
        totalHeight += 16;

        List<POTradeWithdrawEntry> withdrawList = restock.getWithdrawList();
        for (int i = 0; i < withdrawList.size(); i++) {
            totalHeight = addWithdrawEntry(withdrawList.get(i), i, totalHeight);
        }
        restockArea.addGuiElement(new Button(8, totalHeight, 120, 12, "guistrings.new_withdraw") {
            @Override
            protected void onPressed() {
                restock.addWithdrawEntry();
                refreshGui();
            }
        });
        restockArea.setAreaSize(totalHeight + 14);
    }

    private int addDepositEntry(POTradeDepositEntry entry, int index, int startHeight) {
        restockArea.addGuiElement(new ItemSlot(8, startHeight, entry.getFilter(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                entry.setFilter(copy);
                setItem(copy);
            }
        });
        restockArea.addGuiElement(new Button(30, startHeight + 3, 120, 12, entry.getType().toString()) {
            @Override
            protected void onPressed() {
                entry.toggleType();
                setText(entry.getType().toString());
            }
        });
        restockArea.addGuiElement(new Button(154, startHeight + 3, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                getContainer().orders.getRestockData().removeDepositEntry(index);
                refreshGui();
            }
        });
        return startHeight + 23;
    }

    private int addWithdrawEntry(POTradeWithdrawEntry entry, int index, int startHeight) {
        restockArea.addGuiElement(new ItemSlot(8, startHeight, entry.getFilter(), this) {
            @Override
            public void onSlotClicked(ItemStack clicked, boolean rightClicked) {
                ItemStack copy = clicked.isEmpty() ? ItemStack.EMPTY : clicked.copy();
                entry.setFilter(copy);
                setItem(copy);
            }
        });
        restockArea.addGuiElement(new Button(30, startHeight + 3, 120, 12, entry.getType().toString()) {
            @Override
            protected void onPressed() {
                entry.toggleType();
                setText(entry.getType().toString());
            }
        });
        restockArea.addGuiElement(new Button(154, startHeight + 3, 55, 12, "guistrings.delete") {
            @Override
            protected void onPressed() {
                getContainer().orders.getRestockData().removeWithdrawEntry(index);
                refreshGui();
            }
        });
        return startHeight + 23;
    }
}
