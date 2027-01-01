package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.ai.NpcAIAttackNearest;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.faction.NpcAIFactionArcherStayAtHome;
import com.skd.warhost.npc.ai.faction.NpcAIFactionHurt;
import com.skd.warhost.npc.ai.faction.NpcAIFactionRangedAttack;
import com.skd.warhost.npc.entity.RangeAttackHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.function.Predicate;

public class NpcFactionMountedArcher extends NpcFactionMounted implements RangedAttackMob {
    public NpcFactionMountedArcher(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionMountedArcher(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        Predicate<LivingEntity> selector = entity -> {
            if (!isHostileTowards(entity)) {
                return false;
            }
            if (hasRestriction()) {
                BlockPos home = getRestrictCenter();
                double dist = entity.distanceToSqr(home.getX() + 0.5d, home.getY(), home.getZ() + 0.5d);
                return !(dist > 30 * 30);
            }
            return true;
        };

        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIFactionArcherStayAtHome(this));
        goalSelector.addGoal(3, new NpcAIFactionRangedAttack(this));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(1, new NpcAIFactionHurt(this, selector));
        targetSelector.addGoal(2, new NpcAIAttackNearest(this, selector));
    }

    @Override
    public String getNpcType() {
        return "mounted_archer";
    }

    @Override
    public void performRangedAttack(LivingEntity target, float force) {
        RangeAttackHelper.doRangedAttack(this, target, force, 1.0f);
    }
}
