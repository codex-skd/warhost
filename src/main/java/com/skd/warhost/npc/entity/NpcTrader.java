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
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedRideHorse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedTrader;
import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.item.ItemTradeOrder;
import com.skd.warhost.npc.orders.TradeOrder;
import com.skd.warhost.npc.trade.POTradeList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NpcTrader extends NpcPlayerOwned {
    private static final String TRADE_AI_TAG = "tradeAI";
    private Player trader;
    private POTradeList tradeList = new POTradeList();
    private NpcAIPlayerOwnedTrader tradeAI;

    public NpcTrader(EntityType<? extends NpcTrader> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        tradeAI = new NpcAIPlayerOwnedTrader(this);

        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(0, new NpcAIPlayerOwnedRideHorse(this));
        goalSelector.addGoal(2, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(3, new NpcAIFleeHostiles(this));
        goalSelector.addGoal(3, new NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(4, tradeAI);
        goalSelector.addGoal(5, new NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(6, new NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(7, new NpcAIMoveHome(this, 50F, 3F, 30F, 3F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
    }

    @Override
    public boolean isValidOrdersStack(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemTradeOrder;
    }

    @Override
    public void onOrdersInventoryChanged() {
        tradeList = null;
        if (isValidOrdersStack(ordersStack)) {
            tradeList = TradeOrder.getTradeOrder(ordersStack).getTradeList();
        }
        if (tradeAI != null) {
            tradeAI.onOrdersUpdated();
        }
    }

    @Override
    public String getNpcSubType() {
        return "";
    }

    @Override
    public String getNpcType() {
        return "trader";
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean baton = !player.getItemInHand(hand).isEmpty()
                && player.getItemInHand(hand).getItem() instanceof ItemCommandBaton;
        if (baton) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (isOwner(player)) {
            return tryCommand(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } else {
            if (trader != null && !trader.isAlive()) {
                closeTrade();
            }
            if (getFoodRemaining() > 0 && trader == null) {
                startTrade(player);
                openAltGui(player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    public void startTrade(Player player) {
        trader = player;
    }

    public void closeTrade() {
        trader = null;
    }

    @Override
    public void openAltGui(Player player) {
        com.skd.warhost.npc.init.AWNPCMenus.openNpc(player, this,
                com.skd.warhost.npc.init.AWNPCMenus.GUI_NPC_PLAYER_OWNED_TRADE);
    }

    @Override
    public boolean hasAltGui() {
        return true;
    }

    @Override
    public boolean shouldBeAtHome() {
        return (level().dimensionType().hasSkyLight() && !level().isDay()) || level().isRainingAt(blockPosition());
    }

    @Override
    public boolean isHostileTowards(Entity entity) {
        return false;
    }

    public POTradeList getTradeList() {
        return tradeList;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(TRADE_AI_TAG) && tradeAI != null) {
            tradeAI.readFromNBT(tag.getCompound(TRADE_AI_TAG));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (tradeAI != null) {
            tag.put(TRADE_AI_TAG, tradeAI.writeToNBT(new CompoundTag()));
        }
    }
}
