package com.skd.warhost.vehicle.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.vehicle.container.ContainerVehicleInventory;
import com.skd.warhost.vehicle.network.PacketPackCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiVehicleInventory extends GuiContainerBase<ContainerVehicleInventory> {
    public GuiVehicleInventory(ContainerVehicleInventory menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 171 + 16 + 8;
        this.imageHeight = menu.playerY + 4 * 18 + 8 + 4;
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    public void initElements() {
        if (getContainer().vehicle.inventory.storageInventory.getSlots() > 0) {
            addGuiElement(new Label(8, getContainer().storageY - 10, "Storage"));
        }
        addGuiElement(new Label(8, getContainer().extrasY - 10, "Ammo"));
        addGuiElement(new Label(8 + 3 * 18 + 4, getContainer().extrasY - 10, "Upg."));
        addGuiElement(new Label(8 + 6 * 18 + 8, getContainer().extrasY - 10, "Armor"));
        addGuiElement(new Label(8, getContainer().playerY - 10, "Player Inventory"));
        addGuiElement(new Button(8, 4, 45, 16, "Stats") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiVehicleStats(GuiVehicleInventory.this, getContainer().vehicle));
            }
        });
        addGuiElement(new Button(8 + 45 + 4, 4, 45, 16, "Pack") {
            @Override
            protected void onPressed() {
                com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketPackCommand(getContainer().vehicle));
                closeGui();
            }
        });
    }
}
