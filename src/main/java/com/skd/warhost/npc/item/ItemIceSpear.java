package com.skd.warhost.npc.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;

/** 1.12 ItemIceSpear: applies slowness and mining fatigue on hit. */
public class ItemIceSpear extends ItemExtendedReachWeapon {
    public ItemIceSpear(Tier material, double attackOffset, double attackSpeed, float reach) {
        super(material, attackOffset, attackSpeed, reach, Rarity.RARE);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 150), attacker);
        return true;
    }
}
