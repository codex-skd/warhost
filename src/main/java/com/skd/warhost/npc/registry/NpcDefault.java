package com.skd.warhost.npc.registry;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public abstract class NpcDefault {
    protected Map<String, Double> attributes;
    protected int experienceDrop;
    protected boolean canSwim;
    protected boolean canBreakDoors;
    protected Map<Integer, Item> equipment;

    protected NpcDefault(Map<String, Double> attributes, int experienceDrop, boolean canSwim, boolean canBreakDoors,
                         Map<Integer, Item> equipment) {
        this.attributes = attributes;
        this.experienceDrop = experienceDrop;
        this.canSwim = canSwim;
        this.canBreakDoors = canBreakDoors;
        this.equipment = equipment;
    }

    public abstract NpcDefault setExperienceDrop(int experienceDrop);

    public abstract NpcDefault setCanSwim(boolean canSwim);

    public abstract NpcDefault setCanBreakDoors(boolean canBreakDoors);

    public abstract NpcDefault setAttributes(Map<String, Double> additionalAttributes);

    public abstract NpcDefault setEquipment(Map<Integer, Item> additionalEquipment);

    public int getExperienceDrop() {
        return experienceDrop;
    }

    public double getBaseHealth() {
        return attributes.getOrDefault("generic.maxHealth", 0D);
    }

    public double getBaseAttack() {
        return attributes.getOrDefault("generic.attackDamage", 0D);
    }

    public void applyAttributes(NpcBase npc) {
        attributes.forEach((name, value) -> applyAttribute(npc, name, value));
    }

    private void applyAttribute(NpcBase npc, String attributeName, double baseValue) {
        Holder<Attribute> attribute = resolveAttribute(attributeName);
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = npc.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(baseValue);
            if (attribute.value() == Attributes.MAX_HEALTH.value()) {
                npc.setHealth((float) baseValue);
            }
        }
    }

    public static Holder<Attribute> resolveAttribute(String name) {
        switch (name) {
            case "generic.maxHealth":
                return Attributes.MAX_HEALTH;
            case "generic.movementSpeed":
                return Attributes.MOVEMENT_SPEED;
            case "generic.followRange":
                return Attributes.FOLLOW_RANGE;
            case "generic.attackDamage":
                return Attributes.ATTACK_DAMAGE;
            case "generic.attackSpeed":
                return Attributes.ATTACK_SPEED;
            case "generic.armor":
                return Attributes.ARMOR;
            case "generic.knockbackResistance":
                return Attributes.KNOCKBACK_RESISTANCE;
            default:
                ResourceLocation key = ResourceLocation.tryParse(name.contains(":") ? name : "minecraft:" + name);
                return key == null ? null : BuiltInRegistries.ATTRIBUTE.getHolder(key).orElse(null);
        }
    }

    public void applyPathSettings(GroundPathNavigation navigator) {
        navigator.setCanOpenDoors(canBreakDoors);
        navigator.setCanFloat(canSwim);
    }

    public void applyEquipment(NpcBase npc) {
        equipment.forEach((slot, item) -> npc.setItemStackToSlot(slot, new ItemStack(item)));
    }
}
