package com.skd.warhost.npc.container;

import com.skd.warhost.npc.entity.faction.NpcFactionTrader;
import com.skd.warhost.npc.faction.FactionTracker;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.npc.registry.StandingChanges;
import com.skd.warhost.npc.trade.FactionTradeList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 1.12 ContainerNpcFactionTradeView: faction trade browser. */
public class ContainerNpcFactionTradeView extends ContainerNpcBase<NpcFactionTrader> {
    private static final String DO_TRADE_TAG = "doTrade";
    private static final String TRADE_DATA_TAG = "tradeData";
    public final FactionTradeList tradeList;

    public ContainerNpcFactionTradeView(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcFactionTradeView(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_FACTION_TRADE_VIEW.get(), inventory, containerId, entityId);
        tradeList = entity.getTradeList();
        entity.startTrade(player);
        addPlayerSlots();
    }

    @Override
    public void sendInitData() {
        tradeList.updateTradesForView();
        CompoundTag tag = new CompoundTag();
        tag.put(TRADE_DATA_TAG, tradeList.serializeNBT());
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(TRADE_DATA_TAG)) {
            tradeList.deserializeNBT(tag.getCompound(TRADE_DATA_TAG));
        } else if (tag.contains(DO_TRADE_TAG) && tradeList.performTrade(player, tag.getInt(DO_TRADE_TAG))) {
            FactionTracker.INSTANCE.adjustStandingFor(entity.level(), player.getName().getString(), entity.getFaction(),
                    FactionRegistry.getFaction(entity.getFaction()).getStandingSettings().getStandingChange(StandingChanges.TRADE));
        }
        refreshGui();
    }

    @Override
    public void removed(Player player) {
        entity.closeTrade();
        super.removed(player);
    }

    public void doTrade(int tradeNum) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(DO_TRADE_TAG, tradeNum);
        sendDataToServer(tag);
    }

    public Level getWorld() {
        return player.level();
    }
}
