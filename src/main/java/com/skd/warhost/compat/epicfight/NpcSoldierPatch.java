package com.skd.warhost.compat.epicfight;

import net.minecraft.world.entity.PathfinderMob;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;

/**
 * Epic Fight patch for Warhost faction soldiers.
 *
 * <p>Prototype scope: animations, armature and rendering only. Warhost goal selectors
 * remain the combat brain, so {@link #initAI()} intentionally does not run Epic Fight's
 * default goal replacement.</p>
 */
public class NpcSoldierPatch<T extends PathfinderMob> extends HumanoidMobPatch<T> {
    public NpcSoldierPatch(T original) {
        super(original, Factions.VILLAGER);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        commonAggresiveMobAnimatorInit(animator);
        animator.addLivingAnimation(LivingMotions.RUN, Animations.BIPED_RUN);
        animator.addLivingAnimation(LivingMotions.SIT, Animations.BIPED_SIT);
        animator.addLivingAnimation(LivingMotions.JUMP, Animations.BIPED_JUMP);
        animator.addLivingAnimation(LivingMotions.AIM, Animations.BIPED_BOW_AIM);
        animator.addLivingAnimation(LivingMotions.SHOT, Animations.BIPED_BOW_SHOT);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        commonAggressiveMobUpdateMotion(considerInaction);
    }

    @Override
    protected void initAI() {
        // Keep Warhost goals: MobPatch.initAI removes melee/ranged/chase goals and
        // HumanoidMobPatch adds its own combat goals. Warhost stays in charge here.
    }
}
