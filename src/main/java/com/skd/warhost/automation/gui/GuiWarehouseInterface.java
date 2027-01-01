package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWarehouseInterface;
import com.skd.warhost.automation.tile.warehouse2.WarehouseInterfaceFilter;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** 1.12 GuiWarehouseInterface. */
public class GuiWarehouseInterface extends GuiContainerBase<ContainerWarehouseInterface> {
    private CompositeScrolled area;

    public GuiWarehouseInterface(ContainerWarehouseInterface menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, imageWidth, 88);
        addGuiElement(area);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        int totalHeight = 8;
        for (WarehouseInterfaceFilter filter : getContainer().filters) {
            area.addGuiElement(new FilterItemSlot(8, totalHeight, filter, this));
            NumberInput input = new FilterQuantityInput(8 + 30, totalHeight + 3, filter);
            input.setIntegerValue();
            area.addGuiElement(input);
            area.addGuiElement(new FilterRemoveButton(imageWidth - 16 - 12, totalHeight + 3, filter));
            totalHeight += 18;
        }
        if (getContainer().filters.size() < 9) {
            area.addGuiElement(new Button(8, totalHeight, 95, 12, "guistrings.automation.new_filter") {
                @Override
                protected void onPressed() {
                    WarehouseInterfaceFilter filter = new WarehouseInterfaceFilter();
                    filter.setFilterQuantity(64);
                    getContainer().filters.add(filter);
                    getContainer().sendFiltersToServer();
                    refreshGui();
                }
            });
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);
    }

    private class FilterRemoveButton extends Button {
        private final WarehouseInterfaceFilter filter;

        private FilterRemoveButton(int topLeftX, int topLeftY, WarehouseInterfaceFilter filter) {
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

    private class FilterQuantityInput extends NumberInput {
        private final WarehouseInterfaceFilter filter;

        private FilterQuantityInput(int topLeftX, int topLeftY, WarehouseInterfaceFilter filter) {
            super(topLeftX, topLeftY, 40, filter.getFilterQuantity(), GuiWarehouseInterface.this);
            this.filter = filter;
        }

        @Override
        public void onValueUpdated(float value) {
            filter.setFilterQuantity((int) value);
            getContainer().sendFiltersToServer();
            refreshGui();
        }
    }

    private class FilterItemSlot extends ItemSlot {
        private final WarehouseInterfaceFilter filter;

        private FilterItemSlot(int topLeftX, int topLeftY, WarehouseInterfaceFilter filter, ITooltipRenderer render) {
            super(topLeftX, topLeftY, filter.getFilterItem(), render);
            this.filter = filter;
            setRenderItemQuantity(false);
        }

        @Override
        public void onSlotClicked(ItemStack stack, boolean rightClicked) {
            ItemStack in = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
            setItem(in);
            if (!in.isEmpty()) {
                in.setCount(1);
            }
            filter.setFilterQuantity(0);
            filter.setFilterItem(in.isEmpty() ? ItemStack.EMPTY : in.copy());
            getContainer().sendFiltersToServer();
        }
    }
}
