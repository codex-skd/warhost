package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWarehouseStorage;
import com.skd.warhost.automation.tile.warehouse2.WarehouseStorageFilter;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeItemSlots;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.GuiElement;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.inventory.ItemHashEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 1.12 GuiWarehouseStorage. */
public class GuiWarehouseStorage extends GuiContainerBase<ContainerWarehouseStorage> {
    private CompositeScrolled area;
    private CompositeItemSlots area2;

    public GuiWarehouseStorage(ContainerWarehouseStorage menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, 74);
        addGuiElement(area);

        area2 = new CompositeItemSlots(this, 0, 74, imageWidth, 74, this);
        area2.addNewListener(new Listener(Listener.MOUSE_DOWN) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (evt.mButton == 0 && widget.isMouseOverElement(evt.mx, evt.my) && !area2.isMouseOverSubElement(evt.mx, evt.my)) {
                    getContainer().handleClientRequestSpecific(ItemStack.EMPTY, hasShiftDown(), false);
                }
                return true;
            }
        });
        addGuiElement(area2);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        area2.clearElements();
        addInventoryViewElements();
        List<WarehouseStorageFilter> filters = getContainer().filters;
        int totalHeight = 8;
        for (WarehouseStorageFilter filter : filters) {
            area.addGuiElement(new FilterItemSlot(8, totalHeight, filter, this));
            String name = filter.getFilterItem().isEmpty() ? "" : filter.getFilterItem().getHoverName().getString();
            area.addGuiElement(new Label(20 + 8, totalHeight + 4, name));
            area.addGuiElement(new FilterRemoveButton(imageWidth - 16 - 12, totalHeight + 3, filter));
            totalHeight += 18;
        }
        if (filters.size() < 10) {
            area.addGuiElement(new Button(8, totalHeight, 95, 12, "guistrings.automation.new_filter") {
                @Override
                protected void onPressed() {
                    getContainer().filters.add(new WarehouseStorageFilter(ItemStack.EMPTY));
                    getContainer().sendFiltersToServer();
                    refreshGui();
                }
            });
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);
    }

    private void addInventoryViewElements() {
        int x = 0;
        int y = 0;
        int totalSize = 22;
        for (ItemHashEntry entry : getContainer().itemMap.keySet()) {
            if (x >= 9) {
                x = 0;
                y++;
                totalSize += 18;
            }
            int qty = getContainer().itemMap.getCount(entry);
            ItemStack stack = entry.getItemStack().copy();
            stack.setCount(qty);
            area2.addGuiElement(new ItemSlot(4 + x * 18, 4 + y * 18, stack, this) {
                @Override
                public void onSlotClicked(ItemStack clickedStack, boolean rightClicked) {
                    ItemStack reqStack = getStack();
                    if (!(rightClicked && hasShiftDown()) && !reqStack.isEmpty()
                            && ItemStack.isSameItemSameComponents(reqStack, clickedStack)) {
                        reqStack = ItemStack.EMPTY;
                    }
                    getContainer().handleClientRequestSpecific(reqStack, hasShiftDown(), rightClicked);
                }
            });
            x++;
        }
        area2.setAreaSize(totalSize);
    }

    private class FilterRemoveButton extends Button {
        private final WarehouseStorageFilter filter;

        private FilterRemoveButton(int topLeftX, int topLeftY, WarehouseStorageFilter filter) {
            super(topLeftX, topLeftY, 12, 12, "-");
            this.filter = filter;
        }

        @Override
        protected void onPressed() {
            getContainer().filters.remove(filter);
            getContainer().sendFiltersToServer();
            refreshGui();
        }
    }

    private class FilterItemSlot extends ItemSlot {
        private final WarehouseStorageFilter filter;

        private FilterItemSlot(int topLeftX, int topLeftY, WarehouseStorageFilter filter, com.skd.warhost.core.interfaces.ITooltipRenderer render) {
            super(topLeftX, topLeftY, filter.getFilterItem(), render);
            this.filter = filter;
        }

        @Override
        public void onSlotClicked(ItemStack stack, boolean rightClicked) {
            ItemStack in = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
            setItem(in);
            if (!in.isEmpty()) {
                in.setCount(1);
            }
            filter.setFilterItem(in.isEmpty() ? ItemStack.EMPTY : in.copy());
            getContainer().sendFiltersToServer();
        }
    }
}
