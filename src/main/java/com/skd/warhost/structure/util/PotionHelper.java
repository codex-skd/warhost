package com.skd.warhost.structure.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Optional;

/** 1.12 potion effect NBT (RegistryName/Amplifier/Duration/Ambient/ShowParticles) reader/writer. */
public final class PotionHelper {
    private static final String SHOW_PARTICLES_TAG = "ShowParticles";

    private PotionHelper() {
    }

    public static CompoundTag writeCustomPotionEffectToNBT(MobEffectInstance effect) {
        CompoundTag nbt = new CompoundTag();
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
        nbt.putString("RegistryName", id == null ? "" : id.toString());
        nbt.putByte("Amplifier", (byte) effect.getAmplifier());
        nbt.putInt("Duration", effect.getDuration());
        nbt.putBoolean("Ambient", effect.isAmbient());
        nbt.putBoolean(SHOW_PARTICLES_TAG, effect.isVisible());
        return nbt;
    }

    public static Optional<MobEffectInstance> readCustomPotionEffectFromNBT(CompoundTag nbt) {
        ResourceLocation id = ResourceLocation.tryParse(nbt.getString("RegistryName"));
        if (id == null) {
            return Optional.empty();
        }
        Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.getHolder(id);
        if (effect.isEmpty()) {
            return Optional.empty();
        }
        int amplifier = nbt.getByte("Amplifier");
        int duration = nbt.getInt("Duration");
        boolean ambient = nbt.getBoolean("Ambient");
        boolean showParticles = !nbt.contains(SHOW_PARTICLES_TAG) || nbt.getBoolean(SHOW_PARTICLES_TAG);
        return Optional.of(new MobEffectInstance(effect.get(), duration, Math.max(amplifier, 0), ambient, showParticles));
    }
}
