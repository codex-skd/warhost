package com.skd.warhost.npc.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class RangeAttackHelper {
    private RangeAttackHelper() {
    }

    public static void doRangedAttack(LivingEntity attacker, LivingEntity target, float force, float inaccuracy) {
        double targetDist = attacker.distanceTo(target);
        float speedFactor = (float) ((0.00013 * targetDist * targetDist) + (0.02 * targetDist) + 1.25);

        Level level = attacker.level();
        ItemStack weapon = attacker.getMainHandItem();
        Arrow arrow;
        if (weapon.isEmpty()) {
            arrow = new Arrow(net.minecraft.world.entity.EntityType.ARROW, level);
            arrow.setOwner(attacker);
        } else {
            // 1.21 applies Power/Punch/Flame through the weapon item attached to the arrow.
            arrow = new Arrow(level, attacker, weapon, null);
        }
        double d0 = target.getX() - attacker.getX();
        double d1 = target.getY() + target.getEyeHeight() / 3.0F - arrow.getY();
        double d2 = target.getZ() - attacker.getZ();
        double d3 = Mth.sqrt((float) (d0 * d0 + d2 * d2));
        arrow.shoot(d0, d1 + d3 * 0.20000000298023224D, d2, speedFactor, inaccuracy);
        arrow.setBaseDamage(force * 2.0D + attacker.getRandom().nextGaussian() * 0.25D);

        attacker.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (attacker.getRandom().nextFloat() * 0.4F + 0.8F));
        level.addFreshEntity(arrow);
    }
}
