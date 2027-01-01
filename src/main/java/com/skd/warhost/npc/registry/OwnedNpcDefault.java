package com.skd.warhost.npc.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class OwnedNpcDefault extends NpcDefault {
    private final Set<String> targetList;

    public OwnedNpcDefault(Set<String> targetList, Map<String, Double> attributes, int experienceDrop, boolean canSwim,
                           boolean canBreakDoors, Map<Integer, Item> equipment) {
        super(attributes, experienceDrop, canSwim, canBreakDoors, equipment);
        this.targetList = targetList;
    }

    public OwnedNpcDefault overrideTargets(Set<String> newTargetList) {
        return new OwnedNpcDefault(newTargetList, attributes, experienceDrop, canSwim, canBreakDoors, equipment);
    }

    public boolean isTarget(Entity entity) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null && targetList.contains(key.toString());
    }

    @Override
    public OwnedNpcDefault setExperienceDrop(int experienceDrop) {
        return new OwnedNpcDefault(targetList, attributes, experienceDrop, canSwim, canBreakDoors, equipment);
    }

    @Override
    public OwnedNpcDefault setCanSwim(boolean canSwim) {
        return new OwnedNpcDefault(targetList, attributes, experienceDrop, canSwim, canBreakDoors, equipment);
    }

    @Override
    public OwnedNpcDefault setCanBreakDoors(boolean canBreakDoors) {
        return new OwnedNpcDefault(targetList, attributes, experienceDrop, canSwim, canBreakDoors, equipment);
    }

    @Override
    public OwnedNpcDefault setAttributes(Map<String, Double> additionalAttributes) {
        Map<String, Double> newAttributes = new HashMap<>(attributes);
        newAttributes.putAll(additionalAttributes);
        return new OwnedNpcDefault(targetList, newAttributes, experienceDrop, canSwim, canBreakDoors, equipment);
    }

    @Override
    public OwnedNpcDefault setEquipment(Map<Integer, Item> additionalEquipment) {
        Map<Integer, Item> newEquipment = new HashMap<>(equipment);
        newEquipment.putAll(additionalEquipment);
        return new OwnedNpcDefault(targetList, attributes, experienceDrop, canSwim, canBreakDoors, newEquipment);
    }
}
