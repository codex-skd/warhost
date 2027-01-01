package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.TradeOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** 1.12 ContainerTradeOrder: trades, route and restock editor. */
public class ContainerTradeOrder extends ContainerBase {
    private final InteractionHand hand;
    public final TradeOrder orders;

    public ContainerTradeOrder(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerTradeOrder(int containerId, Inventory inventory) {
        super(AWNPCMenus.TRADE_ORDER.get(), inventory.player, containerId);
        InteractionHand found = EntityTools.getHandHoldingItem(inventory.player, AWNPCItems.TRADE_ORDER.get());
        this.hand = found == null ? InteractionHand.MAIN_HAND : found;
        orders = TradeOrder.getTradeOrder(player.getItemInHand(hand));
        if (orders == null) {
            throw new IllegalArgumentException("Trade orders was null for some reason");
        }
        addPlayerSlots((256 - (9 * 18)) / 2, 240 - 4 - 8 - 4 * 18, 4);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("tradeOrder")) {
            orders.deserializeNBT(tag.getCompound("tradeOrder"));
        }
    }

    @Override
    public void removed(Player player) {
        if (!player.level().isClientSide()) {
            orders.write(player.getItemInHand(hand));
        }
        super.removed(player);
    }

    public void onClose() {
        CompoundTag outer = new CompoundTag();
        outer.put("tradeOrder", orders.serializeNBT());
        sendDataToServer(outer);
    }
}
