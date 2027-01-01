package com.skd.warhost.npc.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;

/** 1.12 ItemClub: extended-reach weapon with strong knockback. */
public class ItemClub extends ItemExtendedReachWeapon {
    public ItemClub(Tier material, double attackOffset, double attackSpeed, float reach) {
        super(material, attackOffset, attackSpeed, reach);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int knockback = 1;
        double mx = target.getDeltaMovement().x;
        double mz = target.getDeltaMovement().z;
        float f1 = (float) Math.sqrt(mx * mx + mz * mz);
        if (f1 > 0.0F) {
            target.push(mx * knockback * 0.6000000238418579D / f1, 0.1D, mz * knockback * 0.6000000238418579D / f1);
        }
        return true;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.getEffects(EnchantmentEffectComponents.KNOCKBACK).isEmpty()
                && super.canApplyAtEnchantingTable(stack, enchantment);
    }
}
