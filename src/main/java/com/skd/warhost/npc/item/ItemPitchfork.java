package com.skd.warhost.npc.item;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** 1.12 ItemPitchfork: iron-tier weapon with a slower attack speed. */
public class ItemPitchfork extends ItemBaseNPC {
    private final Tier material;
    private final float attackSpeed;

    public ItemPitchfork(Tier material, float attackSpeed) {
        super(new Item.Properties()
                .stacksTo(1)
                .durability(material.getUses())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                material.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build()));
        this.material = material;
        this.attackSpeed = attackSpeed;
    }

    @Override
    public int getEnchantmentValue() {
        return material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return material.getRepairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    public float getAttackSpeed() {
        return attackSpeed;
    }
}
