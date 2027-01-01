package com.skd.warhost.npc.ai.vehicle;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;
import net.minecraft.world.phys.Vec3;

public class NpcAIFireVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
    private int actionTick = 0;

    public NpcAIFireVehicle(T npc) {
        super(npc);
    }

    @Override
    public boolean canUse() {
        return super.canUse() && npc.getVehicleTarget().isPresent() && npc.canContinueRidingVehicle() && npc.isRidingVehicle()
                && isInRange() && canFire();
    }

    private boolean canFire() {
        return npc.getVehicleEntity().map(v -> npc.getVehicleTarget().map(t -> v.firingHelper.isAimedAt(t)
                && v.firingHelper.isReadyToFire()).orElse(false)).orElse(false);
    }

    private boolean isInRange() {
        return npc.getVehicleEntity().map(v -> npc.getVehicleTarget().map(t ->
                v.getEffectiveRange((float) (t.getY() - v.getY())) >= v.getMissileOffset()
                        .add(v.position()).distanceTo(new Vec3(t.getX(), t.getY(), t.getZ()))).orElse(false)).orElse(false);
    }

    @Override
    public void tick() {
        if (actionTick <= 0) {
            npc.getVehicleEntity().ifPresent(v -> v.firingHelper.handleFireUpdate());
            actionTick = 20;
        } else {
            actionTick--;
        }
    }
}
