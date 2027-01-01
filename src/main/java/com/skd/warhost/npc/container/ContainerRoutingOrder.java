package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.RoutingOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.12 ContainerRoutingOrder: route point and filter editor. */
public class ContainerRoutingOrder extends ContainerBase {
    private boolean hasChanged;
    private final InteractionHand hand;
    public final RoutingOrder routingOrder;

    public ContainerRoutingOrder(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerRoutingOrder(int containerId, Inventory inventory) {
        super(AWNPCMenus.ROUTING_ORDER.get(), inventory.player, containerId);
        InteractionHand found = EntityTools.getHandHoldingItem(inventory.player, AWNPCItems.ROUTING_ORDER.get());
        this.hand = found == null ? InteractionHand.MAIN_HAND : found;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot open Routing Order GUI for empty stack/item.");
        }
        routingOrder = RoutingOrder.getRoutingOrder(stack);
        if (routingOrder == null) {
            throw new IllegalArgumentException("Routing orders was null for some reason");
        }
        addPlayerSlots((256 - (9 * 18)) / 2, 240 - 4 * 18 - 8 - 4, 4);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("routingOrder")) {
            routingOrder.deserializeNBT(tag.getCompound("routingOrder"));
            hasChanged = true;
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (hasChanged && !player.level().isClientSide()) {
            routingOrder.write(player.getItemInHand(hand));
        }
    }

    public void onClose() {
        CompoundTag outer = new CompoundTag();
        outer.put("routingOrder", routingOrder.serializeNBT());
        sendDataToServer(outer);
    }
}
