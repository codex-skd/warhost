package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWarehouseCraftingStation;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.awt.Color;

/** 1.12 GuiWarehouseCraftingStation. */
public class GuiWarehouseCraftingStation extends GuiContainerBase<ContainerWarehouseCraftingStation> {
    public GuiWarehouseCraftingStation(ContainerWarehouseCraftingStation menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 154;
    }

    @Override
    public void initElements() {
        if (getContainer().tileEntity.getWarehouse() == null) {
            addGuiElement(new Label(30, 61, "Missing Warehouse below").setColor(Color.RED.getRGB()).setShadow(false));
        }
    }
}
