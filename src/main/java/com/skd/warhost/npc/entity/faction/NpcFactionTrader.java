package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.trade.FactionTradeList;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NpcFactionTrader extends NpcFaction {
    private final FactionTradeList tradeList = new FactionTradeList();
    private Player trader;
    private boolean noTradesDespawn = false;

    public NpcFactionTrader(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionTrader(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIMoveHome(this, 50F, 5F, 30F, 5F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
    }

    public FactionTradeList getTradeList() {
        return tradeList;
    }

    public void startTrade(Player player) {
        trader = player;
    }

    public void closeTrade() {
        trader = null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (noTradesDespawn && tradeList.isEmpty()) {
                discard();
            }
            tradeList.tick(level());
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean baton = !player.getItemInHand(hand).isEmpty()
                && player.getItemInHand(hand).getItem() instanceof ItemCommandBaton;
        if (!baton && isAlive()) {
            if (!player.level().isClientSide() && trader == null) {
                startTrade(player);
                com.skd.warhost.npc.init.AWNPCMenus.openNpc(player, this,
                        com.skd.warhost.npc.init.AWNPCMenus.GUI_NPC_FACTION_TRADE_VIEW);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public String getNpcType() {
        return "trader";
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
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        tradeList.deserializeNBT(tag.getCompound("tradeList"));
        noTradesDespawn = true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("tradeList", tradeList.serializeNBT());
    }
}
