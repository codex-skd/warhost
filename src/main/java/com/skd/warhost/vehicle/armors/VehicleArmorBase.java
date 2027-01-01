package com.skd.warhost.vehicle.armors;

import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

public abstract class VehicleArmorBase implements IVehicleArmor {
    float general = 0.f;
    float explosive = 0.f;
    float fire = 0.f;
    float weight = 50.f;
    Set<Integer> neededResearch = new HashSet<>();
    private final ResourceLocation registryName;

    public VehicleArmorBase(String regName) {
        registryName = ResourceLocation.fromNamespaceAndPath("warhost", regName);
    }

    @Override
    public ResourceLocation getRegistryName() {
        return registryName;
    }

    @Override
    public float getGeneralDamageReduction() {
        return general;
    }

    @Override
    public float getExplosiveDamageReduction() {
        return explosive;
    }

    @Override
    public float getFireDamageReduction() {
        return fire;
    }

    @Override
    public float getArmorWeight() {
        return weight;
    }

    @Override
    public Set<Integer> getNeededResearch() {
        return this.neededResearch;
    }
}
