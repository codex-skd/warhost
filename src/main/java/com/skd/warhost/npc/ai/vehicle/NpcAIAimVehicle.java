package com.skd.warhost.npc.ai.vehicle;

import com.skd.warhost.core.util.Trig;
import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.vehicle.ITarget;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;
import com.skd.warhost.vehicle.entity.VehicleBase;

public class NpcAIAimVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
    public NpcAIAimVehicle(T npc) {
        super(npc);
    }

    @Override
    public boolean canUse() {
        return super.canUse() && npc.getVehicleTarget().isPresent() && npc.canContinueRidingVehicle() && npc.isRidingVehicle()
                && npc.getVehicleTarget().map(t -> !npc.getVehicleEntity().map(v -> v.firingHelper.isAimedAt(t)).orElse(false)).orElse(false);
    }

    @Override
    public void tick() {
        npc.getVehicleEntity().ifPresent(vehicle -> npc.getVehicleTarget().ifPresent(target -> {
            if (turnVehicleIfYawDifferenceGreat(vehicle, target)) {
                return;
            }
            vehicle.moveHelper.setStrafeInput((byte) 0);
            vehicle.moveHelper.setForwardInput((byte) 0);
            vehicle.firingHelper.handleSoldierTargetInput(target.getX(), target.getY(), target.getZ());
        }));
    }

    private boolean turnVehicleIfYawDifferenceGreat(VehicleBase vehicle, ITarget target) {
        float yawDiff = Trig.getAngleDiffSigned(vehicle.getYRot(), vehicle.firingHelper.getAimYaw(target));
        if (!vehicle.vehicleType.canAdjustYaw() && Math.abs(yawDiff) < 2) {
            vehicle.setYRot(vehicle.getYRot() + yawDiff);
            vehicle.moveHelper.stopMotion();
        } else if (vehicle.vehicleType.getBaseTurretRotationAmount() < 180 || Math.abs(yawDiff) > 120) {
            if (!Trig.isAngleBetween(vehicle.getYRot() + yawDiff, vehicle.localTurretRotationHome - getMaxRotDifference(vehicle),
                    vehicle.localTurretRotationHome + getMaxRotDifference(vehicle))) {
                if (yawDiff < 0) {
                    vehicle.moveHelper.setStrafeInput((byte) 1);
                } else {
                    vehicle.moveHelper.setStrafeInput((byte) -1);
                }
                vehicle.moveHelper.setForwardInput((byte) 0);
                vehicle.firingHelper.handleSoldierTargetInput(target.getX(), target.getY(), target.getZ());
                return true;
            }
        }
        return false;
    }

    private float getMaxRotDifference(VehicleBase vehicle) {
        return Math.min(vehicle.currentTurretRotationMax + 1.5f, 180f);
    }

    @Override
    public void stop() {
        npc.getVehicleEntity().ifPresent(v -> v.moveHelper.setStrafeInput((byte) 0));
    }
}
