package com.skd.warhost.vehicle.input;

import com.skd.warhost.core.input.IInputCallback;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.Consumer;

@OnlyIn(Dist.CLIENT)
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
