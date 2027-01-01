package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class NpcAIAttackNearest extends NearestAttackableTargetGoal<LivingEntity> {
    public NpcAIAttackNearest(NpcBase npc, @Nullable Predicate<LivingEntity> targetSelector) {
        super(npc, LivingEntity.class, 0, true, false, targetSelector);
    }

    @Override
    public boolean canUse() {
        boolean ret = super.canUse();
        if (ret && target != null && !AIHelper.isTarget((NpcBase) mob, target, mustSee)) {
            target = null;
            return false;
        }
        if (!ret && mob.getTarget() != null && !mob.getTarget().isAlive()) {
            mob.setTarget(null);
        }
        return ret;
    }

    @Override
    protected AABB getTargetSearchArea(double targetDistance) {
        return mob.getBoundingBox().inflate(targetDistance, targetDistance, targetDistance);
    }
}
