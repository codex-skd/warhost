package com.skd.warhost.vehicle.registry;

import com.skd.warhost.vehicle.missiles.IAmmo;

public class VehicleAmmoEntry {
    public IAmmo baseAmmoType;
    public int ammoCount;

    public VehicleAmmoEntry(IAmmo ammo) {
        this.baseAmmoType = ammo;
    }
}
