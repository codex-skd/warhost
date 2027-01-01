package com.skd.warhost.npc.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Splash potion used by NPC priests. Friendly NPCs are excluded from the vanilla splash effects.
 */
public class NoFriendlyFirePotion extends ThrownPotion {
    public NoFriendlyFirePotion(EntityType<? extends ThrownPotion> type, Level level) {
        super(type, level);
    }

    public NoFriendlyFirePotion(Level level, LivingEntity thrower, ItemStack potionItem) {
        super(level, thrower);
        setItem(potionItem);
    }

    @Override
    protected void onHit(HitResult result) {
        ItemStack potion = getItem();
        PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
        if (level().isClientSide || contents == null || !contents.getAllEffects().iterator().hasNext()
                || potion.is(Items.LINGERING_POTION)) {
            super.onHit(result);
            return;
        }

        Iterable<MobEffectInstance> effects = contents.getAllEffects();
        Entity directHit = result instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
        Entity owner = getOwner();
        AABB affectedArea = getBoundingBox().inflate(4.0, 2.0, 4.0);
        boolean instant = false;
        for (MobEffectInstance effect : effects) {
            if (effect.getEffect().value().isInstantenous()) {
                instant = true;
                break;
            }
        }
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, affectedArea)) {
            if (!target.isAffectedByPotions() || isFriendlyToThrower(target)) continue;

            double distanceSquared = target.distanceToSqr(this);
            if (distanceSquared >= 16.0) continue;
            double intensity = target == directHit ? 1.0 : 1.0 - Math.sqrt(distanceSquared) / 4.0;
            for (MobEffectInstance effect : effects) {
                var mobEffect = effect.getEffect().value();
                if (mobEffect.isInstantenous()) {
                    mobEffect.applyInstantenousEffect(this, owner, target, effect.getAmplifier(), intensity);
                } else {
                    int duration = (int) (intensity * effect.getDuration() + 0.5);
                    if (duration > 20) {
                        int scaledDuration = effect.mapDuration(ticks -> (int) (intensity * ticks + 0.5));
                        target.addEffect(new MobEffectInstance(effect.getEffect(), scaledDuration,
                                effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon()), owner);
                    }
                }
            }
        }

        level().levelEvent(instant ? 2007 : 2002, blockPosition(), contents.getColor());
        discard();
    }

    private boolean isFriendlyToThrower(Entity target) {
        Entity owner = getOwner();
        if (target == owner) return true;
        if (owner instanceof NpcBase npcThrower) {
            if (target instanceof NpcBase npcTarget && !npcThrower.isHostileTowards(npcTarget)) return true;
            return npcThrower.isAlliedTo(target);
        }
        return owner != null && owner.isAlliedTo(target);
    }
}
