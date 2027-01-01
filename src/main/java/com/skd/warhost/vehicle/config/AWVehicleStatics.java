package com.skd.warhost.vehicle.config;

/**
 * 1.12 AWVehicleStatics values. NeoForge config integration is intentionally not wired yet:
 * the original static defaults are kept so all vehicle balance/behaviour matches AW2.
 */
public final class AWVehicleStatics {
    public static final String KEY_VEHICLE_FORWARD = "keybind.vehicle.forward";
    public static final String KEY_VEHICLE_REVERSE = "keybind.vehicle.reverse";
    public static final String KEY_VEHICLE_LEFT = "keybind.vehicle.left";
    public static final String KEY_VEHICLE_RIGHT = "keybind.vehicle.right";
    public static final String KEY_VEHICLE_FIRE = "keybind.vehicle.fire";
    public static final String KEY_VEHICLE_ASCEND_AIM_UP = "keybind.vehicle.ascend.aim.up";
    public static final String KEY_VEHICLE_DESCEND_AIM_DOWN = "keybind.vehicle.descend.aim.down";
    public static final String KEY_VEHICLE_AMMO_PREV = "keybind.vehicle.ammo.prev";
    public static final String KEY_VEHICLE_AMMO_NEXT = "keybind.vehicle.ammo.next";
    public static final String KEY_VEHICLE_TURRET_LEFT = "keybind.vehicle.turret.left";
    public static final String KEY_VEHICLE_TURRET_RIGHT = "keybind.vehicle.turret.right";
    public static final String KEY_VEHICLE_MOUSE_AIM = "keybind.vehicle.mouse.aim";
    public static final String KEY_VEHICLE_AMMO_SELECT = "keybind.vehicle.ammo.select";

    public static final String ClientAndServerSideNote = "Affect both client and server. These configs must match for client and server, or strange and probably BAD things WILL happen.";

    public static GeneralSettings generalSettings = new GeneralSettings();
    public static ClientSettings clientSettings = new ClientSettings();
    public static VehicleStats vehicleStats = new VehicleStats();

    private AWVehicleStatics() {
    }

    public static final class GeneralSettings {
        public boolean oversizeAmmoEnabled = true;
        public boolean ownedSoldiersUseAmmo = true;
        public boolean vehiclesTearUpGrass = true;
        public boolean shotsDestroysBlocks = true;
        public boolean batteringRamBreaksBlocks = true;
        public int batteringRamBlockBreakPercentageChance = 20;
        public boolean blockFires = true;
        public boolean allowFriendlyFire = false;
        public boolean useVehicleSetupTime = true;
    }

    public static final class ClientSettings {
        public boolean adjustMissilesForAccuracy = true;
        public boolean renderVehiclesInFirstPerson = true;
        public boolean renderVehicleNameplates = true;
        public boolean renderVehicleNameplateHealth = true;
        public boolean renderOverlay = true;
        public boolean renderAdvOverlay = true;
        public boolean enableMouseAim = true;
    }

    public static final class VehicleStats {
        public int ammoBallistaBoltDamage = 18;
        public int ammoBallistaBoltIronDamage = 30;
        public int ammoBallistaBoltFlameDamage = 16;
        public int ammoBallistaBoltExplosiveDamage = 15;
        public int ammoCannonBall5kgDamage = 10;
        public int ammoCannonBall10kgDamage = 15;
        public int ammoCannonBall15kgDamage = 30;
        public int ammoCannonBall25kgDamage = 45;
        public int ammoCanisterDamage = 8;
        public int ammoHwachaRocketDamage = 6;
        public int ammoHwachaRocketFlameDamage = 5;
        public int ammoHwachaRocketExplosiveDamage = 4;
        public int vehicleBallistaHealth = 100;
        public int vehicleBallistaBoatHealth = 100;
        public int vehicleBatteringRamHealth = 100;
        public int vehicleCatapultHealth = 100;
        public int vehicleCatapultBoatHealth = 100;
        public int vehicleCannonHealth = 100;
        public int vehicleChestCartHealth = 100;
        public int vehicleChestBoatHealth = 100;
        public int vehicleHwachaHealth = 100;
        public int vehicleTrebuchetHealth = 100;
        public int vehicleGiantTrebuchetHealth = 175;
    }
}
