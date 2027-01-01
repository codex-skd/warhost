package com.skd.warhost.vehicle.VehicleVarHelpers;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import net.minecraft.nbt.CompoundTag;

public class DummyVehicleHelper extends VehicleFiringVarsHelper {
    public DummyVehicleHelper(VehicleBase vehicle) {
        super(vehicle);
    }

    @Override
    public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        return new CompoundTag();
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
    }

    @Override
    public void onFiringUpdate() {
    }

    @Override
    public void onReloadUpdate() {
    }

    @Override
    public void onLaunchingUpdate() {
    }

    @Override
    public void onReloadingFinished() {
    }

    @Override
    public float getVar1() {
        return 0;
    }

    @Override
    public float getVar2() {
        return 0;
    }

    @Override
    public float getVar3() {
        return 0;
    }

    @Override
    public float getVar4() {
        return 0;
    }

    @Override
    public float getVar5() {
        return 0;
    }

    @Override
    public float getVar6() {
        return 0;
    }

    @Override
    public float getVar7() {
        return 0;
    }

    @Override
    public float getVar8() {
        return 0;
    }
}
