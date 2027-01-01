package com.skd.warhost.npc.entity.vehicle;

import com.skd.warhost.vehicle.entity.VehicleBase;

import java.util.Optional;

public interface IVehicleUser {
    void resetTarget();

    Optional<VehicleBase> getVehicleEntity();

    void setVehicle(VehicleBase vehicle);

    void resetVehicle();

    boolean isRidingVehicle();

    boolean canContinueRidingVehicle();

    Optional<ITarget> getVehicleTarget();
}
