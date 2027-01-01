package com.skd.warhost.vehicle.VehicleVarHelpers;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.types.VehicleTypeBatteringRam;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.missiles.DamageType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Random;

public class BatteringRamVarHelper extends VehicleFiringVarsHelper {
    float logAngle = 0.f;
    float logSpeed = 0.f;

    public BatteringRamVarHelper(VehicleBase vehicle) {
        super(vehicle);
    }

    @Override
    public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("lA", logAngle);
        tag.putFloat("lS", logSpeed);
        return tag;
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
        logAngle = tag.getFloat("lA");
        logSpeed = tag.getFloat("lS");
    }

    @Override
    public void onFiringUpdate() {
        if (logAngle >= 30) {
            vehicle.firingHelper.startLaunching();
            logSpeed = 0;
        } else {
            logAngle++;
            logSpeed = 1;
        }
    }

    @Override
    public void onReloadUpdate() {
        if (logAngle < 0) {
            logAngle++;
            logSpeed = 1;
        } else {
            logAngle = 0;
            logSpeed = 0;
        }
    }

    @Override
    public void onLaunchingUpdate() {
        if (logAngle <= -30) {
            vehicle.firingHelper.setFinishedLaunching();
            doDamageEffects();
            logSpeed = 0;
        } else {
            logAngle -= 2;
            logSpeed = -2;
        }
    }

    public void doDamageEffects() {
        if (vehicle.level().isClientSide()) {
            return;
        }
        BlockPos[] effectedPositions = VehicleTypeBatteringRam.getEffectedPositions(vehicle);
        for (BlockPos pos : effectedPositions) {
            if (pos == null) {
                continue;
            }
            AABB bb = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            List<Entity> hitEntities = vehicle.level().getEntities(vehicle, bb);
            boolean firstGateBlock = true;
            for (Entity ent : hitEntities) {
                ent.hurt(DamageType.battering(vehicle.level()), 5 + vehicle.vehicleMaterialLevel);
                if (ent instanceof EntityGate gate) {
                    String gateTypeName = gate.getGateType().getVariant().toString().toLowerCase();
                    if (gateTypeName.contains("wood") && firstGateBlock) {
                        ent.playSound(AWVehicleSounds.BATTERING_RAM_HIT_WOOD.get(), 3, 1);
                        firstGateBlock = false;
                    } else if (gateTypeName.contains("iron") && firstGateBlock) {
                        ent.playSound(AWVehicleSounds.BATTERING_RAM_HIT_IRON.get(), 3, 1);
                        firstGateBlock = false;
                    }
                }
            }
            if (AWVehicleStatics.generalSettings.batteringRamBreaksBlocks) {
                Random rand = new Random();
                if (rand.nextDouble() < (AWVehicleStatics.generalSettings.batteringRamBlockBreakPercentageChance / 100)) {
                    BlockTools.breakBlockAndDrop(vehicle.level(), pos);
                }
            }
        }
    }

    @Override
    public void onReloadingFinished() {
        logAngle = 0;
        logSpeed = 0;
    }

    @Override
    public float getVar1() {
        return logAngle;
    }

    @Override
    public float getVar2() {
        return logSpeed;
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
