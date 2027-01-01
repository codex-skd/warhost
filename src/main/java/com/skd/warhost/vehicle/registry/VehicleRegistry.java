package com.skd.warhost.vehicle.registry;

import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.types.*;
import com.skd.warhost.vehicle.missiles.IAmmo;

import java.util.Iterator;

public final class VehicleRegistry {
    public static final IVehicleType CATAPULT_STAND_FIXED = new VehicleTypeCatapultStandFixed(0);
    public static final IVehicleType CATAPULT_STAND_TURRET = new VehicleTypeCatapultStandTurret(1);
    public static final IVehicleType CATAPULT_MOBILE_FIXED = new VehicleTypeCatapultMobileFixed(2);
    public static final IVehicleType CATAPULT_MOBILE_TURRET = new VehicleTypeCatapultMobileTurret(3);

    public static final IVehicleType BALLISTA_STAND_FIXED = new VehicleTypeBallistaStand(4);
    public static final IVehicleType BALLISTA_STAND_TURRET = new VehicleTypeBallistaStandTurret(5);
    public static final IVehicleType BALLISTA_MOBILE_FIXED = new VehicleTypeBallistaMobile(6);
    public static final IVehicleType BALLISTA_MOBILE_TURRET = new VehicleTypeBallistaMobileTurret(7);

    public static final IVehicleType BATTERING_RAM = new VehicleTypeBatteringRam(8);

    public static final IVehicleType CANNON_STAND_FIXED = new VehicleTypeCannonStandFixed(9);
    public static final IVehicleType CANNON_STAND_TURRET = new VehicleTypeCannonStandTurret(10);
    public static final IVehicleType CANNON_MOBILE_FIXED = new VehicleTypeCannonMobileFixed(11);

    public static final IVehicleType HWACHA = new VehicleTypeHwacha(12);

    public static final IVehicleType TREBUCHET_STAND_FIXED = new VehicleTypeTrebuchetStandFixed(13);
    public static final IVehicleType TREBUCHET_STAND_TURRET = new VehicleTypeTrebuchetStandTurret(14);
    public static final IVehicleType TREBUCHET_MOBILE_FIXED = new VehicleTypeTrebuchetMobileFixed(15);
    public static final IVehicleType TREBUCHET_LARGE = new VehicleTypeTrebuchetLarge(16);

    public static final IVehicleType CHEST_CART = new VehicleTypeChestCart(17);

    public static final IVehicleType BOAT_BALLISTA = new VehicleTypeBoatBallista(18);
    public static final IVehicleType BOAT_CATAPULT = new VehicleTypeBoatCatapult(19);
    public static final IVehicleType BOAT_TRANSPORT = new VehicleTypeBoatTransport(20);

    private VehicleRegistry() {
    }

    public static void registerVehicles() {
        for (IVehicleType vehicle : VehicleType.vehicleTypes) {
            if (vehicle != null) {
                vehicle.setEnabled(vehicle.isEnabled());
                if (!vehicle.isEnabled()) {
                    VehicleType.vehicleTypes[vehicle.getGlobalVehicleType()] = null;
                    continue;
                }
                vehicle.setEnabledForLoot(true);
                vehicle.setBaseAccuracy(vehicle.getBaseAccuracy());
                vehicle.setBaseForwardSpeed(vehicle.getBaseForwardSpeed());
                vehicle.setBaseHealth(vehicle.getBaseHealth());
                vehicle.setBaseMissileVelocity(vehicle.getBaseMissileVelocityMax());
                vehicle.setBasePitchMax(vehicle.getBasePitchMax());
                vehicle.setBasePitchMin(vehicle.getBasePitchMin());
                vehicle.setBaseStrafeSpeed(vehicle.getBaseStrafeSpeed());
                vehicle.setBaseTurretRotationAmount(vehicle.getBaseTurretRotationAmount());

                Iterator<IAmmo> it = vehicle.getValidAmmoTypes().iterator();
                while (it.hasNext()) {
                    IAmmo t = it.next();
                    if (!t.isEnabled()) {
                        it.remove();
                    }
                }
            }
        }
        VehicleType.clearDisplayCache();
    }
}
