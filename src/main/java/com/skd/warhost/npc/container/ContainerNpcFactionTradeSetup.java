package com.skd.warhost.npc.container;

import com.skd.warhost.npc.entity.faction.NpcFactionTrader;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.registry.FactionTradeListRegistry;
import com.skd.warhost.npc.registry.FactionTradeListTemplate;
import com.skd.warhost.npc.registry.FactionTradeTemplate;
import com.skd.warhost.npc.trade.FactionTrade;
import com.skd.warhost.npc.trade.FactionTradeList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ContainerNpcFactionTradeSetup: trade editor. */
public class ContainerNpcFactionTradeSetup extends ContainerNpcBase<NpcFactionTrader> {
    public FactionTradeList tradeList;
    public boolean tradesChanged = false;

    public ContainerNpcFactionTradeSetup(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcFactionTradeSetup(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_FACTION_TRADE_SETUP.get(), inventory, containerId, entityId);
        this.tradeList = entity.getTradeList();
        this.entity.startTrade(player);
        addPlayerSlots();
    }

    @Override
    public void sendInitData() {
        tradeList.updateTradesForView();
        CompoundTag tag = new CompoundTag();
        tag.put("tradeData", tradeList.serializeNBT());
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("tradeData")) {
            tradeList.deserializeNBT(tag.getCompound("tradeData"));
        }
        refreshGui();
    }

    @Override
    public void removed(Player player) {
        this.entity.closeTrade();
        super.removed(player);
    }

    public void onGuiClosed() {
        if (player.level().isClientSide() && tradesChanged) {
            tradeList.removeEmptyTrades();
            sendTradeListToServer();
        }
    }

    private void sendTradeListToServer() {
        CompoundTag tag = new CompoundTag();
        tag.put("tradeData", tradeList.serializeNBT());
        sendDataToServer(tag);
    }

    public void setTradeList(FactionTradeList tradeList) {
        this.tradeList = tradeList;
        sendTradeListToServer();
    }

    public void saveTradeTemplate(String templateName, boolean factionSpecific) {
        List<FactionTradeTemplate> trades = new ArrayList<>();
        for (FactionTrade trade : tradeList) {
            trades.add(FactionTradeTemplate.fromTrade(trade));
        }
        FactionTradeListTemplate list = new FactionTradeListTemplate(templateName, trades);
        if (factionSpecific) {
            FactionTradeListRegistry.saveFactionTradeList(list, entity.getFaction());
        } else {
            FactionTradeListRegistry.saveTradeList(list);
        }
    }
}
