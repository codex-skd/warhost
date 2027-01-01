package com.skd.warhost.vehicle.helpers;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;

public abstract class VehicleFiringVarsHelper implements INBTSerializable<CompoundTag> {
    protected VehicleBase vehicle;

    public VehicleFiringVarsHelper(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public abstract void onFiringUpdate();

    public abstract void onReloadUpdate();

    public abstract void onLaunchingUpdate();

    public abstract void onReloadingFinished();

    public void onTick() {
    }

    public boolean interact(Player player) {
        if (player.level().isClientSide()) {
            return true;
        }
        if (!player.isShiftKeyDown() && !vehicle.isVehicle()) {
            player.startRiding(vehicle);
            return true;
        } else if (player.isShiftKeyDown()) {
            com.skd.warhost.vehicle.init.AWVehicleMenus.openVehicleInventory(player, vehicle);
        } else if (vehicle.isVehicle() && vehicle.getFirstPassenger() instanceof NpcBase npc) {
            npc.stopRiding();
        }
        return true;
    }

    public abstract float getVar1();

    public abstract float getVar2();

    public abstract float getVar3();

    public abstract float getVar4();

    public abstract float getVar5();

    public abstract float getVar6();

    public abstract float getVar7();

    public abstract float getVar8();
}
