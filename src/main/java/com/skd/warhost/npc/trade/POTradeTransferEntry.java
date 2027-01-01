package com.skd.warhost.npc.trade;

import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;

public abstract class POTradeTransferEntry {
    private TransferType type = getDefaultType();
    private ItemStack filter = ItemStack.EMPTY;

    protected abstract TransferType getDefaultType();

    public abstract void toggleType();

    protected abstract TransferType getTypeFrom(int type);

    public final ItemStack getFilter() {
        return filter;
    }

    public final void setFilter(ItemStack stack) {
        filter = stack;
    }

    public final void setType(TransferType type) {
        this.type = type == null ? getDefaultType() : type;
    }

    public final TransferType getType() {
        return type;
    }

    public final void process(IItemHandler storage, IItemHandler move) {
        if (!filter.isEmpty()) {
            type.doTransfer(storage, move, filter);
        }
    }

    public final void readFromNBT(CompoundTag tag) {
        if (tag.contains("item")) {
            filter = NpcItemStackNbt.read(tag.getCompound("item"));
        }
        type = getTypeFrom(tag.getInt("type"));
    }

    public final CompoundTag writeToNBT(CompoundTag tag) {
        if (!filter.isEmpty()) {
            tag.put("item", NpcItemStackNbt.write(filter));
        }
        tag.putInt("type", type.ordinal());
        return tag;
    }

    public interface TransferType {
        void doTransfer(IItemHandler storage, IItemHandler move, ItemStack filter);

        int ordinal();
    }
}
