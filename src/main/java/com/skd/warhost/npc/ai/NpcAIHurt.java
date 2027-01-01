package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class NpcAIHurt extends HurtByTargetGoal {
    public NpcAIHurt(NpcBase npc) {
        super(npc);
    }

    @Override
    protected boolean canAttack(@Nullable LivingEntity target, TargetingConditions conditions) {
        return !(target instanceof Player || target instanceof NpcPlayerOwned)
                && AIHelper.isTarget((NpcBase) mob, target, mustSee);
    }
}
