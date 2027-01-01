package com.skd.warhost.vehicle.missiles;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** 1.12 custom damage sources, now data-driven damage types under data/warhost/damage_type. */
public final class DamageType {
    public static final ResourceKey<net.minecraft.world.damagesource.DamageType> FIRE_MISSILE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("warhost", "fire_missile"));
    public static final ResourceKey<net.minecraft.world.damagesource.DamageType> EXPLOSIVE_MISSILE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("warhost", "explosive_missile"));
    public static final ResourceKey<net.minecraft.world.damagesource.DamageType> GENERIC_MISSILE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("warhost", "generic_missile"));
    public static final ResourceKey<net.minecraft.world.damagesource.DamageType> PIERCING_MISSILE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("warhost", "piercing_missile"));
    public static final ResourceKey<net.minecraft.world.damagesource.DamageType> BATTERING =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("warhost", "battering"));

    private DamageType() {
    }

    public static DamageSource causeEntityMissileDamage(Level level, @Nullable Entity attacker, boolean fire, boolean expl) {
        ResourceKey<net.minecraft.world.damagesource.DamageType> key = expl ? EXPLOSIVE_MISSILE : fire ? FIRE_MISSILE : GENERIC_MISSILE;
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), attacker);
    }

    public static DamageSource battering(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BATTERING));
    }

    public static DamageSource piercing(Entity attacker) {
        return new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PIERCING_MISSILE), attacker);
    }
}
