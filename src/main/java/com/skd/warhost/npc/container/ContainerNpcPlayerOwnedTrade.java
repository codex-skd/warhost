package com.skd.warhost.npc.container;

import com.skd.warhost.core.init.AWCoreItems;
import com.skd.warhost.core.inventory.ItemHandlerBackpack;
import com.skd.warhost.core.item.ItemBackpack;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.entity.NpcTrader;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.trade.POTradeList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

/** 1.12 ContainerNpcPlayerOwnedTrade: trades paid from the NPC backpack. */
public class ContainerNpcPlayerOwnedTrade extends ContainerNpcBase<NpcTrader> {
    private final InteractionHand hand;
    public POTradeList tradeList;
    public final IItemHandler storage;

    public ContainerNpcPlayerOwnedTrade(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcPlayerOwnedTrade(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_PLAYER_OWNED_TRADE.get(), inventory, containerId, entityId);
        this.tradeList = entity.getTradeList();
        this.entity.startTrade(player);

        addPlayerSlots();

        InteractionHand found = EntityTools.getHandHoldingItem(entity, AWCoreItems.BACKPACK.get());
        this.hand = found == null ? InteractionHand.MAIN_HAND : found;
        ItemStack backpack = entity.getItemInHand(hand);
        if (backpack.getItem() instanceof ItemBackpack) {
            storage = new ItemHandlerBackpack(backpack, ItemBackpack.getSlots(backpack));
            for (int i = 0; i < storage.getSlots(); i++) {
                addSlot(new SlotItemHandler(storage, i, 100000, 100000));
            }
        } else {
            storage = null;
        }
    }

    @Override
    public void sendInitData() {
        if (tradeList != null) {
            CompoundTag tag = new CompoundTag();
            tag.put("tradeData", tradeList.serializeNBT());
            sendDataToClient(tag);
        }
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("tradeData")) {
            tradeList = new POTradeList();
            tradeList.deserializeNBT(tag.getCompound("tradeData"));
        } else if (tag.contains("doTrade") && storage != null) {
            tradeList.performTrade(player, storage, tag.getInt("doTrade"));
        }
        refreshGui();
    }

    @Override
    public void removed(Player player) {
        entity.closeTrade();
        super.removed(player);
    }

    public void doTrade(int tradeIndex) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("doTrade", tradeIndex);
        sendDataToServer(tag);
    }
}
