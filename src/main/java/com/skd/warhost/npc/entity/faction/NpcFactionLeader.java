package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.ai.NpcAIAttackMeleeLongRange;
import com.skd.warhost.npc.ai.NpcAIAttackNearest;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.faction.NpcAIFactionCommander;
import com.skd.warhost.npc.ai.faction.NpcAIFactionHurt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NpcFactionLeader extends NpcFaction {
    private NpcAIAttackMeleeLongRange meleeAI;

    public NpcFactionLeader(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionLeader(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        meleeAI = new NpcAIAttackMeleeLongRange(this);
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFactionCommander(this));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(3, meleeAI);
        goalSelector.addGoal(4, new NpcAIMoveHome(this, 50F, 5F, 30F, 5F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(1, new NpcAIFactionHurt(this, this::isHostileTowards));
        targetSelector.addGoal(2, new NpcAIAttackNearest(this, this::isHostileTowards));
    }

    @Override
    public boolean worksInRain() {
        return true;
    }

    @Override
    public boolean isPassive() {
        return false;
    }

    @Override
    public String getNpcType() {
        return "leader";
    }

    @Override
    public boolean shouldSleep() {
        return false;
    }

    @Override
    public void onWeaponInventoryChanged() {
        super.onWeaponInventoryChanged();

        if (meleeAI != null) {
            meleeAI.setAttackReachFromWeapon(getMainHandItem());
        }
    }
}
