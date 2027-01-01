package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWarehouseStockViewer;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockViewer.WarehouseStockFilter;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** 1.12 GuiWarehouseStockViewer. */
public class GuiWarehouseStockViewer extends GuiContainerBase<ContainerWarehouseStockViewer> {
    private CompositeScrolled area;

    public GuiWarehouseStockViewer(ContainerWarehouseStockViewer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = 172;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 0, 178, 80);
        addGuiElement(area);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        getContainer().filters.clear();
        getContainer().filters.addAll(getContainer().tileEntity.getFilters());
        int totalHeight = 8;
        for (WarehouseStockFilter filter : getContainer().filters) {
            area.addGuiElement(new FilterItemSlot(8, totalHeight, filter, this));
            area.addGuiElement(new FilterRemoveButton(imageWidth - 16 - 12, totalHeight + 3, filter));
            String qty = String.valueOf(filter.getQuantity());
            area.addGuiElement(new Label(imageWidth - 16 - 12 - 2 - Minecraft.getInstance().font.width(qty), totalHeight + 4, qty));
            String name = filter.getFilterItem().isEmpty() ? "Empty Filter" : filter.getFilterItem().getHoverName().getString();
            area.addGuiElement(new Label(8 + 20, totalHeight + 4, name));
            totalHeight += 16;
        }
        if (getContainer().filters.size() < 4) {
            area.addGuiElement(new Button(8, totalHeight + 4, 178 - 16 - 8, 12, "guistrings.automation.new_filter") {
                @Override
                protected void onPressed() {
                    getContainer().filters.add(new WarehouseStockFilter(ItemStack.EMPTY, 0));
                    getContainer().sendFiltersToServer();
                    refreshGui();
                }
            });
            totalHeight += 16;
        }
        area.setAreaSize(totalHeight);
    }

    private class FilterRemoveButton extends Button {
        private final WarehouseStockFilter filter;

        private FilterRemoveButton(int topLeftX, int topLeftY, WarehouseStockFilter filter) {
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
        private final WarehouseStockFilter filter;

        private FilterItemSlot(int topLeftX, int topLeftY, WarehouseStockFilter filter, ITooltipRenderer render) {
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
            filter.setItem(in.isEmpty() ? ItemStack.EMPTY : in.copy());
            getContainer().sendFiltersToServer();
        }
    }
}
