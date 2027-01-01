package com.skd.warhost.npc.item;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** 1.12 ItemExtendedReachWeapon: sword with a configurable reach. */
public class ItemExtendedReachWeapon extends SwordItem implements IExtendedReachWeapon {
    private final Tier material;
    private final double attackDamage;
    private final double attackSpeed;
    private final float reach;

    public ItemExtendedReachWeapon(Tier material, double attackOffset, double attackSpeed, float reach) {
        this(material, attackOffset, attackSpeed, reach, Rarity.COMMON);
    }

    protected ItemExtendedReachWeapon(Tier material, double attackOffset, double attackSpeed, float reach, Rarity rarity) {
        super(material, createProperties(material, attackOffset, attackSpeed, rarity));
        this.material = material;
        this.attackDamage = material.getAttackDamageBonus() + attackOffset;
        this.attackSpeed = attackSpeed;
        this.reach = reach;
    }

    private static Item.Properties createProperties(Tier material, double attackOffset, double attackSpeed, Rarity rarity) {
        double damage = material.getAttackDamageBonus() + attackOffset;
        return new Item.Properties()
                .stacksTo(1)
                .durability(material.getUses())
                .rarity(rarity)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    public Tier getMaterial() {
        return material;
    }

    public double getAttackDamage() {
        return attackDamage;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    @Override
    public int getEnchantmentValue() {
        return material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack toRepair, net.minecraft.world.item.ItemStack repair) {
        return material.getRepairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public float getReach() {
        return reach;
    }
}
