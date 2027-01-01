package com.skd.warhost.vehicle.input;

import com.skd.warhost.core.input.IInputCallback;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.function.Consumer;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

@Environment(EnvType.CLIENT)
public class VehicleCallback implements IInputCallback {
    private final Consumer<VehicleBase> callback;

    public VehicleCallback(Consumer<VehicleBase> callback) {
        this.callback = callback;
    }

    @Override
    public void onKeyPressed() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Entity vehicle = mc.player.getVehicle();
        if (vehicle instanceof VehicleBase vehicleBase) {
            callback.accept(vehicleBase);
        }
    }
}
