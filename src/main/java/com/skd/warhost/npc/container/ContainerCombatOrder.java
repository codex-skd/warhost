package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.CombatOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.12 ContainerCombatOrder: patrol point editor. */
public class ContainerCombatOrder extends ContainerBase {
    private boolean hasChanged;
    private final InteractionHand hand;
    public final CombatOrder combatOrder;

    public ContainerCombatOrder(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public ContainerCombatOrder(int containerId, Inventory inventory) {
        super(AWNPCMenus.COMBAT_ORDER.get(), inventory.player, containerId);
        this.hand = handWithOrder(inventory.player);
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot open Combat Order GUI for empty stack/item.");
        }
        combatOrder = CombatOrder.getCombatOrder(stack);
        if (combatOrder == null) {
            throw new IllegalArgumentException("Combat orders was null for some reason");
        }
    }

    public static InteractionHand handWithOrder(Player player) {
        InteractionHand hand = EntityTools.getHandHoldingItem(player, AWNPCItems.COMBAT_ORDER.get());
        return hand == null ? InteractionHand.MAIN_HAND : hand;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("combatOrder")) {
            combatOrder.deserializeNBT(tag.getCompound("combatOrder"));
            hasChanged = true;
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (hasChanged && !player.level().isClientSide()) {
            combatOrder.write(player.getItemInHand(hand));
        }
    }

    public void close() {
        CompoundTag outer = new CompoundTag();
        outer.put("combatOrder", combatOrder.serializeNBT());
        sendDataToServer(outer);
    }
}
