package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.entity.faction.NpcFaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class NpcAIFactionHurt extends HurtByTargetGoal {

    private final Predicate<LivingEntity> targetSelector;

    public NpcAIFactionHurt(NpcFaction npc, @Nullable Predicate<LivingEntity> targetSelector) {
        super(npc);
        this.targetSelector = targetSelector;
    }

    @Override
    protected boolean canAttack(@Nullable LivingEntity target, TargetingConditions conditions) {
        return target != null && (targetSelector == null || targetSelector.test(target));
    }
}
