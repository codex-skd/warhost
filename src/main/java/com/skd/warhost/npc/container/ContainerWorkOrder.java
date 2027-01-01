package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.WorkOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.12 ContainerWorkOrder: work points, priority and shift editor. */
public class ContainerWorkOrder extends ContainerBase {
    private final InteractionHand hand;
    public final WorkOrder wo;
    private boolean hasChanged;

    public ContainerWorkOrder(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerWorkOrder(int containerId, Inventory inventory) {
        super(AWNPCMenus.WORK_ORDER.get(), inventory.player, containerId);
        InteractionHand found = EntityTools.getHandHoldingItem(inventory.player, AWNPCItems.WORK_ORDER.get());
        this.hand = found == null ? InteractionHand.MAIN_HAND : found;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot open Work Order GUI for empty stack/item.");
        }
        wo = WorkOrder.getWorkOrder(stack);
        if (wo == null) {
            throw new IllegalArgumentException("Work orders was null for some reason");
        }
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("wo")) {
            wo.deserializeNBT(tag.getCompound("wo"));
            hasChanged = true;
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (hasChanged && !player.level().isClientSide()) {
            wo.write(player.getItemInHand(hand));
        }
    }

    public void onClose() {
        CompoundTag outer = new CompoundTag();
        outer.put("wo", wo.serializeNBT());
        sendDataToServer(outer);
    }
}
