package com.skd.warhost.core.inventory.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PlayerMainInvWrapper extends RangedWrapper {
    private final Inventory inv;

    public PlayerMainInvWrapper(Inventory inv) {
        super(new InvWrapper(inv), 0, inv.items.size());
        this.inv = inv;
    }

    public Inventory getInventoryPlayer() {
        return inv;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStack remainder = super.insertItem(slot, stack, simulate);
        if (!simulate && remainder.getCount() != stack.getCount()) {
            if (inv.player.level().isClientSide) {
                ItemStack inserted = getStackInSlot(slot);
                if (!inserted.isEmpty()) {
                    inserted.setPopTime(5);
                }
            } else if (inv.player instanceof ServerPlayer serverPlayer) {
                serverPlayer.containerMenu.broadcastChanges();
            }
        }
        return remainder;
    }
}
