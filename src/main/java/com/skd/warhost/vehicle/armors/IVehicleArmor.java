package com.skd.warhost.vehicle.armors;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public interface IVehicleArmor {
    ResourceLocation getRegistryName();

    float getGeneralDamageReduction();

    float getExplosiveDamageReduction();

    float getFireDamageReduction();

    float getArmorWeight();

    Set<Integer> getNeededResearch();
}
