package com.skd.warhost.npc.ai.owned;

import com.skd.warhost.npc.ai.AIHelper;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class NpcAIOwnerHurtTarget extends TargetGoal {
    private final NpcPlayerOwned npc;
    private LivingEntity attacker;
    private int timestamp;

    public NpcAIOwnerHurtTarget(NpcPlayerOwned npc) {
        super(npc, false);
        this.npc = npc;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        Player owner = npc.level().players().stream()
                .filter(p -> p.getUUID().equals(npc.getOwner().getUUID()))
                .findFirst().orElse(null);

        if (owner == null) {
            return false;
        } else {
            attacker = owner.getLastHurtMob();
            int i = owner.getLastHurtMobTimestamp();
            return i != timestamp && isSuitableTarget(attacker)
                    && attacker != null && AIHelper.isWithinFollowRange(npc, attacker);
        }
    }

    @Override
    public void start() {
        mob.setTarget(attacker);
        Player owner = npc.level().players().stream()
                .filter(p -> p.getUUID().equals(npc.getOwner().getUUID()))
                .findFirst().orElse(null);

        if (owner != null) {
            timestamp = owner.getLastHurtMobTimestamp();
        }

        super.start();
    }

    private boolean isSuitableTarget(@Nullable LivingEntity target) {
        return AIHelper.isTarget(npc, target, mustSee);
    }
}
