package com.skd.warhost.vehicle.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.vehicle.container.ContainerVehicle;
import com.skd.warhost.vehicle.gui.elements.ButtonAmmo;
import com.skd.warhost.vehicle.missiles.IAmmo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class GuiVehicleAmmoSelection extends GuiContainerBase<ContainerVehicle> {
    private CompositeScrolled area;

    public GuiVehicleAmmoSelection(ContainerVehicle menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 10, 40, imageWidth - 20, imageHeight - 40 - 10);
        addGuiElement(area);
        addGuiElement(new Button(getXSize() - 35 - 5, 5, 35, 12, "Done") {
            @Override
            protected void onPressed() {
                closeGui();
            }
        });
    }

    @Override
    public void setupElements() {
        if (getContainer().vehicle == null) {
            return;
        }
        List<IAmmo> ammos = getContainer().vehicle.vehicleType.getValidAmmoTypes().stream()
                .filter(a -> getContainer().vehicle.ammoHelper.getCountOf(a) > 0).toList();
        area.clearElements();
        int currentY = 10;
        for (IAmmo ammo : ammos) {
            ButtonAmmo button = new ButtonAmmo(5, currentY, getXSize() - 20 - 20 - 5, 22, ammo, getContainer().vehicle) {
                @Override
                protected void onPressed() {
                    super.onPressed();
                    closeGui();
                }
            };
            area.addGuiElement(button);
            currentY += 25;
        }
        area.setAreaSize(currentY);
    }

    public int getXSize() {
        return imageWidth;
    }

    public int getYSize() {
        return imageHeight;
    }
}
