package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.UpkeepOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** 1.12 ContainerUpkeepOrder: upkeep point and duration editor. */
public class ContainerUpkeepOrder extends ContainerBase {
    private static final String UPKEEP_ORDER_TAG = "upkeepOrder";
    private final InteractionHand hand;
    public final UpkeepOrder upkeepOrder;
    public final ItemStack upkeepBlock;
    private boolean hasChanged;

    public ContainerUpkeepOrder(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerUpkeepOrder(int containerId, Inventory inventory) {
        super(AWNPCMenus.UPKEEP_ORDER.get(), inventory.player, containerId);
        InteractionHand found = EntityTools.getHandHoldingItem(inventory.player, AWNPCItems.UPKEEP_ORDER.get());
        this.hand = found == null ? InteractionHand.MAIN_HAND : found;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot open Upkeep Order GUI for null stack/item.");
        }
        Optional<UpkeepOrder> order = UpkeepOrder.getUpkeepOrder(stack);
        if (order.isEmpty()) {
            throw new IllegalArgumentException("Upkeep orders was missing for some reason");
        }
        upkeepOrder = order.get();
        upkeepBlock = upkeepOrder.getUpkeepPosition()
                .map(pos -> new ItemStack(player.level().getBlockState(pos).getBlock()))
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(UPKEEP_ORDER_TAG)) {
            upkeepOrder.deserializeNBT(tag.getCompound(UPKEEP_ORDER_TAG));
            hasChanged = true;
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (hasChanged && !player.level().isClientSide()) {
            upkeepOrder.write(player.getItemInHand(hand));
        }
    }

    public void onClose() {
        CompoundTag outer = new CompoundTag();
        outer.put(UPKEEP_ORDER_TAG, upkeepOrder.serializeNBT());
        sendDataToServer(outer);
    }
}
