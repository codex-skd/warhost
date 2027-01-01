package com.skd.warhost.npc.ai.vehicle;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;

public class NpcAIMountVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
    private static final double MOUNT_REACH = 1.0D;

    public NpcAIMountVehicle(T npc) {
        super(npc);
        flagMove();
    }

    @Override
    public boolean canUse() {
        return super.canUse() && !npc.isPassenger() && npc.canContinueRidingVehicle()
                && !npc.getVehicleEntity().map(vehicle -> vehicle.isVehicle()).orElse(false);
    }

    @Override
    public void tick() {
        npc.getVehicleEntity().ifPresent(vehicle -> {
            double distance = npc.distanceToSqr(vehicle);

            if (npc.getBoundingBox().inflate(MOUNT_REACH).intersects(vehicle.getBoundingBox())) {
                npc.startRiding(vehicle);
            } else {
                moveToPosition(vehicle.blockPosition(), distance);
                npc.addAITask(TASK_MOVE);
            }
        });
    }

    @Override
    public void stop() {
        super.stop();
        npc.resetVehicle();
        npc.removeAITask(TASK_MOVE);
    }
}
