package com.skd.warhost.structure.worldgen;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import java.util.Collection;

public final class BiomeValidator {
    public static boolean isValid(Biome biome) {
        return true;
    }

    public static boolean isValid(Biome biome, Collection<String> allowedIds) {
        if (allowedIds == null || allowedIds.isEmpty()) {
            return true;
        }
        if (biome == null) {
            return false;
        }
        return allowedIds.contains(biome.toString());
    }

    public static boolean isValid(Biome biome, Collection<String> allowedIds, RegistryAccess registryAccess) {
        if (allowedIds == null || allowedIds.isEmpty()) {
            return true;
        }
        if (biome == null || registryAccess == null) {
            return false;
        }
        try {
            ResourceLocation id = registryAccess.registryOrThrow(Registries.BIOME).getKey(biome);
            return id != null && allowedIds.contains(id.toString());
        } catch (Exception e) {
            return allowedIds.contains(biome.toString());
        }
    }

    private BiomeValidator() {
    }
}
