package com.skd.warhost.vehicle.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.container.ContainerVehicle;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class GuiVehicleStats extends GuiContainerBase<ContainerVehicle> {
    private final VehicleBase vehicle;
    private final GuiVehicleInventory parent;

    public GuiVehicleStats(GuiVehicleInventory parent, VehicleBase vehicle) {
        super(new ContainerVehicle(AWVehicleMenus.VEHICLE_AMMO_SELECTION.get(), 0,
                        Minecraft.getInstance().player, vehicle),
                Minecraft.getInstance().player.getInventory(), Component.translatable("gui.warhost.vehicle.stats"));
        this.vehicle = vehicle;
        this.parent = parent;
        this.imageWidth = 256;
        this.imageHeight = 240;
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(10, 4, "Vehicle Type: " + vehicle.vehicleType.getLocalizedName()));
        addGuiElement(new Label(10, 14, "Material Level: " + vehicle.vehicleMaterialLevel));
        addGuiElement(new Label(10, 24, "Health: " + vehicle.getHealth() + "/" + vehicle.baseHealth));
        addGuiElement(new Label(10, 34, "Weight: " + vehicle.currentWeight + "/" + vehicle.baseWeight));
        addGuiElement(new Label(10, 44, "Speed: " + (Trig.getVelocity(vehicle.getDeltaMovement().x, vehicle.getDeltaMovement().y,
                vehicle.getDeltaMovement().z) * 20) + "/" + (vehicle.currentForwardSpeedMax * 20)));
        addGuiElement(new Label(10, 54, "Missile Velocity: " + vehicle.localLaunchPower + "/" + vehicle.currentLaunchSpeedPowerMax));
        addGuiElement(new Label(10, 64, "Resists: F: " + vehicle.currentFireResist + " E: " + vehicle.currentExplosionResist
                + " G: " + vehicle.currentGenericResist));
        addGuiElement(new Label(10, 74, "Mountable: " + vehicle.isMountable()));
        addGuiElement(new Label(10, 84, "Drivable: " + vehicle.isDrivable()));
        addGuiElement(new Label(10, 94, "Combat Vehicle: " + vehicle.isAimable()));
        addGuiElement(new Label(10, 104, "Rider Sits: " + vehicle.shouldRiderSit()));
        addGuiElement(new Label(10, 114, "Rider On Turret: " + vehicle.vehicleType.moveRiderWithTurret()));
        addGuiElement(new Label(10, 124, "Adjustable Yaw: " + vehicle.canAimRotate()));
        addGuiElement(new Label(10, 134, "Adjustable Pitch: " + vehicle.canAimPitch()));
        addGuiElement(new Label(10, 144, "Adjustable Power: " + vehicle.canAimPower()));
        addGuiElement(new Label(10, 154, "Pitch Min: " + vehicle.currentTurretPitchMin));
        addGuiElement(new Label(10, 164, "Pitch Max: " + vehicle.currentTurretPitchMax));
        addGuiElement(new Label(10, 174, "Yaw Min: " + (vehicle.localTurretRotationHome - vehicle.currentTurretRotationMax)));
        addGuiElement(new Label(10, 184, "Yaw Max: " + (vehicle.localTurretRotationHome + vehicle.currentTurretRotationMax)));
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}
