package com.skd.warhost.npc.ai.vehicle;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;
import com.skd.warhost.vehicle.entity.VehicleBase;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class NpcAIFindVehicle<T extends NpcBase & IVehicleUser> extends NpcAI<T> {
    private static final double SEARCH_DISTANCE = 30D;
    private static final Predicate<VehicleBase> SELECTOR = v -> v != null && v.isDrivable() && v.getPassengers().isEmpty();

    public NpcAIFindVehicle(T npc) {
        super(npc);
    }

    @Override
    public boolean canUse() {
        return super.canUse() && npc.getVehicleEntity().isEmpty() && npc.canContinueRidingVehicle()
                && (!npc.isPassenger() || npc.getVehicle() instanceof VehicleBase);
    }

    @Override
    public void tick() {
        if (npc.isPassenger()) {
            if (npc.getVehicle() instanceof VehicleBase vehicleBase) {
                npc.setVehicle(vehicleBase);
            }
            return;
        }
        List<VehicleBase> vehicles = npc.level().getEntitiesOfClass(VehicleBase.class,
                npc.getBoundingBox().inflate(SEARCH_DISTANCE), SELECTOR);
        vehicles.stream()
                .filter(v -> v.getPassengers().isEmpty() && v.vehicleType.canSoldiersPilot())
                .min(Comparator.comparingDouble(v -> v.distanceToSqr(npc)))
                .ifPresent(npc::setVehicle);
    }
}
