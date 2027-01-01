package com.skd.warhost.npc.entity;

import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFleeHostiles;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAlarmResponse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFollowCommand;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedGetFood;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedIdleWhenHungry;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedPriest;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedRideHorse;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NpcPriest extends NpcPlayerOwned {
    public NpcPriest(EntityType<? extends NpcPriest> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(0, new NpcAIPlayerOwnedRideHorse(this));
        goalSelector.addGoal(2, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(3, new NpcAIFleeHostiles(this));
        goalSelector.addGoal(3, new NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(4, new NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(5, new NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(6, new NpcAIMoveHome(this, 50F, 8F, 30F, 3F));
        goalSelector.addGoal(7, new NpcAIPlayerOwnedPriest(this));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
    }

    @Override
    public void onOrdersInventoryChanged() {
    }

    @Override
    public String getNpcSubType() {
        return "";
    }

    @Override
    public String getNpcType() {
        return "priest";
    }
}
