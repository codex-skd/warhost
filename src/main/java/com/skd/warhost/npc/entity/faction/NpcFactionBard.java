package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.core.interfaces.ISinger;
import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAISing;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NpcFactionBard extends NpcFaction implements ISinger {
    private final SongPlayData tuneData = new SongPlayData();

    public NpcFactionBard(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionBard(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIMoveHome(this, 50F, 3F, 30F, 3F));
        goalSelector.addGoal(3, new NpcAISing(this));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
    }

    @Override
    public SongPlayData getSongs() {
        return tuneData;
    }

    @Override
    public boolean isHostileTowards(Entity entity) {
        return false;
    }

    @Override
    public boolean canTarget(Entity entity) {
        return false;
    }

    @Override
    public boolean hasAltGui() {
        return true;
    }

    @Override
    public String getNpcType() {
        return "bard";
    }

    @Override
    public void openAltGui(Player player) {
        com.skd.warhost.npc.init.AWNPCMenus.openNpc(player, this,
                com.skd.warhost.npc.init.AWNPCMenus.GUI_NPC_FACTION_BARD);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        tuneData.readFromNBT(tag.getCompound("tuneData"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("tuneData", tuneData.writeToNBT(new CompoundTag()));
    }
}
