package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;

public class NpcAIWatchClosest extends LookAtPlayerGoal {
    public NpcAIWatchClosest(NpcBase npc, Class<? extends LivingEntity> watchTargetClass, float maxDistance) {
        super(npc, watchTargetClass, maxDistance);
    }

    @Override
    public boolean canUse() {
        //just a minor modification from vanilla that will always prefer to watch attacked target
        this.lookAt = this.mob.getTarget();
        return this.lookAt != null || super.canUse();
    }
}
