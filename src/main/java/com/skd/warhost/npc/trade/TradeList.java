package com.skd.warhost.npc.trade;

import com.skd.warhost.core.util.OrderingList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import com.skd.warhost.core.inventory.compat.IItemHandler;

public abstract class TradeList<T extends Trade> extends OrderingList<T> {
    public final void addNewTrade() {
        add(getNewTrade());
    }

    protected abstract T getNewTrade();

    public void performTrade(Player player, IItemHandler storage, int index) {
        get(index).performTrade(player, storage);
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (T aTrade : this.points) {
            list.add(aTrade.writeToNBT(new CompoundTag()));
        }
        tag.put("tradeList", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        clear();
        ListTag list = tag.getList("tradeList", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            T t = getNewTrade();
            t.readFromNBT(list.getCompound(i));
            if (t.isValid()) {
                add(t);
            }
        }
    }
}
