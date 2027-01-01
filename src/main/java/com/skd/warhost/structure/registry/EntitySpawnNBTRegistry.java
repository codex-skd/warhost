package com.skd.warhost.structure.registry;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.npc.Villager;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** 1.12 EntitySpawnNBTRegistry: subset of entity NBT copied when capturing a spawner entity. */
public final class EntitySpawnNBTRegistry {
    private static final Map<Class<?>, Set<String>> ENTITY_NBT = new HashMap<>();

    static {
        ENTITY_NBT.put(Villager.class, Set.of("Offers", "VillagerData", "Profession"));
        ENTITY_NBT.put(Horse.class, Set.of("Variant"));
        ENTITY_NBT.put(LivingEntity.class, Set.of("HandItems", "HandDropChances", "ArmorItems", "ArmorDropChances", "CustomName"));
        ENTITY_NBT.put(Entity.class, Set.of("CustomName"));
    }

    public static CompoundTag getEntitySpawnNBT(Entity entity) {
        CompoundTag ret = new CompoundTag();
        CompoundTag fullEntityNbt = new CompoundTag();
        entity.saveWithoutId(fullEntityNbt);
        for (Map.Entry<Class<?>, Set<String>> entry : ENTITY_NBT.entrySet()) {
            if (entry.getKey().isInstance(entity)) {
                for (String tag : entry.getValue()) {
                    if (fullEntityNbt.contains(tag)) {
                        ret.put(tag, fullEntityNbt.get(tag));
                    }
                }
            }
        }
        return ret;
    }

    private EntitySpawnNBTRegistry() {
    }
}
