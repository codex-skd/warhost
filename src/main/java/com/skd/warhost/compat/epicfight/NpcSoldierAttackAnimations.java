package com.skd.warhost.compat.epicfight;

import java.util.List;

import com.mojang.logging.LogUtils;
import com.skd.warhost.npc.ai.NpcAttackAnimationHook;
import com.skd.warhost.npc.entity.NpcBase;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.ex_cap.data.Moveset;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

/**
 * Plays an Epic Fight melee attack animation for Warhost melee NPCs.
 * Applied to every NPC that runs {@code NpcAIAttackMeleeLongRange}; each of them
 * is registered with an Epic Fight patch.
 * The animation's hit phase calls {@code Mob.doHurtTarget}, so the direct hit is skipped.
 */
public class NpcSoldierAttackAnimations implements NpcAttackAnimationHook.Handler {
    private static final org.slf4j.Logger LOG = LogUtils.getLogger();
    private static boolean warned;

    @Override
    public boolean tryPlayMeleeAttack(NpcBase npc, LivingEntity target) {
        if (npc.level().isClientSide()) {
            return false;
        }
        try {
            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(npc, LivingEntityPatch.class);
            if (patch == null) {
                return false;
            }
            if (patch.getEntityState().inaction()) {
                // Already busy with an action; do not stack a direct hit on top of it.
                return true;
            }
            AnimationAccessor<? extends AttackAnimation> animation = pickAnimation(patch);
            patch.rotateTo(target, 45.0F, true);
            patch.playAnimationSynchronized(animation, 0.0F);
            return true;
        } catch (RuntimeException e) {
            warnOnce(e);
            return false;
        }
    }

    @Override
    public void onRangedShot(NpcBase npc) {
        if (npc.level().isClientSide()) {
            return;
        }
        try {
            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(npc, LivingEntityPatch.class);
            if (patch != null) {
                patch.playShootingAnimation();
            }
        } catch (RuntimeException e) {
            warnOnce(e);
        }
    }

    private static AnimationAccessor<? extends AttackAnimation> pickAnimation(LivingEntityPatch<?> patch) {
        CapabilityItem item = patch.getHoldingItemCapability(InteractionHand.MAIN_HAND);
        List<AnimationAccessor<? extends AttackAnimation>> motions = null;
        if (item instanceof WeaponCapability weapon) {
            Moveset set = weapon.getCurrentSet(patch);
            if (set != null) {
                motions = set.getComboAttackAnimations();
            }
        } else if (item != null) {
            motions = CapabilityItem.getBasicAutoAttackMotions();
        }
        if (motions != null && !motions.isEmpty()) {
            return motions.get(0);
        }
        return Animations.BIPED_MOB_ONEHAND1;
    }

    private static void warnOnce(RuntimeException e) {
        if (!warned) {
            warned = true;
            LOG.warn("Epic Fight attack animation failed for Warhost NPC; falling back to direct hit", e);
        }
    }
}
