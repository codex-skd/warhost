package com.skd.warhost.core.entity.compat;

import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * Mirrors NeoForge's interface on purpose; later phases only change the import in
 * {@code VehicleBase} and {@code MissileBase}.
 */
public interface IEntityWithComplexSpawn {
    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf buffer);
}
