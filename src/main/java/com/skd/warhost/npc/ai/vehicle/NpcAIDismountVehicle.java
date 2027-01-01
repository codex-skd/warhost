package com.skd.warhost.npc.ai.vehicle;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;

public class NpcAIDismountVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
    public NpcAIDismountVehicle(T npc) {
        super(npc);
    }

    @Override
    public boolean canUse() {
        return super.canUse() && npc.isRidingVehicle() && !npc.canContinueRidingVehicle();
    }

    @Override
    public void start() {
        npc.stopRiding();
        npc.getVehicleEntity().ifPresent(v -> v.moveHelper.stopMotion());
        npc.resetVehicle();
    }
}
